package ma.emsi.casebridge.backend.dto;

import jakarta.validation.constraints.NotNull;

/** Transfert d'un dossier à un cabinet d'avocats (US-08). */
public record TransfertRequest(
        @NotNull(message = "Le cabinet d'avocats est obligatoire")
        Long cabinetId) {
}
