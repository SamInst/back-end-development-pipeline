package br.com.esteira.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record EtapaRequest(
        @NotBlank @Size(max = 80) String nome,
        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "cor deve ser hex #RRGGBB") String cor,
        @Positive Integer wipLimite,
        Boolean isInicial,
        Boolean isFinal
) {}
