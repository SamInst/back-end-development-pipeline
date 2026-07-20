package br.com.esteira.web.dto.response;

import br.com.esteira.domain.enums.PrioridadeTarefa;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/** Full task detail returned by GET /tarefas/{id}. */
public record TarefaDetailResponse(
        Long id,
        Long moduloId,
        Long etapaId,
        String codigo,
        String titulo,
        String descricao,
        PrioridadeTarefa prioridade,
        Integer ordem,
        UsuarioResumo autor,
        UsuarioResumo designado,
        OffsetDateTime inicioPrevisto,
        OffsetDateTime fimPrevisto,
        BigDecimal estimativaHoras,
        OffsetDateTime inicioReal,
        OffsetDateTime fimReal,
        BigDecimal horasGastas,
        boolean bloqueada,
        String motivoBloqueio,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        List<EtiquetaResponse> etiquetas,
        List<ChecklistItemResponse> checklist,
        List<ComentarioResponse> comentarios
) {}
