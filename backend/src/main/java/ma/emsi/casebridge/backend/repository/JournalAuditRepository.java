package ma.emsi.casebridge.backend.repository;

import ma.emsi.casebridge.backend.entity.JournalAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JournalAuditRepository extends JpaRepository<JournalAudit, Long> {

    List<JournalAudit> findTop300ByOrderByDateActionDesc();
}
