package br.com.esteira.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ModuloRequest(
        @NotBlank @Size(max = 120) String nome,
        String descricao,
        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "cor deve ser hex #RRGGBB") String cor
) {}
