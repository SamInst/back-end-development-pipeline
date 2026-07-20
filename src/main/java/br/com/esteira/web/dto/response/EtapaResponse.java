package br.com.esteira.web.dto.response;

import java.time.OffsetDateTime;

public record EtapaResponse(
        Long id,
        Long projetoId,
        String nome,
        String cor,
        Integer ordem,
        Integer wipLimite,
        boolean isInicial,
        boolean isFinal,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
