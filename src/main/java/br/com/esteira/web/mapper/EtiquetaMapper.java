package br.com.esteira.web.mapper;

import br.com.esteira.domain.model.Etiqueta;
import br.com.esteira.web.dto.response.EtiquetaResponse;

public final class EtiquetaMapper {

    private EtiquetaMapper() {
    }

    public static EtiquetaResponse toResponse(Etiqueta e) {
        return new EtiquetaResponse(e.id(), e.projetoId(), e.nome(), e.cor());
    }
}
