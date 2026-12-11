package ma.emsi.casebridge.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Refus d'un paiement par le Contrôleur financier (US-12) : le motif est obligatoire et tracé dans le journal. */
public record RefusPaiementRequest(
        @NotBlank(message = "Le motif du refus est obligatoire")
        @Size(max = 500, message = "Le motif ne doit pas dépasser 500 caractères")
        String motif) {
}
