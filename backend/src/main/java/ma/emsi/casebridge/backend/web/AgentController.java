package ma.emsi.casebridge.backend.web;

import lombok.RequiredArgsConstructor;
import ma.emsi.casebridge.backend.dto.UtilisateurResponse;
import ma.emsi.casebridge.backend.service.UtilisateurService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** US-15 : liste des agents actifs, pour l'affectation des dossiers par le Responsable Recouvrement. */
@RestController
@RequiredArgsConstructor
public class AgentController {

    private final UtilisateurService utilisateurService;

    @GetMapping("/api/agents")
    public List<UtilisateurResponse> agentsActifs() {
        return utilisateurService.agentsActifs();
    }
}
