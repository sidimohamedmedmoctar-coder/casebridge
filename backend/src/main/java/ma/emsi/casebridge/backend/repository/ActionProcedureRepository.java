package ma.emsi.casebridge.backend.repository;

import ma.emsi.casebridge.backend.entity.ActionProcedure;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActionProcedureRepository extends JpaRepository<ActionProcedure, Long> {

    List<ActionProcedure> findByDossierIdOrderByDateActionDesc(Long dossierId);
}
