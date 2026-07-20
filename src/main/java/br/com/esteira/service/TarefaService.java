package br.com.esteira.service;

import br.com.esteira.domain.enums.PrioridadeTarefa;
import br.com.esteira.domain.model.Comentario;
import br.com.esteira.domain.model.Etapa;
import br.com.esteira.domain.model.Modulo;
import br.com.esteira.domain.model.Projeto;
import br.com.esteira.domain.model.Tarefa;
import br.com.esteira.domain.model.TarefaHistorico;
import br.com.esteira.domain.model.Usuario;
import br.com.esteira.domain.repository.ChecklistItemRepository;
import br.com.esteira.domain.repository.ComentarioRepository;
import br.com.esteira.domain.repository.EtapaRepository;
import br.com.esteira.domain.repository.EtiquetaRepository;
import br.com.esteira.domain.repository.ModuloRepository;
import br.com.esteira.domain.repository.ProjetoRepository;
import br.com.esteira.domain.repository.TarefaHistoricoRepository;
import br.com.esteira.domain.repository.TarefaRepository;
import br.com.esteira.domain.repository.UsuarioRepository;
import br.com.esteira.exception.BusinessException;
import br.com.esteira.exception.EntityNotFoundException;
import br.com.esteira.web.dto.request.BloqueioRequest;
import br.com.esteira.web.dto.request.MoverTarefaRequest;
import br.com.esteira.web.dto.request.TarefaCreateRequest;
import br.com.esteira.web.dto.request.TarefaReorderRequest;
import br.com.esteira.web.dto.request.TarefaUpdateRequest;
import br.com.esteira.web.dto.response.ComentarioResponse;
import br.com.esteira.web.dto.response.EtiquetaResponse;
import br.com.esteira.web.dto.response.TarefaDetailResponse;
import br.com.esteira.web.dto.response.UsuarioResumo;
import br.com.esteira.web.mapper.ChecklistItemMapper;
import br.com.esteira.web.mapper.ComentarioMapper;
import br.com.esteira.web.mapper.EtiquetaMapper;
import br.com.esteira.web.mapper.TarefaMapper;
import br.com.esteira.web.mapper.UsuarioMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TarefaService {

    private final TarefaRepository tarefaRepository;
    private final ModuloRepository moduloRepository;
    private final EtapaRepository etapaRepository;
    private final ProjetoRepository projetoRepository;
    private final UsuarioRepository usuarioRepository;
    private final TarefaHistoricoRepository historicoRepository;
    private final EtiquetaRepository etiquetaRepository;
    private final ChecklistItemRepository checklistRepository;
    private final ComentarioRepository comentarioRepository;

    public TarefaService(TarefaRepository tarefaRepository,
                         ModuloRepository moduloRepository,
                         EtapaRepository etapaRepository,
                         ProjetoRepository projetoRepository,
                         UsuarioRepository usuarioRepository,
                         TarefaHistoricoRepository historicoRepository,
                         EtiquetaRepository etiquetaRepository,
                         ChecklistItemRepository checklistRepository,
                         ComentarioRepository comentarioRepository) {
        this.tarefaRepository = tarefaRepository;
        this.moduloRepository = moduloRepository;
        this.etapaRepository = etapaRepository;
        this.projetoRepository = projetoRepository;
        this.usuarioRepository = usuarioRepository;
        this.historicoRepository = historicoRepository;
        this.etiquetaRepository = etiquetaRepository;
        this.checklistRepository = checklistRepository;
        this.comentarioRepository = comentarioRepository;
    }

    @Transactional(readOnly = true)
    public TarefaDetailResponse buscar(long id) {
        return montarDetalhe(carregar(id));
    }

    /**
     * Creates a task in the project's initial stage, generating a sequential code
     * {slug}-{n}. The project row is locked (SELECT ... FOR UPDATE) so concurrent
     * inserts serialize on the code sequence. Writes the first history row with
     * etapa_origem = null.
     */
    @Transactional
    public TarefaDetailResponse criar(long projetoId, TarefaCreateRequest req) {
        // Lock the project first to serialize code generation.
        Projeto projeto = projetoRepository.lockById(projetoId)
                .orElseThrow(() -> EntityNotFoundException.of("Projeto", projetoId));

        Modulo modulo = moduloRepository.findById(req.moduloId())
                .orElseThrow(() -> EntityNotFoundException.of("Módulo", req.moduloId()));
        if (!modulo.projetoId().equals(projetoId)) {
            throw new BusinessException("o módulo não pertence ao projeto informado");
        }

        Etapa inicial = etapaRepository.findInicialByProjeto(projetoId)
                .orElseThrow(() -> new BusinessException("o projeto não possui etapa inicial"));

        if (!usuarioRepository.existsById(req.autorId())) {
            throw new BusinessException("autor não encontrado: " + req.autorId());
        }
        if (req.designadoId() != null && !usuarioRepository.existsById(req.designadoId())) {
            throw new BusinessException("designado não encontrado: " + req.designadoId());
        }

        int n = tarefaRepository.nextSequenceForProjeto(projetoId);
        String codigo = projeto.slug() + "-" + n;
        int ordem = tarefaRepository.countByEtapa(inicial.id()); // append to the column
        PrioridadeTarefa prioridade = req.prioridade() != null ? req.prioridade() : PrioridadeTarefa.MEDIA;

        Tarefa nova = new Tarefa(
                null, modulo.id(), inicial.id(), codigo, req.titulo(), req.descricao(),
                prioridade, ordem, req.autorId(), req.designadoId(),
                req.inicioPrevisto(), req.fimPrevisto(), req.estimativaHoras(),
                null, null, BigDecimal.ZERO, false, null, null, null);

        long id = tarefaRepository.insert(nova);

        // First history row: creation, origem = null.
        historicoRepository.insert(new TarefaHistorico(
                null, id, null, inicial.id(), req.autorId(), OffsetDateTime.now()));

        return montarDetalhe(carregar(id));
    }

    @Transactional
    public TarefaDetailResponse atualizar(long id, TarefaUpdateRequest req) {
        Tarefa atual = carregar(id);

        Modulo modulo = moduloRepository.findById(req.moduloId())
                .orElseThrow(() -> EntityNotFoundException.of("Módulo", req.moduloId()));
        Long projetoAtual = projetoDoModulo(atual.moduloId());
        if (!modulo.projetoId().equals(projetoAtual)) {
            throw new BusinessException("não é possível mover a tarefa para um módulo de outro projeto");
        }
        if (req.designadoId() != null && !usuarioRepository.existsById(req.designadoId())) {
            throw new BusinessException("designado não encontrado: " + req.designadoId());
        }

        Tarefa atualizada = new Tarefa(
                atual.id(), req.moduloId(), atual.etapaId(), atual.codigo(), req.titulo(), req.descricao(),
                req.prioridade(), atual.ordem(), atual.autorId(), req.designadoId(),
                req.inicioPrevisto(), req.fimPrevisto(), req.estimativaHoras(),
                atual.inicioReal(), atual.fimReal(),
                req.horasGastas() != null ? req.horasGastas() : atual.horasGastas(),
                atual.bloqueada(), atual.motivoBloqueio(), atual.createdAt(), atual.updatedAt());

        tarefaRepository.update(atualizada);
        return montarDetalhe(carregar(id));
    }

    @Transactional
    public void excluir(long id) {
        carregar(id);
        tarefaRepository.deleteById(id);
    }

    /**
     * Moves a task to another stage. On a real stage change:
     *   1. records history (origem, destino, user, now)
     *   2. destino is_final  -> set fim_real if null
     *   3. destino not final -> clear fim_real
     *   4. origem is_inicial and inicio_real null -> set inicio_real
     *   5. WIP limit on destino is enforced (422)
     * A move within the same stage is treated as a reorder (no history/side effects).
     */
    @Transactional
    public TarefaDetailResponse mover(long id, MoverTarefaRequest req) {
        Tarefa tarefa = carregar(id);
        Etapa destino = etapaRepository.findById(req.etapaId())
                .orElseThrow(() -> EntityNotFoundException.of("Etapa", req.etapaId()));

        Long projetoTarefa = projetoDoModulo(tarefa.moduloId());
        if (!destino.projetoId().equals(projetoTarefa)) {
            throw new BusinessException("a etapa de destino pertence a outro projeto");
        }
        if (!usuarioRepository.existsById(req.usuarioId())) {
            throw new BusinessException("usuário não encontrado: " + req.usuarioId());
        }

        // Optional cross-module move: a card may change (stage, module) in one drop.
        long moduloDestino = tarefa.moduloId();
        if (req.moduloId() != null && !req.moduloId().equals(tarefa.moduloId())) {
            Modulo modulo = moduloRepository.findById(req.moduloId())
                    .orElseThrow(() -> EntityNotFoundException.of("Módulo", req.moduloId()));
            if (!modulo.projetoId().equals(projetoTarefa)) {
                throw new BusinessException("o módulo de destino pertence a outro projeto");
            }
            moduloDestino = modulo.id();
        }

        // Same stage -> reorder (and possibly re-module) without history/side effects.
        if (tarefa.etapaId().equals(destino.id())) {
            tarefaRepository.updateModuloEtapaAndOrdem(id, moduloDestino, destino.id(), req.ordem());
            return montarDetalhe(carregar(id));
        }

        // WIP limit: open tasks already in destino, plus this task if it stays open.
        if (destino.wipLimite() != null) {
            int projetado = tarefaRepository.countOpenByEtapa(destino.id()) + (destino.isFinal() ? 0 : 1);
            if (projetado > destino.wipLimite()) {
                throw new BusinessException(
                        "limite WIP da etapa '" + destino.nome() + "' (" + destino.wipLimite() + ") seria excedido");
            }
        }

        Etapa origem = etapaRepository.findById(tarefa.etapaId())
                .orElseThrow(() -> EntityNotFoundException.of("Etapa", tarefa.etapaId()));
        OffsetDateTime agora = OffsetDateTime.now();

        tarefaRepository.updateModuloEtapaAndOrdem(id, moduloDestino, destino.id(), req.ordem());
        historicoRepository.insert(new TarefaHistorico(
                null, id, origem.id(), destino.id(), req.usuarioId(), agora));

        if (origem.isInicial() && tarefa.inicioReal() == null) {
            tarefaRepository.setInicioRealIfNull(id, agora);
        }
        if (destino.isFinal()) {
            tarefaRepository.setFimRealIfNull(id, agora);
        } else {
            tarefaRepository.clearFimReal(id);
        }

        return montarDetalhe(carregar(id));
    }

    @Transactional
    public TarefaDetailResponse alterarBloqueio(long id, BloqueioRequest req) {
        carregar(id);
        boolean bloquear = Boolean.TRUE.equals(req.bloqueada());
        if (bloquear && (req.motivo() == null || req.motivo().isBlank())) {
            throw new BusinessException("motivo é obrigatório para bloquear a tarefa");
        }
        tarefaRepository.updateBloqueio(id, bloquear, bloquear ? req.motivo() : null);
        return montarDetalhe(carregar(id));
    }

    /**
     * Batch reorder within a single stage. {id} anchors the stage; every id in the
     * payload must belong to that same stage. Ordem is rewritten by position.
     */
    @Transactional
    public void reordenar(long anchorTarefaId, TarefaReorderRequest req) {
        Tarefa anchor = carregar(anchorTarefaId);
        long etapaId = anchor.etapaId();

        Set<Long> idsNaEtapa = new HashSet<>(
                tarefaRepository.findByEtapaOrderByOrdem(etapaId).stream().map(Tarefa::id).toList());
        if (!idsNaEtapa.containsAll(req.tarefaIds())) {
            throw new BusinessException("todas as tarefas da reordenação devem pertencer à mesma etapa");
        }

        int ordem = 0;
        for (Long tarefaId : req.tarefaIds()) {
            tarefaRepository.updateOrdem(tarefaId, ordem++);
        }
    }

    // --- helpers ------------------------------------------------------------

    Tarefa carregar(long id) {
        return tarefaRepository.findById(id)
                .orElseThrow(() -> EntityNotFoundException.of("Tarefa", id));
    }

    private Long projetoDoModulo(long moduloId) {
        return moduloRepository.findById(moduloId)
                .orElseThrow(() -> EntityNotFoundException.of("Módulo", moduloId))
                .projetoId();
    }

    /** Assembles the full task detail (author, assignee, tags, checklist, comments). */
    private TarefaDetailResponse montarDetalhe(Tarefa t) {
        UsuarioResumo autor = usuarioRepository.findById(t.autorId())
                .map(UsuarioMapper::toResumo).orElse(null);
        UsuarioResumo designado = t.designadoId() == null ? null
                : usuarioRepository.findById(t.designadoId()).map(UsuarioMapper::toResumo).orElse(null);

        List<EtiquetaResponse> etiquetas = etiquetaRepository.findByTarefa(t.id()).stream()
                .map(EtiquetaMapper::toResponse).toList();

        var checklist = checklistRepository.findByTarefaOrderByOrdem(t.id()).stream()
                .map(ChecklistItemMapper::toResponse).toList();

        List<Comentario> comentarios = comentarioRepository.findByTarefaOrderByCreatedAt(t.id());
        Set<Long> autorIds = new LinkedHashSet<>(comentarios.stream().map(Comentario::autorId).toList());
        Map<Long, UsuarioResumo> autores = usuarioRepository.findAllByIds(autorIds).stream()
                .collect(Collectors.toMap(Usuario::id, UsuarioMapper::toResumo));
        List<ComentarioResponse> comentarioResponses = comentarios.stream()
                .map(c -> ComentarioMapper.toResponse(c, autores.get(c.autorId())))
                .toList();

        return TarefaMapper.toDetail(t, autor, designado, etiquetas, checklist, comentarioResponses);
    }
}
