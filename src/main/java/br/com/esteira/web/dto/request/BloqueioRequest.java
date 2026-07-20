package br.com.esteira.web.dto.request;

import jakarta.validation.constraints.NotNull;

/** motivo is required when bloqueada is true - enforced in the service. */
public record BloqueioRequest(
        @NotNull Boolean bloqueada,
        String motivo
) {}
