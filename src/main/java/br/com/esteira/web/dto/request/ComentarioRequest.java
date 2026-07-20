package br.com.esteira.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ComentarioRequest(
        @NotNull Long autorId,
        @NotBlank String conteudo
) {}
