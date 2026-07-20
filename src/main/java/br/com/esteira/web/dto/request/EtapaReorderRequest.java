package br.com.esteira.web.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/** Batch reorder: the full list of stage ids in their new order. */
public record EtapaReorderRequest(
        @NotEmpty List<@NotNull Long> etapaIds
) {}
