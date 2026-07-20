package br.com.esteira.domain.model;

/**
 * Credential projection of {@code usuario} used only by authentication. Kept
 * separate from {@link Usuario} so the password hash never rides along on the
 * read models exposed by the API.
 */
public record UsuarioAuth(
        Long id,
        String nome,
        String email,
        String senhaHash,
        boolean ativo
) {}
