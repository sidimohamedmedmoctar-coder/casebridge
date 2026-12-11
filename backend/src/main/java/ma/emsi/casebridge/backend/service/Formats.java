package ma.emsi.casebridge.backend.service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Mise en forme française des montants et des dates, pour les messages d'erreur et le journal d'audit. */
public final class Formats {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Formats() {
    }

    /** 45000.5 → « 45 000,50 MAD ». */
    public static String montant(BigDecimal valeur) {
        DecimalFormatSymbols symboles = new DecimalFormatSymbols();
        symboles.setGroupingSeparator(' ');
        symboles.setDecimalSeparator(',');
        return new DecimalFormat("#,##0.00", symboles).format(valeur) + " MAD";
    }

    /** 2026-12-09 → « 09/12/2026 ». */
    public static String date(LocalDate valeur) {
        return valeur.format(DATE);
    }
}
