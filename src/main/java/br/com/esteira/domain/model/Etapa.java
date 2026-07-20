package br.com.esteira.domain.model;

import java.time.OffsetDateTime;

/** Row model for {@code etapa} (a board column). */
public record Etapa(
        Long id,
        Long projetoId,
        String nome,
        String cor,
        Integer ordem,
        Integer wipLimite,
        boolean isInicial,
        boolean isFinal,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
