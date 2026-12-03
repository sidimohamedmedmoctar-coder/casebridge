package ma.emsi.casebridge.backend.dto;

import ma.emsi.casebridge.backend.entity.Garantie;
import ma.emsi.casebridge.backend.enums.TypeGarantie;

import java.math.BigDecimal;

public record GarantieResponse(Long id, TypeGarantie type, BigDecimal valeurEstimee, String description) {

    public static GarantieResponse from(Garantie g) {
        return new GarantieResponse(g.getId(), g.getType(), g.getValeurEstimee(), g.getDescription());
    }
}
