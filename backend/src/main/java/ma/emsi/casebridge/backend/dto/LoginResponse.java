package ma.emsi.casebridge.backend.dto;

/**
 * Réponse de connexion : le jeton JWT à envoyer dans l'en-tête Authorization, et le profil connecté.
 */
public record LoginResponse(String token, UtilisateurResponse utilisateur) {
}
