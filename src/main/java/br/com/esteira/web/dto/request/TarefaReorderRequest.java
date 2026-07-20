package br.com.esteira.web.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/** Batch reorder within a single stage: task ids in their new order. */
public record TarefaReorderRequest(
        @NotEmpty List<@NotNull Long> tarefaIds
) {}
