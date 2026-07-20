package br.com.esteira.web.mapper;

import br.com.esteira.domain.model.Tarefa;
import br.com.esteira.web.dto.response.ChecklistItemResponse;
import br.com.esteira.web.dto.response.ComentarioResponse;
import br.com.esteira.web.dto.response.EtiquetaResponse;
import br.com.esteira.web.dto.response.TarefaCardResponse;
import br.com.esteira.web.dto.response.TarefaCardResponse.ChecklistProgress;
import br.com.esteira.web.dto.response.TarefaDetailResponse;
import br.com.esteira.web.dto.response.UsuarioResumo;

import java.util.List;

/**
 * Composite pieces (autor/designado resumo, etiquetas, checklist, comentarios)
 * are resolved by the service and passed in - the mapper stays a pure function.
 */
public final class TarefaMapper {

    private TarefaMapper() {
    }

    public static TarefaCardResponse toCard(Tarefa t,
                                            UsuarioResumo designado,
                                            List<EtiquetaResponse> etiquetas,
                                            ChecklistProgress checklist) {
        return new TarefaCardResponse(
                t.id(), t.codigo(), t.titulo(), t.prioridade(), designado,
                t.fimPrevisto(), t.bloqueada(), etiquetas, checklist);
    }

    public static TarefaDetailResponse toDetail(Tarefa t,
                                                UsuarioResumo autor,
                                                UsuarioResumo designado,
                                                List<EtiquetaResponse> etiquetas,
                                                List<ChecklistItemResponse> checklist,
                                                List<ComentarioResponse> comentarios) {
        return new TarefaDetailResponse(
                t.id(), t.moduloId(), t.etapaId(), t.codigo(), t.titulo(), t.descricao(),
                t.prioridade(), t.ordem(), autor, designado,
                t.inicioPrevisto(), t.fimPrevisto(), t.estimativaHoras(),
                t.inicioReal(), t.fimReal(), t.horasGastas(), t.bloqueada(), t.motivoBloqueio(),
                t.createdAt(), t.updatedAt(), etiquetas, checklist, comentarios);
    }
}
