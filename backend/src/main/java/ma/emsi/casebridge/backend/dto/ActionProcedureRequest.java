package ma.emsi.casebridge.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ma.emsi.casebridge.backend.enums.TypeAction;

/** Action de procédure ajoutée par un avocat. */
public record ActionProcedureRequest(
        @NotNull(message = "Le type d'action est obligatoire")
        TypeAction typeAction,

        @NotBlank(message = "Le commentaire est obligatoire")
        @Size(max = 1000, message = "Le commentaire ne doit pas dépasser 1000 caractères")
        String commentaire) {
}
