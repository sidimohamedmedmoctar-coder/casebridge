package ma.emsi.casebridge.backend.service;

import lombok.RequiredArgsConstructor;
import ma.emsi.casebridge.backend.dto.DashboardStatsResponse;
import ma.emsi.casebridge.backend.enums.StatutDossier;
import ma.emsi.casebridge.backend.enums.StatutPaiement;
import ma.emsi.casebridge.backend.repository.DossierRepository;
import ma.emsi.casebridge.backend.repository.PaiementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private static final Set<StatutDossier> STATUTS_CONTENTIEUX = Set.of(
            StatutDossier.CONTENTIEUX_CABINET,
            StatutDossier.CONTENTIEUX_JUSTICE);
    private static final Set<StatutDossier> STATUTS_CLOTURES = Set.of(
            StatutDossier.CLOTURE_SOLDE,
            StatutDossier.CLOTURE_IRRECOUVRABLE);

    private final DossierRepository dossierRepository;
    private final PaiementRepository paiementRepository;

    @Transactional(readOnly = true)
    public DashboardStatsResponse obtenirStatistiques() {
        BigDecimal montantRecouvre = paiementRepository.totalPaiementsTousDossiers(StatutPaiement.VALIDE);

        return new DashboardStatsResponse(
                dossierRepository.count(),
                dossierRepository.countByStatutIn(STATUTS_CONTENTIEUX),
                montantRecouvre != null ? montantRecouvre : BigDecimal.ZERO,
                dossierRepository.countByStatutIn(STATUTS_CLOTURES));
    }
}
