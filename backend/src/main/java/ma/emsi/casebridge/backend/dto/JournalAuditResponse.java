package ma.emsi.casebridge.backend.dto;

import ma.emsi.casebridge.backend.entity.JournalAudit;
import ma.emsi.casebridge.backend.entity.Utilisateur;

import java.time.LocalDateTime;

public record JournalAuditResponse(
        Long id,
        LocalDateTime dateAction,
        String action,
        String entite,
        Long entiteId,
        String details,
        String utilisateurNom,
        String utilisateurEmail) {

    public static JournalAuditResponse from(JournalAudit j) {
        Utilisateur u = j.getUtilisateur();
        return new JournalAuditResponse(
                j.getId(),
                j.getDateAction(),
                j.getAction(),
                j.getEntite(),
                j.getEntiteId(),
                j.getDetails(),
                u != null ? u.getNom() : "Système",
                u != null ? u.getEmail() : null);
    }
}
