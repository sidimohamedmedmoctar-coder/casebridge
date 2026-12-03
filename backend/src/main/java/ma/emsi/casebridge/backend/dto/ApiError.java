package ma.emsi.casebridge.backend.dto;

import java.util.Map;

/**
 * Format unique des erreurs renvoyées au frontend.
 *
 * @param erreurs messages par champ, pour les erreurs de validation (sinon null)
 */
public record ApiError(int status, String message, Map<String, String> erreurs) {
}
