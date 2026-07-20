package br.com.esteira.web.mapper;

import br.com.esteira.domain.model.Usuario;
import br.com.esteira.web.dto.request.UsuarioRequest;
import br.com.esteira.web.dto.response.UsuarioResponse;
import br.com.esteira.web.dto.response.UsuarioResumo;

public final class UsuarioMapper {

    private UsuarioMapper() {
    }

    public static UsuarioResponse toResponse(Usuario u) {
        return new UsuarioResponse(
                u.id(), u.nome(), u.email(), u.avatarUrl(), u.ativo(), u.createdAt(), u.updatedAt());
    }

    public static UsuarioResumo toResumo(Usuario u) {
        return u == null ? null : new UsuarioResumo(u.id(), u.nome(), u.avatarUrl());
    }

    /** Builds an insert model (id/timestamps owned by the DB). ativo defaults to true. */
    public static Usuario toNewModel(UsuarioRequest r) {
        return new Usuario(null, r.nome(), r.email(), r.avatarUrl(), true, null, null);
    }
}
