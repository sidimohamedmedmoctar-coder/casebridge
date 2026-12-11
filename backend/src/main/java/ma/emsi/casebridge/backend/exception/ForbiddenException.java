package ma.emsi.casebridge.backend.exception;

/** Action interdite pour cet utilisateur (par exemple le dossier d'un autre agent) : HTTP 403. */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
