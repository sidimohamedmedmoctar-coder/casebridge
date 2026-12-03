package ma.emsi.casebridge.backend.exception;

/** Règle métier non respectée : HTTP 400. */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
