package ma.emsi.casebridge.backend.dto;

import ma.emsi.casebridge.backend.entity.Frais;
import ma.emsi.casebridge.backend.enums.TypeFrais;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Frais généré par la procédure : à la charge du client (lettres, huissier) ou de la banque (honoraires). */
public record FraisResponse(Long id, TypeFrais typeFrais, BigDecimal montant, LocalDateTime dateFrais,
                            boolean chargeClient) {

    public static FraisResponse from(Frais f) {
        return new FraisResponse(f.getId(), f.getTypeFrais(), f.getMontant(), f.getDateFrais(), f.isChargeClient());
    }
}
