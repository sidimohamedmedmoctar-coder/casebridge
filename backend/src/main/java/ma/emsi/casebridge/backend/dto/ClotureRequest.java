package ma.emsi.casebridge.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ma.emsi.casebridge.backend.enums.StatutDossier;

/** Informations nécessaires à la clôture d'un dossier. */
public record ClotureRequest(
        @NotNull(message = "Le statut de clôture est obligatoire")
        StatutDossier statutCloture,

        @NotBlank(message = "La justification est obligatoire")
        @Size(max = 1000, message = "La justification ne doit pas dépasser 1000 caractères")
        String justification) {
}
