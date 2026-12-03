package ma.emsi.casebridge.backend.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.emsi.casebridge.backend.dto.ActivationRequest;
import ma.emsi.casebridge.backend.dto.UtilisateurRequest;
import ma.emsi.casebridge.backend.dto.UtilisateurResponse;
import ma.emsi.casebridge.backend.service.UtilisateurService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** US-01 : gestion des comptes utilisateurs (Administrateur). */
@RestController
@RequestMapping("/api/utilisateurs")
@RequiredArgsConstructor
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    @GetMapping
    public List<UtilisateurResponse> lister() {
        return utilisateurService.lister();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurResponse creer(@Valid @RequestBody UtilisateurRequest requete) {
        return utilisateurService.creer(requete);
    }

    @PutMapping("/{id}")
    public UtilisateurResponse modifier(@PathVariable("id") Long id, @Valid @RequestBody UtilisateurRequest requete) {
        return utilisateurService.modifier(id, requete);
    }

    @PutMapping("/{id}/activation")
    public UtilisateurResponse changerActivation(@PathVariable("id") Long id,
                                                 @Valid @RequestBody ActivationRequest requete) {
        return utilisateurService.changerActivation(id, requete.actif());
    }
}
