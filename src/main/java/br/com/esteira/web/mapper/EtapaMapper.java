package br.com.esteira.web.mapper;

import br.com.esteira.domain.model.Etapa;
import br.com.esteira.web.dto.response.EtapaResponse;

public final class EtapaMapper {

    private EtapaMapper() {
    }

    public static EtapaResponse toResponse(Etapa e) {
        return new EtapaResponse(
                e.id(), e.projetoId(), e.nome(), e.cor(), e.ordem(), e.wipLimite(),
                e.isInicial(), e.isFinal(), e.createdAt(), e.updatedAt());
    }
}
