package br.com.esteira.exception;

/** Maps to HTTP 409 - the request conflicts with the current state. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
