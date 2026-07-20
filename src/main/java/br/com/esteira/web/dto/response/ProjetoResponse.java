package br.com.esteira.web.dto.response;

import br.com.esteira.domain.enums.StatusProjeto;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record ProjetoResponse(
        Long id,
        String nome,
        String slug,
        String descricao,
        String cor,
        StatusProjeto status,
        LocalDate dataInicio,
        LocalDate dataFim,
        Long ownerId,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
