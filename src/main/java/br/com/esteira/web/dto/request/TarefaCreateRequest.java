package br.com.esteira.web.dto.request;

import br.com.esteira.domain.enums.PrioridadeTarefa;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** The stage is not accepted here: new tasks land in the project's is_inicial stage. */
public record TarefaCreateRequest(
        @NotNull Long moduloId,
        @NotBlank @Size(max = 200) String titulo,
        String descricao,
        PrioridadeTarefa prioridade,
        @NotNull Long autorId,
        Long designadoId,
        OffsetDateTime inicioPrevisto,
        OffsetDateTime fimPrevisto,
        @PositiveOrZero BigDecimal estimativaHoras
) {}
