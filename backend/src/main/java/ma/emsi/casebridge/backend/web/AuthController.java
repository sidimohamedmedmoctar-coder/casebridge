package ma.emsi.casebridge.backend.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.emsi.casebridge.backend.dto.LoginRequest;
import ma.emsi.casebridge.backend.dto.LoginResponse;
import ma.emsi.casebridge.backend.dto.UtilisateurResponse;
import ma.emsi.casebridge.backend.security.UtilisateurCourant;
import ma.emsi.casebridge.backend.service.AuthService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UtilisateurCourant utilisateurCourant;

    /** Connexion : renvoie un jeton JWT valable 8 heures. */
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest requete) {
        return authService.connecter(requete);
    }

    /** Profil de l'utilisateur connecté (permet au frontend de vérifier que le jeton est encore valable). */
    @GetMapping("/me")
    public UtilisateurResponse moi() {
        return UtilisateurResponse.from(utilisateurCourant.get());
    }
}
