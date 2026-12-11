package ma.emsi.casebridge.backend.dto;

import java.math.BigDecimal;

/** Statistiques globales présentées sur le tableau de bord administrateur. */
public record DashboardStatsResponse(
        long totalDossiers,
        long dossiersContentieux,
        BigDecimal montantTotalRecouvre,
        long dossiersClotures) {
}
