package ma.emsi.casebridge.backend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ma.emsi.casebridge.backend.enums.TypeGarantie;

import java.math.BigDecimal;

public record GarantieRequest(
        @NotNull(message = "Le type de garantie est obligatoire")
        TypeGarantie type,

        @NotNull(message = "La valeur estimée est obligatoire")
        @DecimalMin(value = "0.00", message = "La valeur estimée ne peut pas être négative")
        @Digits(integer = 13, fraction = 2, message = "Valeur invalide (2 décimales au maximum)")
        BigDecimal valeurEstimee,

        @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères")
        String description) {
}
