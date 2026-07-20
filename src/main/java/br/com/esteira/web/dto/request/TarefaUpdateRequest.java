package br.com.esteira.web.dto.request;

import br.com.esteira.domain.enums.PrioridadeTarefa;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Stage changes go through /mover; blocking through /bloqueio. Neither is editable here. */
public record TarefaUpdateRequest(
        @NotNull Long moduloId,
        @NotBlank @Size(max = 200) String titulo,
        String descricao,
        @NotNull PrioridadeTarefa prioridade,
        Long designadoId,
        OffsetDateTime inicioPrevisto,
        OffsetDateTime fimPrevisto,
        @PositiveOrZero BigDecimal estimativaHoras,
        @PositiveOrZero BigDecimal horasGastas
) {}
