package br.com.esteira.exception;

/** Maps to HTTP 404. */
public class EntityNotFoundException extends RuntimeException {

    public EntityNotFoundException(String message) {
        super(message);
    }

    public static EntityNotFoundException of(String entidade, Object id) {
        return new EntityNotFoundException(entidade + " não encontrado(a): " + id);
    }
}
