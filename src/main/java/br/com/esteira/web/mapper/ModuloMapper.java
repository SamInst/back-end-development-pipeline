package br.com.esteira.web.mapper;

import br.com.esteira.domain.model.Modulo;
import br.com.esteira.web.dto.response.ModuloResponse;

public final class ModuloMapper {

    private ModuloMapper() {
    }

    public static ModuloResponse toResponse(Modulo m) {
        return new ModuloResponse(
                m.id(), m.projetoId(), m.nome(), m.descricao(), m.cor(), m.ordem(),
                m.arquivado(), m.createdAt(), m.updatedAt());
    }
}
