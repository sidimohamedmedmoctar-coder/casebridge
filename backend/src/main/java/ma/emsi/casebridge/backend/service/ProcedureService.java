package ma.emsi.casebridge.backend.service;

import lombok.RequiredArgsConstructor;
import ma.emsi.casebridge.backend.dto.ActionProcedureRequest;
import ma.emsi.casebridge.backend.dto.ActionProcedureResponse;
import ma.emsi.casebridge.backend.dto.DossierResponse;
import ma.emsi.casebridge.backend.dto.FraisResponse;
import ma.emsi.casebridge.backend.dto.TransfertRequest;
import ma.emsi.casebridge.backend.entity.ActionProcedure;
import ma.emsi.casebridge.backend.entity.CabinetAvocat;
import ma.emsi.casebridge.backend.entity.Dossier;
import ma.emsi.casebridge.backend.entity.Frais;
import ma.emsi.casebridge.backend.entity.Utilisateur;
import ma.emsi.casebridge.backend.enums.RoleUtilisateur;
import ma.emsi.casebridge.backend.enums.StatutDossier;
import ma.emsi.casebridge.backend.enums.TypeAction;
import ma.emsi.casebridge.backend.enums.TypeFrais;
import ma.emsi.casebridge.backend.exception.BusinessException;
import ma.emsi.casebridge.backend.exception.ForbiddenException;
import ma.emsi.casebridge.backend.exception.NotFoundException;
import ma.emsi.casebridge.backend.repository.ActionProcedureRepository;
import ma.emsi.casebridge.backend.repository.CabinetAvocatRepository;
import ma.emsi.casebridge.backend.repository.FraisRepository;
import ma.emsi.casebridge.backend.security.UtilisateurCourant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * Avancement de la procédure : relances de la phase amiable (US-06) et transfert au cabinet d'avocats (US-08).
 * Chaque étape est horodatée avec son auteur (ActionProcedure) et tracée dans le journal d'audit.
 */
@Service
@RequiredArgsConstructor
public class ProcedureService {

    private final DossierService dossierService;
    private final ParametreService parametreService;
    private final ActionProcedureRepository actionRepository;
    private final FraisRepository fraisRepository;
    private final CabinetAvocatRepository cabinetRepository;
    private final AuditService auditService;
    private final UtilisateurCourant utilisateurCourant;

    /** Historique horodaté des étapes du dossier, la plus récente d'abord. */
    @Transactional(readOnly = true)
    public List<ActionProcedureResponse> listerActions(Long dossierId) {
        dossierService.dossierLisible(dossierId, utilisateurCourant.get());
        return actionRepository.findByDossierIdOrderByDateActionDesc(dossierId).stream()
                .map(ActionProcedureResponse::from)
                .toList();
    }

    /** Ajoute une action de contentieux à un dossier confié au cabinet de l'avocat connecté. */
    @Transactional
    public ActionProcedureResponse ajouterAction(Long dossierId, ActionProcedureRequest requete) {
        Utilisateur avocat = utilisateurCourant.get();
        if (avocat.getRole() != RoleUtilisateur.AVOCAT) {
            throw new ForbiddenException("Seul un avocat peut ajouter une action de procédure");
        }

        Dossier dossier = dossierService.dossierLisible(dossierId, avocat);
        Set<TypeAction> typesAutorises = Set.of(
                TypeAction.RELANCE_HUISSIER,
                TypeAction.ACTION_JUSTICE,
                TypeAction.DECISION_TRIBUNAL);
        if (!typesAutorises.contains(requete.typeAction())) {
            throw new BusinessException("Ce type d'action n'est pas autorisé pour un avocat");
        }

        ActionProcedure action = new ActionProcedure();
        action.setDossier(dossier);
        action.setAuteur(avocat);
        action.setTypeAction(requete.typeAction());
        action.setCommentaire(requete.commentaire().trim());
        action = actionRepository.save(action);
        auditService.enregistrer(avocat, "AJOUT_ACTION_PROCEDURE", "Dossier", dossierId,
                dossier.getNumeroDossier() + " – " + requete.typeAction() + " – " + requete.commentaire().trim());
        return ActionProcedureResponse.from(action);
    }

    /** Frais du dossier : à la charge du client (lettres, huissier) ou de la banque (honoraires). */
    @Transactional(readOnly = true)
    public List<FraisResponse> listerFrais(Long dossierId) {
        dossierService.dossierLisible(dossierId, utilisateurCourant.get());
        return fraisRepository.findByDossierIdOrderByDateFraisDesc(dossierId).stream()
                .map(FraisResponse::from)
                .toList();
    }

