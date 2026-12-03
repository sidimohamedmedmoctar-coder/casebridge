package ma.emsi.casebridge.backend.security;

import lombok.RequiredArgsConstructor;
import ma.emsi.casebridge.backend.entity.Utilisateur;
import ma.emsi.casebridge.backend.exception.ForbiddenException;
import ma.emsi.casebridge.backend.exception.UnauthorizedException;
import ma.emsi.casebridge.backend.repository.UtilisateurRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Retrouve l'utilisateur connecté à partir du jeton JWT de la requête en cours.
 * Un compte désactivé par l'Admin perd l'accès immédiatement, même si son jeton est encore valide.
 */
@Component
@RequiredArgsConstructor
public class UtilisateurCourant {

    private final UtilisateurRepository utilisateurRepository;

    public Utilisateur get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new UnauthorizedException("Authentification requise");
        }
        Utilisateur utilisateur = utilisateurRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new UnauthorizedException("Utilisateur introuvable"));
        if (!utilisateur.isActif()) {
            throw new ForbiddenException("Ce compte est désactivé");
        }
        return utilisateur;
    }
}
