package br.com.esteira.domain.model;

import br.com.esteira.domain.enums.PrioridadeTarefa;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Row model for {@code tarefa}. FKs stored as ids. */
public record Tarefa(
        Long id,
        Long moduloId,
        Long etapaId,
        String codigo,
        String titulo,
        String descricao,
        PrioridadeTarefa prioridade,
        Integer ordem,
        Long autorId,
        Long designadoId,
        OffsetDateTime inicioPrevisto,
        OffsetDateTime fimPrevisto,
        BigDecimal estimativaHoras,
        OffsetDateTime inicioReal,
        OffsetDateTime fimReal,
        BigDecimal horasGastas,
        boolean bloqueada,
        String motivoBloqueio,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
