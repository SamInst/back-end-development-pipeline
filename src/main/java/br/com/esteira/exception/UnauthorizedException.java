package br.com.esteira.exception;

/** Bad credentials on login. Mapped to HTTP 401 by the global handler. */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
