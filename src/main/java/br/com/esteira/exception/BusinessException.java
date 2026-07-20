package br.com.esteira.exception;

/** Maps to HTTP 422 - a business rule was violated. */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
