package br.com.esteira.web.dto.request;

import br.com.esteira.domain.enums.StatusProjeto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ProjetoRequest(
        @NotBlank @Size(max = 150) String nome,
        @NotBlank @Size(max = 60) @Pattern(regexp = "^[A-Z][A-Z0-9]{1,59}$",
                message = "slug deve conter apenas letras maiúsculas e dígitos") String slug,
        String descricao,
        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "cor deve ser hex #RRGGBB") String cor,
        StatusProjeto status,
        LocalDate dataInicio,
        LocalDate dataFim,
        @NotNull Long ownerId
) {}
