package ma.emsi.casebridge.backend.service;

import lombok.RequiredArgsConstructor;
import ma.emsi.casebridge.backend.dto.JournalAuditResponse;
import ma.emsi.casebridge.backend.entity.JournalAudit;
import ma.emsi.casebridge.backend.entity.Utilisateur;
import ma.emsi.casebridge.backend.repository.JournalAuditRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Traçabilité : chaque action sensible est horodatée avec son auteur (exigence non fonctionnelle, US-02).
 */
@Service
@RequiredArgsConstructor
public class AuditService {

    private static final int LONGUEUR_MAX_DETAILS = 2000;

    private final JournalAuditRepository journalAuditRepository;

    @Transactional
    public void enregistrer(Utilisateur auteur, String action, String entite, Long entiteId, String details) {
        JournalAudit ligne = new JournalAudit();
        ligne.setUtilisateur(auteur);
        ligne.setAction(action);
        ligne.setEntite(entite);
        ligne.setEntiteId(entiteId);
        if (details != null && details.length() > LONGUEUR_MAX_DETAILS) {
            details = details.substring(0, LONGUEUR_MAX_DETAILS);
        }
        ligne.setDetails(details);
        journalAuditRepository.save(ligne);
    }

    @Transactional(readOnly = true)
    public List<JournalAuditResponse> derniersEvenements() {
        return journalAuditRepository.findTop300ByOrderByDateActionDesc().stream()
                .map(JournalAuditResponse::from)
                .toList();
    }
}
