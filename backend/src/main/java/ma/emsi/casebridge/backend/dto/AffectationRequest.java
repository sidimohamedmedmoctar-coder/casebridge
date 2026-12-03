package ma.emsi.casebridge.backend.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Affectation d'un dossier à un agent de recouvrement (US-15).
 */
public record AffectationRequest(
        @NotNull(message = "L'agent est obligatoire")
        Long agentId) {
}
