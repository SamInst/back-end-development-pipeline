package br.com.esteira.web.dto.response;

/** Minimal project projection used in the board header. */
public record ProjetoResumo(
        Long id,
        String nome,
        String slug
) {}
