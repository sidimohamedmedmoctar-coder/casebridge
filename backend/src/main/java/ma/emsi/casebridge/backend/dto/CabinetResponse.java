package ma.emsi.casebridge.backend.dto;

import ma.emsi.casebridge.backend.entity.CabinetAvocat;

public record CabinetResponse(
        Long id,
        String nomCabinet,
        String ville,
        long nombreAvocats,
        long nombreDossiers) {

    public static CabinetResponse from(CabinetAvocat c, long nombreAvocats, long nombreDossiers) {
        return new CabinetResponse(c.getId(), c.getNomCabinet(), c.getVille(), nombreAvocats, nombreDossiers);
    }
}
