package br.com.esteira.web.dto.response;

/** Minimal user projection embedded in cards, comments and task detail. */
public record UsuarioResumo(
        Long id,
        String nome,
        String avatarUrl
) {}
