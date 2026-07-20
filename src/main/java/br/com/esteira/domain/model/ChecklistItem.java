package br.com.esteira.domain.model;

import java.time.OffsetDateTime;

/** Row model for {@code checklist_item}. */
public record ChecklistItem(
        Long id,
        Long tarefaId,
        String descricao,
        boolean concluido,
        Integer ordem,
        OffsetDateTime createdAt
) {}
