package br.com.esteira.web.dto.response;

import java.time.OffsetDateTime;

public record UsuarioResponse(
        Long id,
        String nome,
        String email,
        String avatarUrl,
        boolean ativo,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
