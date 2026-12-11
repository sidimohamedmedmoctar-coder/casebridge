package ma.emsi.casebridge.backend.service;

import lombok.RequiredArgsConstructor;
import ma.emsi.casebridge.backend.dto.PaiementRequest;
import ma.emsi.casebridge.backend.dto.PaiementResponse;
import ma.emsi.casebridge.backend.dto.RefusPaiementRequest;
import ma.emsi.casebridge.backend.entity.Dossier;
import ma.emsi.casebridge.backend.entity.Paiement;
import ma.emsi.casebridge.backend.entity.Utilisateur;
import ma.emsi.casebridge.backend.enums.StatutPaiement;
import ma.emsi.casebridge.backend.exception.BusinessException;
import ma.emsi.casebridge.backend.exception.ForbiddenException;
import ma.emsi.casebridge.backend.exception.NotFoundException;
import ma.emsi.casebridge.backend.repository.PaiementRepository;
import ma.emsi.casebridge.backend.security.UtilisateurCourant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Paiements (encaissements) du client : saisis par l'Agent (US-07), contrôlés par le Contrôleur financier (US-12).
 * Principe des 4 yeux : seul un paiement validé diminue le reste à recouvrer.
 */
@Service
@RequiredArgsConstructor
public class PaiementService {

    private final PaiementRepository paiementRepository;
    private final DossierService dossierService;
    private final AuditService auditService;
    private final UtilisateurCourant utilisateurCourant;

    @Transactional(readOnly = true)
    public List<PaiementResponse> listerParDossier(Long dossierId) {
        dossierService.dossierLisible(dossierId, utilisateurCourant.get());
        return paiementRepository.findByDossierIdOrderByDatePaiementDescIdDesc(dossierId).stream()
                .map(PaiementResponse::from)
                .toList();
    }

    /**
     * US-07 : l'agent en charge saisit un paiement reçu (paiement partiel accepté). Le montant ne peut pas dépasser
     * ce qu'il reste à encaisser, paiements déjà en attente de validation compris.
     * Le reste à recouvrer ne change qu'au moment de la validation.
     */
    @Transactional
    public PaiementResponse saisir(Long dossierId, PaiementRequest requete) {
        Utilisateur agent = utilisateurCourant.get();
        Dossier dossier = dossierService.dossierModifiable(dossierId, agent);
        BigDecimal enAttente = Optional.ofNullable(paiementRepository.totalPaiements(dossierId, StatutPaiement.SAISI))
                .orElse(BigDecimal.ZERO);
        BigDecimal maximum = dossier.getMontantRestant().subtract(enAttente);
        if (maximum.signum() <= 0) {
            throw new BusinessException(
                    "Il ne reste rien à encaisser sur ce dossier (paiements en attente de validation compris)");
        }
        if (requete.montant().compareTo(maximum) > 0) {
            throw new BusinessException("Le montant dépasse ce qu'il reste à encaisser : " + Formats.montant(maximum)
                    + (enAttente.signum() > 0 ? " (paiements en attente de validation déduits)" : ""));
        }
        Paiement paiement = new Paiement();
        paiement.setDossier(dossier);
        paiement.setMontant(requete.montant());
        paiement.setDatePaiement(requete.datePaiement());
        paiement.setStatut(StatutPaiement.SAISI);
        paiement.setSaisiPar(agent);
        paiementRepository.save(paiement);
        auditService.enregistrer(agent, "SAISIE_PAIEMENT", "Dossier", dossierId,
                dossier.getNumeroDossier() + " – " + Formats.montant(requete.montant()) + " payés le "
                        + Formats.date(requete.datePaiement()) + " – en attente de validation");
        return PaiementResponse.from(paiement);
    }

    /** US-12 : file des paiements saisis qui attendent le contrôle, les plus anciens d'abord. */
    @Transactional(readOnly = true)
    public List<PaiementResponse> listerEnAttente() {
        return paiementRepository.findByStatutOrderByIdAsc(StatutPaiement.SAISI).stream()
                .map(PaiementResponse::from)
                .toList();
    }

    /** US-12 : le Contrôleur financier valide le paiement ; le reste à recouvrer est alors recalculé. */
    @Transactional
    public PaiementResponse valider(Long paiementId) {
        Utilisateur controleur = utilisateurCourant.get();
        Paiement paiement = paiementAControler(paiementId, controleur);
        Dossier dossier = paiement.getDossier();
        if (paiement.getMontant().compareTo(dossier.getMontantRestant()) > 0) {
            throw new BusinessException("Ce paiement dépasse le reste à recouvrer du dossier ("
                    + Formats.montant(dossier.getMontantRestant()) + ") : il ne peut pas être validé");
        }
        paiement.setStatut(StatutPaiement.VALIDE);
        paiement.setValidePar(controleur);
        paiement.setDateValidation(LocalDateTime.now());
        dossierService.recalculerMontantRestant(dossier);
        auditService.enregistrer(controleur, "VALIDATION_PAIEMENT", "Dossier", dossier.getId(),
                dossier.getNumeroDossier() + " – " + Formats.montant(paiement.getMontant()) + " saisis par "
                        + paiement.getSaisiPar().getNom() + " – reste à recouvrer "
                        + Formats.montant(dossier.getMontantRestant()));
        return PaiementResponse.from(paiement);
    }

    /**
     * US-12 : le Contrôleur refuse un paiement erroné. Il est retiré sans avoir jamais modifié le solde,
     * et le refus reste tracé dans le journal d'audit avec son motif.
     */
    @Transactional
    public void refuser(Long paiementId, RefusPaiementRequest requete) {
        Utilisateur controleur = utilisateurCourant.get();
        Paiement paiement = paiementAControler(paiementId, controleur);
        Dossier dossier = paiement.getDossier();
        String details = dossier.getNumeroDossier() + " – " + Formats.montant(paiement.getMontant()) + " saisis par "
                + paiement.getSaisiPar().getNom() + " – motif : " + requete.motif().trim();
        paiementRepository.delete(paiement);
        auditService.enregistrer(controleur, "REFUS_PAIEMENT", "Dossier", dossier.getId(), details);
    }

    private Paiement paiementAControler(Long paiementId, Utilisateur controleur) {
        Paiement paiement = paiementRepository.findById(paiementId)
                .orElseThrow(() -> new NotFoundException("Paiement introuvable"));
        if (paiement.getStatut() == StatutPaiement.VALIDE) {
            throw new BusinessException("Ce paiement est déjà validé");
        }
        if (paiement.getDossier().getStatut().estCloture()) {
            throw new BusinessException("Un dossier clôturé ne peut plus être modifié");
        }
        // Principe des 4 yeux : la personne qui saisit n'est jamais celle qui contrôle
        if (Objects.equals(paiement.getSaisiPar().getId(), controleur.getId())) {
            throw new ForbiddenException("Principe des 4 yeux : vous ne pouvez pas contrôler un paiement que vous avez saisi");
        }
        return paiement;
    }
}
