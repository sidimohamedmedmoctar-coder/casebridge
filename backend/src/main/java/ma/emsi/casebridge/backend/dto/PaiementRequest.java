package ma.emsi.casebridge.backend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Saisie d'un paiement (encaissement) reçu du client (US-07). Un paiement partiel est accepté. */
public record PaiementRequest(
        @NotNull(message = "Le montant est obligatoire")
        @DecimalMin(value = "0.01", message = "Le montant doit être supérieur à zéro")
        @Digits(integer = 13, fraction = 2, message = "Montant invalide (2 décimales au maximum)")
        BigDecimal montant,

        @NotNull(message = "La date du paiement est obligatoire")
        @PastOrPresent(message = "La date du paiement ne peut pas être dans le futur")
        LocalDate datePaiement) {
}
