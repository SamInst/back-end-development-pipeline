package br.com.esteira.web.dto.request;

import jakarta.validation.constraints.NotBlank;

/** {@code login} is matched against {@code usuario.email}. */
public record LoginRequest(
        @NotBlank String login,
        @NotBlank String senha
) {}
