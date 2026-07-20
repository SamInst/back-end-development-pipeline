package br.com.esteira.domain.model;

import java.time.OffsetDateTime;

/** Row model for {@code comentario}. */
public record Comentario(
        Long id,
        Long tarefaId,
        Long autorId,
        String conteudo,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
