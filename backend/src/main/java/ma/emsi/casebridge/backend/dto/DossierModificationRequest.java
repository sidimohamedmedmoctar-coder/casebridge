package ma.emsi.casebridge.backend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Correction du montant ou de l'échéance d'un dossier, possible tant qu'aucune relance n'a été faite.
 */
public record DossierModificationRequest(
        @NotNull(message = "Le montant initial est obligatoire")
        @DecimalMin(value = "0.01", message = "Le montant initial doit être supérieur à zéro")
        @Digits(integer = 13, fraction = 2, message = "Montant invalide (2 décimales au maximum)")
        BigDecimal montantInitial,

        @NotNull(message = "La date d'échéance impayée est obligatoire")
        @PastOrPresent(message = "La date d'échéance impayée ne peut pas être dans le futur")
        LocalDate dateEcheance) {
}
