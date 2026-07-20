package br.com.esteira.web.dto.request;

import jakarta.validation.constraints.NotNull;

public record ChecklistToggleRequest(
        @NotNull Boolean concluido
) {}
