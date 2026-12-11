package ma.emsi.casebridge.backend.web;

import lombok.RequiredArgsConstructor;
import ma.emsi.casebridge.backend.dto.JournalAuditResponse;
import ma.emsi.casebridge.backend.service.AuditService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** US-02 : consultation du journal d'audit (Administrateur). */
@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditService auditService;

    @GetMapping
    public List<JournalAuditResponse> derniersEvenements() {
        return auditService.derniersEvenements();
    }
}
