package br.com.esteira.domain.model;

/** Row model for {@code etiqueta}. */
public record Etiqueta(
        Long id,
        Long projetoId,
        String nome,
        String cor
) {}
