package ma.emsi.casebridge.backend.repository;

import ma.emsi.casebridge.backend.entity.Dossier;
import ma.emsi.casebridge.backend.enums.StatutDossier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Set;

public interface DossierRepository extends JpaRepository<Dossier, Long> {

    List<Dossier> findAllByOrderByDateCreationDesc();

    List<Dossier> findByAgentIdOrderByDateCreationDesc(Long agentId);

    List<Dossier> findByCabinetIdOrderByDateCreationDesc(Long cabinetId);

    long countByClientId(Long clientId);

    long countByCabinetId(Long cabinetId);

    long countByStatutIn(Set<StatutDossier> statuts);

    long countByNumeroDossierStartingWith(String prefixe);
}
