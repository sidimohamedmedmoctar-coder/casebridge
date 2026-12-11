package ma.emsi.casebridge.backend.dto;

import ma.emsi.casebridge.backend.entity.Dossier;
import ma.emsi.casebridge.backend.entity.Paiement;
import ma.emsi.casebridge.backend.entity.Utilisateur;
import ma.emsi.casebridge.backend.enums.StatutPaiement;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Paiement avec sa double trace : saisie (Agent) puis validation (Contrôleur financier). */
public record PaiementResponse(
        Long id,
        BigDecimal montant,
        LocalDate datePaiement,
        StatutPaiement statut,
        LocalDateTime dateSaisie,
        String saisiParNom,
        LocalDateTime dateValidation,
        String valideParNom,
        Long dossierId,
        String numeroDossier,
        String clientNom,
        BigDecimal resteARecouvrer) {

    public static PaiementResponse from(Paiement p) {
        Dossier dossier = p.getDossier();
        Utilisateur validePar = p.getValidePar();
        return new PaiementResponse(
                p.getId(),
                p.getMontant(),
                p.getDatePaiement(),
                p.getStatut(),
                p.getDateSaisie(),
                p.getSaisiPar().getNom(),
                p.getDateValidation(),
                validePar != null ? validePar.getNom() : null,
                dossier.getId(),
                dossier.getNumeroDossier(),
                dossier.getClient().getNomRaisonSociale(),
                dossier.getMontantRestant());
    }
}
