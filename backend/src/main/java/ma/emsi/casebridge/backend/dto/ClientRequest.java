package ma.emsi.casebridge.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ma.emsi.casebridge.backend.enums.TypeClient;

public record ClientRequest(
        @NotBlank(message = "Le nom ou la raison sociale est obligatoire")
        @Size(max = 150, message = "Le nom ne doit pas dépasser 150 caractères")
        String nomRaisonSociale,

        @NotBlank(message = "Le CIN ou l'ICE est obligatoire")
        String cinOuICE,

        @NotNull(message = "Le type de client est obligatoire")
        TypeClient type) {
}
