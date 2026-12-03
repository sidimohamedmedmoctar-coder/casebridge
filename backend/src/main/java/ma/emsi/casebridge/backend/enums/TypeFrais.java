package ma.emsi.casebridge.backend.enums;

/**
 * Frais générés par la procédure. Les honoraires d'avocat sont payés par la banque
 * et ne s'ajoutent pas à la dette du client.
 */
public enum TypeFrais {
    LETTRE_SIMPLE,
    LETTRE_AR,
    HUISSIER,
    HONORAIRES_AVOCAT
}
