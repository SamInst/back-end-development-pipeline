package br.com.esteira.web.mapper;

import br.com.esteira.domain.model.ChecklistItem;
import br.com.esteira.web.dto.response.ChecklistItemResponse;

public final class ChecklistItemMapper {

    private ChecklistItemMapper() {
    }

    public static ChecklistItemResponse toResponse(ChecklistItem c) {
        return new ChecklistItemResponse(
                c.id(), c.tarefaId(), c.descricao(), c.concluido(), c.ordem(), c.createdAt());
    }
}
