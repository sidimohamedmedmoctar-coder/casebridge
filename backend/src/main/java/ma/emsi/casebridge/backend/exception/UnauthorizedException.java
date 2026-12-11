package ma.emsi.casebridge.backend.exception;

/** Identifiants incorrects ou session absente : HTTP 401. */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
