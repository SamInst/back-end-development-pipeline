package br.com.esteira.domain.model;

import br.com.esteira.domain.enums.StatusProjeto;

import java.time.LocalDate;
import java.time.OffsetDateTime;

/** Row model for {@code projeto}. FK stored as {@code ownerId}. */
public record Projeto(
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
