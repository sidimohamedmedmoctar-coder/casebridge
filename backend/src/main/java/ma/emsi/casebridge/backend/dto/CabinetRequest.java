package ma.emsi.casebridge.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CabinetRequest(
        @NotBlank(message = "Le nom du cabinet est obligatoire")
        @Size(max = 150, message = "Le nom du cabinet ne doit pas dépasser 150 caractères")
        String nomCabinet,

        @NotBlank(message = "La ville est obligatoire")
        @Size(max = 100, message = "La ville ne doit pas dépasser 100 caractères")
        String ville) {
}
