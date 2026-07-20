package br.com.esteira.web.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * usuarioId is required so the move can be recorded in tarefa_historico.
 * moduloId is optional: supplied only for cross-module drops on the board, where
 * a card changes both its stage and its module in a single move.
 */
public record MoverTarefaRequest(
        @NotNull Long etapaId,
        @NotNull @PositiveOrZero Integer ordem,
        @NotNull Long usuarioId,
        Long moduloId
) {}
