package ma.emsi.casebridge.backend.dto;

import jakarta.validation.constraints.NotNull;

public record ActivationRequest(
        @NotNull(message = "Indiquez si le compte doit être actif")
        Boolean actif) {
}