    /**
     * US-06 : l'agent en charge déclenche la relance suivante. La relance 1 (lettre simple) est possible
     * à partir de J+7, la relance 2 (lettre recommandée AR) à partir de J+15. Le bouton horodate l'étape,
     * fige le nouveau statut et ajoute un frais fixe à la charge du client.
     */
    @Transactional
    public DossierResponse relancer(Long dossierId) {
        Utilisateur agent = utilisateurCourant.get();
        Dossier dossier = dossierService.dossierModifiable(dossierId, agent);
        ReglesProcedure regles = parametreService.reglesProcedure();
        Relance relance = switch (dossier.getStatut()) {
            case AMIABLE -> new Relance(1, TypeAction.RELANCE_1, StatutDossier.AMIABLE_RELANCE_1,
                    TypeFrais.LETTRE_SIMPLE, regles.fraisLettreSimple(), regles.dateRelance1(dossier),
                    regles.delaiRelance1(), "lettre simple");
            case AMIABLE_RELANCE_1 -> new Relance(2, TypeAction.RELANCE_2, StatutDossier.AMIABLE_RELANCE_2,
                    TypeFrais.LETTRE_AR, regles.fraisLettreAR(), regles.dateRelance2(dossier),
                    regles.delaiRelance2(), "lettre recommandée avec accusé de réception");
            case AMIABLE_RELANCE_2 -> throw new BusinessException(
                    "Les deux relances ont déjà été envoyées : le dossier attend son transfert au contentieux");
            default -> throw new BusinessException("Les relances amiables ne sont plus possibles pour ce dossier");
        };
        if (dossier.getMontantRestant().signum() <= 0) {
            throw new BusinessException("Le dossier est soldé : aucune relance n'est nécessaire");
        }
        if (LocalDate.now().isBefore(relance.dateLimite())) {
            throw new BusinessException("La relance " + relance.numero() + " n'est possible qu'à partir du "
                    + Formats.date(relance.dateLimite()) + " (échéance + " + relance.delai() + " jours)");
        }
        enregistrerAction(dossier, relance.typeAction(), agent,
                "Relance " + relance.numero() + " envoyée par " + relance.moyen());
        ajouterFrais(dossier, relance.typeFrais(), relance.frais(), true);
        dossier.setStatut(relance.nouveauStatut());
        dossierService.recalculerMontantRestant(dossier);
        auditService.enregistrer(agent, "RELANCE_DOSSIER", "Dossier", dossierId,
                dossier.getNumeroDossier() + " – relance " + relance.numero() + " par " + relance.moyen()
                        + " – frais " + Formats.montant(relance.frais()));
        return dossierService.reponse(dossier);
    }

    /**
     * US-08 : le Responsable Service transfère au cabinet un dossier dont les deux relances ont échoué.
     * Les honoraires (10 % du montant initial) sont créés une seule fois ; payés par la banque,
     * ils ne s'ajoutent pas au reste à recouvrer du client.
     */
    @Transactional
    public DossierResponse transferer(Long dossierId, TransfertRequest requete) {
        Utilisateur responsable = utilisateurCourant.get();
        Dossier dossier = dossierService.dossierModifiable(dossierId, responsable);
        if (dossier.getStatut() != StatutDossier.AMIABLE_RELANCE_2) {
            throw new BusinessException(
                    "Le transfert n'est possible qu'après la relance 2 (statut « Amiable – relance 2 »)");
        }
        if (dossier.getMontantRestant().signum() <= 0) {
            throw new BusinessException("Le dossier est soldé : il ne peut pas passer au contentieux");
        }
        if (fraisRepository.existsByDossierIdAndTypeFrais(dossierId, TypeFrais.HONORAIRES_AVOCAT)) {
            throw new BusinessException("Les honoraires de ce dossier ont déjà été créés");
        }
        CabinetAvocat cabinet = cabinetRepository.findById(requete.cabinetId())
                .orElseThrow(() -> new NotFoundException("Cabinet d'avocats introuvable"));
        BigDecimal honoraires = parametreService.reglesProcedure().honoraires(dossier);

        dossier.setCabinet(cabinet);
        dossier.setStatut(StatutDossier.CONTENTIEUX_CABINET);
        enregistrerAction(dossier, TypeAction.TRANSFERT_CABINET, responsable,
                "Transfert au cabinet : " + cabinet.getNomCabinet());
        ajouterFrais(dossier, TypeFrais.HONORAIRES_AVOCAT, honoraires, false);
        dossierService.recalculerMontantRestant(dossier);
        auditService.enregistrer(responsable, "TRANSFERT_CABINET", "Dossier", dossierId,
                dossier.getNumeroDossier() + " transféré à : " + cabinet.getNomCabinet()
                        + " – honoraires " + Formats.montant(honoraires) + " à la charge de la banque");
        return dossierService.reponse(dossier);
    }

    private void enregistrerAction(Dossier dossier, TypeAction type, Utilisateur auteur, String commentaire) {
        ActionProcedure action = new ActionProcedure();
        action.setDossier(dossier);
        action.setTypeAction(type);
        action.setAuteur(auteur);
        action.setCommentaire(commentaire);
        actionRepository.save(action);
    }

    private void ajouterFrais(Dossier dossier, TypeFrais type, BigDecimal montant, boolean chargeClient) {
        Frais frais = new Frais();
        frais.setDossier(dossier);
        frais.setTypeFrais(type);
        frais.setMontant(montant);
        frais.setChargeClient(chargeClient);
        fraisRepository.save(frais);
    }

    /** Caractéristiques de la relance à déclencher (1 ou 2). */
    private record Relance(int numero, TypeAction typeAction, StatutDossier nouveauStatut, TypeFrais typeFrais,
                           BigDecimal frais, LocalDate dateLimite, int delai, String moyen) {
    }
}
