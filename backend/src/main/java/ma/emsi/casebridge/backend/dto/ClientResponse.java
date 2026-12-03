package ma.emsi.casebridge.backend.dto;

import ma.emsi.casebridge.backend.entity.Client;
import ma.emsi.casebridge.backend.enums.TypeClient;

public record ClientResponse(
        Long id,
        String nomRaisonSociale,
        String cinOuICE,
        TypeClient type,
        long nombreDossiers) {

    public static ClientResponse from(Client c, long nombreDossiers) {
        return new ClientResponse(c.getId(), c.getNomRaisonSociale(), c.getCinOuICE(), c.getType(), nombreDossiers);
    }
}
