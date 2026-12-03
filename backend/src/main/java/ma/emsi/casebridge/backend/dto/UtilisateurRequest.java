package ma.emsi.casebridge.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ma.emsi.casebridge.backend.enums.RoleUtilisateur;

/**
 * Création ou modification d'un compte. Le mot de passe est obligatoire à la création ;
 * en modification, il n'est changé que s'il est renseigné.
 */
public record UtilisateurRequest(
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
        String nom,

        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "L'email n'est pas valide")
        String email,

        @Size(min = 8, max = 72, message = "Le mot de passe doit contenir entre 8 et 72 caractères")
        String motDePasse,

        @NotNull(message = "Le rôle est obligatoire")
        RoleUtilisateur role,

        Long cabinetId) {
}
