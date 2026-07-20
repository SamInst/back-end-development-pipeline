package br.com.esteira.web.dto.response;

import java.time.OffsetDateTime;

public record ComentarioResponse(
        Long id,
        Long tarefaId,
        UsuarioResumo autor,
        String conteudo,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
