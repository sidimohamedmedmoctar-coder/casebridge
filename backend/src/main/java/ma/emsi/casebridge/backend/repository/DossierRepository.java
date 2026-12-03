package ma.emsi.casebridge.backend.repository;

import ma.emsi.casebridge.backend.entity.Dossier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DossierRepository extends JpaRepository<Dossier, Long> {

    List<Dossier> findAllByOrderByDateCreationDesc();

    List<Dossier> findByAgentIdOrderByDateCreationDesc(Long agentId);

    List<Dossier> findByCabinetIdOrderByDateCreationDesc(Long cabinetId);

    long countByClientId(Long clientId);

    long countByCabinetId(Long cabinetId);

    long countByNumeroDossierStartingWith(String prefixe);
}
