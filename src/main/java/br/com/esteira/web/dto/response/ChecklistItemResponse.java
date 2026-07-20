package br.com.esteira.web.dto.response;

import java.time.OffsetDateTime;

public record ChecklistItemResponse(
        Long id,
        Long tarefaId,
        String descricao,
        boolean concluido,
        Integer ordem,
        OffsetDateTime createdAt
) {}
