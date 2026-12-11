package ma.emsi.casebridge.backend.enums;

/**
 * Cycle de vie d'un dossier : phase amiable, phase contentieuse, puis clôture.
 */
public enum StatutDossier {
    AMIABLE,
    AMIABLE_RELANCE_1,
    AMIABLE_RELANCE_2,
    CONTENTIEUX_CABINET,
    CONTENTIEUX_JUSTICE,
    CLOTURE_SOLDE,
    CLOTURE_IRRECOUVRABLE;

    /** Un dossier clôturé ne peut plus être modifié. */
    public boolean estCloture() {
        return this == CLOTURE_SOLDE || this == CLOTURE_IRRECOUVRABLE;
    }
}
