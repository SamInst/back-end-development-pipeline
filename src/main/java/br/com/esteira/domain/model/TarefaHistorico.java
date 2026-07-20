package br.com.esteira.domain.model;

import java.time.OffsetDateTime;

/** Row model for {@code tarefa_historico}. {@code etapaOrigem} is null on creation. */
public record TarefaHistorico(
        Long id,
        Long tarefaId,
        Long etapaOrigem,
        Long etapaDestino,
        Long usuarioId,
        OffsetDateTime movidoEm
) {}
