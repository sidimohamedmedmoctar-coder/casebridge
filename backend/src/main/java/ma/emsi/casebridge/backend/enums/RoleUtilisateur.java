package ma.emsi.casebridge.backend.enums;

/**
 * Les six profils d'accès de l'application (matrice RBAC du cahier des charges).
 */
public enum RoleUtilisateur {
    ADMIN,
    RESPONSABLE_SERVICE,
    RESPONSABLE_RECOUVREMENT,
    AGENT_RECOUVREMENT,
    CONTROLEUR_FINANCIER,
    AVOCAT
}
