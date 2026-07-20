package br.com.esteira.service;

import br.com.esteira.domain.enums.PrioridadeTarefa;
import br.com.esteira.domain.model.Etapa;
import br.com.esteira.domain.model.Projeto;
import br.com.esteira.domain.repository.BoardQueryRepository;
import br.com.esteira.domain.repository.BoardQueryRepository.CardRow;
import br.com.esteira.domain.repository.BoardQueryRepository.EtiquetaRow;
import br.com.esteira.domain.repository.EtapaRepository;
import br.com.esteira.domain.repository.ProjetoRepository;
import br.com.esteira.exception.EntityNotFoundException;
import br.com.esteira.web.dto.response.BoardResponse;
import br.com.esteira.web.dto.response.BoardResponse.BoardEtapa;
import br.com.esteira.web.dto.response.BoardResponse.BoardModulo;
import br.com.esteira.web.dto.response.EtiquetaResponse;
import br.com.esteira.web.dto.response.TarefaCardResponse;
import br.com.esteira.web.dto.response.UsuarioResumo;
import br.com.esteira.web.mapper.ProjetoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BoardService {

    private final ProjetoRepository projetoRepository;
    private final EtapaRepository etapaRepository;
    private final BoardQueryRepository boardQueryRepository;

    public BoardService(ProjetoRepository projetoRepository,
                        EtapaRepository etapaRepository,
                        BoardQueryRepository boardQueryRepository) {
        this.projetoRepository = projetoRepository;
        this.etapaRepository = etapaRepository;
        this.boardQueryRepository = boardQueryRepository;
    }

    /**
     * Builds the whole board from two flat queries (cards + tags) and assembles it
     * in memory, grouping etapa -> modulo. The card rows arrive already ordered by
     * etapa.ordem -> modulo.ordem -> tarefa.ordem, so LinkedHashMap preserves order.
     */
    @Transactional(readOnly = true)
    public BoardResponse montar(long projetoId) {
        Projeto projeto = projetoRepository.findById(projetoId)
                .orElseThrow(() -> EntityNotFoundException.of("Projeto", projetoId));

        List<Etapa> etapas = etapaRepository.findByProjetoOrderByOrdem(projetoId);
        List<CardRow> cards = boardQueryRepository.fetchCards(projetoId);

        Map<Long, List<EtiquetaResponse>> tagsPorTarefa = boardQueryRepository.fetchEtiquetas(projetoId).stream()
                .collect(Collectors.groupingBy(EtiquetaRow::tarefaId, LinkedHashMap::new,
                        Collectors.mapping(
                                r -> new EtiquetaResponse(r.id(), r.projetoId(), r.nome(), r.cor()),
                                Collectors.toList())));

        Map<Long, List<CardRow>> porEtapa = cards.stream()
                .collect(Collectors.groupingBy(CardRow::etapaId, LinkedHashMap::new, Collectors.toList()));

        List<BoardEtapa> boardEtapas = new ArrayList<>(etapas.size());
        for (Etapa etapa : etapas) {
            List<CardRow> rows = porEtapa.getOrDefault(etapa.id(), List.of());

            // Group by module, keeping only modules that actually have tasks here.
            Map<Long, List<CardRow>> porModulo = rows.stream()
                    .collect(Collectors.groupingBy(CardRow::moduloId, LinkedHashMap::new, Collectors.toList()));

            List<BoardModulo> modulos = new ArrayList<>(porModulo.size());
            for (List<CardRow> moduloRows : porModulo.values()) {
                CardRow ref = moduloRows.get(0);
                List<TarefaCardResponse> tarefas = moduloRows.stream()
                        .map(r -> card(r, tagsPorTarefa)).toList();
                modulos.add(new BoardModulo(ref.moduloId(), ref.moduloNome(), ref.moduloCor(), tarefas));
            }

            boardEtapas.add(new BoardEtapa(
                    etapa.id(), etapa.nome(), etapa.ordem(), etapa.cor(), etapa.wipLimite(),
                    etapa.isFinal(), rows.size(), modulos));
        }

        return new BoardResponse(ProjetoMapper.toResumo(projeto), boardEtapas);
    }

    private TarefaCardResponse card(CardRow r, Map<Long, List<EtiquetaResponse>> tagsPorTarefa) {
        UsuarioResumo designado = r.designadoId() == null ? null
                : new UsuarioResumo(r.designadoId(), r.designadoNome(), r.designadoAvatarUrl());
        var progresso = new TarefaCardResponse.ChecklistProgress(r.checklistConcluidos(), r.checklistTotal());
        return new TarefaCardResponse(
                r.tarefaId(), r.codigo(), r.titulo(), PrioridadeTarefa.valueOf(r.prioridade()),
                designado, r.fimPrevisto(), r.bloqueada(),
                tagsPorTarefa.getOrDefault(r.tarefaId(), List.of()), progresso);
    }
}
