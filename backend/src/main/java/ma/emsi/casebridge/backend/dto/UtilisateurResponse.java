package ma.emsi.casebridge.backend.dto;

import ma.emsi.casebridge.backend.entity.CabinetAvocat;
import ma.emsi.casebridge.backend.entity.Utilisateur;
import ma.emsi.casebridge.backend.enums.RoleUtilisateur;

/**
 * Vue d'un compte renvoyée au frontend : le mot de passe haché n'est jamais exposé.
 */
public record UtilisateurResponse(
        Long id,
        String nom,
        String email,
        RoleUtilisateur role,
        boolean actif,
        Long cabinetId,
        String cabinetNom) {

    public static UtilisateurResponse from(Utilisateur u) {
        CabinetAvocat cabinet = u.getCabinet();
        return new UtilisateurResponse(
                u.getId(),
                u.getNom(),
                u.getEmail(),
                u.getRole(),
                u.isActif(),
                cabinet != null ? cabinet.getId() : null,
                cabinet != null ? cabinet.getNomCabinet() : null);
    }
}
