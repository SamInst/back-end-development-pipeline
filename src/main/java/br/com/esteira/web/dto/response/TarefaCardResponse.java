package br.com.esteira.web.dto.response;

import br.com.esteira.domain.enums.PrioridadeTarefa;

import java.time.OffsetDateTime;
import java.util.List;

/** Card summary shown on the board. */
public record TarefaCardResponse(
        Long id,
        String codigo,
        String titulo,
        PrioridadeTarefa prioridade,
        UsuarioResumo designado,
        OffsetDateTime fimPrevisto,
        boolean bloqueada,
        List<EtiquetaResponse> etiquetas,
        ChecklistProgress checklist
) {
    /** Checklist progress, rendered by the frontend as e.g. "3/5". */
    public record ChecklistProgress(int concluidos, int total) {}
}
