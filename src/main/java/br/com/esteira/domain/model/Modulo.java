package br.com.esteira.domain.model;

import java.time.OffsetDateTime;

/** Row model for {@code modulo} (belongs to a project). */
public record Modulo(
        Long id,
        Long projetoId,
        String nome,
        String descricao,
        String cor,
        Integer ordem,
        boolean arquivado,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
