package ma.emsi.casebridge.backend.exception;

/** Doublon ou élément encore utilisé : HTTP 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
