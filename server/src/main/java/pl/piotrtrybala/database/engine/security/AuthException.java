package pl.piotrtrybala.database.engine.security;

public class AuthException extends RuntimeException {
    public AuthException(String message) {
        super(message);
    }
}
