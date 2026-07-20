package br.com.esteira.web.mapper;

import br.com.esteira.domain.model.Comentario;
import br.com.esteira.web.dto.response.ComentarioResponse;
import br.com.esteira.web.dto.response.UsuarioResumo;

public final class ComentarioMapper {

    private ComentarioMapper() {
    }

    /** autor is resolved by the service and passed in. */
    public static ComentarioResponse toResponse(Comentario c, UsuarioResumo autor) {
        return new ComentarioResponse(
                c.id(), c.tarefaId(), autor, c.conteudo(), c.createdAt(), c.updatedAt());
    }
}
