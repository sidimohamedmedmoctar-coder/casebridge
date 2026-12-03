package ma.emsi.casebridge.backend.exception;

/** Élément introuvable : HTTP 404. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
