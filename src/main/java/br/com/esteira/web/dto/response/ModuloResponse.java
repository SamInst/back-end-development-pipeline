package br.com.esteira.web.dto.response;

import java.time.OffsetDateTime;

public record ModuloResponse(
        Long id,
        Long projetoId,
        String nome,
        String descricao,
        String cor,
        Integer ordem,
        boolean arquivado,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
