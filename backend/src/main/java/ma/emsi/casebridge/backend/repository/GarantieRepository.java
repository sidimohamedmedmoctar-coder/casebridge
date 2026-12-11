package ma.emsi.casebridge.backend.repository;

import ma.emsi.casebridge.backend.entity.Garantie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GarantieRepository extends JpaRepository<Garantie, Long> {

    List<Garantie> findByDossierIdOrderByIdAsc(Long dossierId);
}
