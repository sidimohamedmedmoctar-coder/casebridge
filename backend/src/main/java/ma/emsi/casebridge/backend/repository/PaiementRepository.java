package ma.emsi.casebridge.backend.repository;

import ma.emsi.casebridge.backend.entity.Paiement;
import ma.emsi.casebridge.backend.enums.StatutPaiement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    List<Paiement> findByDossierIdOrderByDatePaiementDesc(Long dossierId);

    /** Somme des paiements d'un dossier ayant le statut donné (null s'il n'y en a aucun). */
    @Query("select sum(p.montant) from Paiement p where p.dossier.id = :dossierId and p.statut = :statut")
    BigDecimal totalPaiements(@Param("dossierId") Long dossierId, @Param("statut") StatutPaiement statut);
}
