package br.com.esteira.service;

import br.com.esteira.domain.model.Etapa;
import br.com.esteira.domain.model.Projeto;
import br.com.esteira.domain.model.Tarefa;
import br.com.esteira.domain.model.TarefaHistorico;
import br.com.esteira.domain.repository.EtapaRepository;
import br.com.esteira.domain.repository.ProjetoRepository;
import br.com.esteira.domain.repository.TarefaHistoricoRepository;
import br.com.esteira.domain.repository.TarefaRepository;
import br.com.esteira.exception.BusinessException;
import br.com.esteira.exception.ConflictException;
import br.com.esteira.exception.EntityNotFoundException;
import br.com.esteira.web.dto.request.EtapaReorderRequest;
import br.com.esteira.web.dto.request.EtapaRequest;
import br.com.esteira.web.dto.response.EtapaResponse;
import br.com.esteira.web.mapper.EtapaMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class EtapaService {

    private static final String COR_PADRAO = "#94A3B8";

    private final EtapaRepository etapaRepository;
    private final TarefaRepository tarefaRepository;
    private final TarefaHistoricoRepository historicoRepository;
    private final ProjetoRepository projetoRepository;

    public EtapaService(EtapaRepository etapaRepository,
                        TarefaRepository tarefaRepository,
                        TarefaHistoricoRepository historicoRepository,
                        ProjetoRepository projetoRepository) {
        this.etapaRepository = etapaRepository;
        this.tarefaRepository = tarefaRepository;
        this.historicoRepository = historicoRepository;
        this.projetoRepository = projetoRepository;
    }

    @Transactional(readOnly = true)
    public List<EtapaResponse> listar(long projetoId) {
        exigirProjeto(projetoId);
        return etapaRepository.findByProjetoOrderByOrdem(projetoId).stream()
                .map(EtapaMapper::toResponse).toList();
    }

    @Transactional
    public EtapaResponse criar(long projetoId, EtapaRequest req) {
        exigirProjeto(projetoId);
        boolean inicial = Boolean.TRUE.equals(req.isInicial());
        if (inicial && etapaRepository.findInicialByProjeto(projetoId).isPresent()) {
            throw new BusinessException("o projeto já possui uma etapa inicial");
        }
        int ordem = etapaRepository.nextOrdem(projetoId);
        Etapa nova = new Etapa(
                null, projetoId, req.nome(),
                req.cor() != null ? req.cor() : COR_PADRAO,
                ordem, req.wipLimite(), inicial, Boolean.TRUE.equals(req.isFinal()), null, null);
        long id = etapaRepository.insert(nova);
        return EtapaMapper.toResponse(carregar(id));
    }

    @Transactional
    public EtapaResponse atualizar(long id, EtapaRequest req) {
        Etapa atual = carregar(id);
        boolean inicial = Boolean.TRUE.equals(req.isInicial());
        if (inicial && !atual.isInicial()) {
            etapaRepository.findInicialByProjeto(atual.projetoId())
                    .filter(e -> !e.id().equals(id))
                    .ifPresent(e -> {
                        throw new BusinessException("o projeto já possui uma etapa inicial");
                    });
        }
        Etapa atualizada = new Etapa(
                atual.id(), atual.projetoId(), req.nome(),
                req.cor() != null ? req.cor() : atual.cor(),
                atual.ordem(), req.wipLimite(), inicial, Boolean.TRUE.equals(req.isFinal()),
                atual.createdAt(), atual.updatedAt());
        etapaRepository.update(atualizada);
        return EtapaMapper.toResponse(carregar(id));
    }

    /**
     * Batch reorder. The unique (projeto_id, ordem) constraint is DEFERRABLE, so
     * rewriting every row inside one transaction tolerates transient collisions.
     */
    @Transactional
    public List<EtapaResponse> reordenar(long projetoId, EtapaReorderRequest req) {
        exigirProjeto(projetoId);
        List<Etapa> etapas = etapaRepository.findByProjetoOrderByOrdem(projetoId);
        Set<Long> idsProjeto = new HashSet<>(etapas.stream().map(Etapa::id).toList());
        if (req.etapaIds().size() != etapas.size() || !idsProjeto.containsAll(req.etapaIds())) {
            throw new BusinessException("a reordenação deve conter exatamente as etapas do projeto");
        }
        int ordem = 1;
        for (Long etapaId : req.etapaIds()) {
            etapaRepository.updateOrdem(etapaId, ordem++);
        }
        return etapaRepository.findByProjetoOrderByOrdem(projetoId).stream()
                .map(EtapaMapper::toResponse).toList();
    }

    /**
     * Delete a stage. Refuses (409) if it holds tasks unless ?migrarPara is given,
     * in which case the tasks are moved first (with history) and then the stage is
     * removed. Never deletes the sole initial stage.
     */
    @Transactional
    public void excluir(long id, Long migrarPara) {
        Etapa etapa = carregar(id);
        if (etapa.isInicial()) {
            throw new ConflictException("não é possível remover a etapa inicial do projeto");
        }

        int tarefas = tarefaRepository.countByEtapa(id);
        if (tarefas > 0) {
            if (migrarPara == null) {
                throw new ConflictException(
                        "a etapa possui " + tarefas + " tarefa(s); informe ?migrarPara={etapaId} para migrá-las");
            }
            migrarTarefas(etapa, migrarPara);
        }
        etapaRepository.deleteById(id);
    }

    private void migrarTarefas(Etapa origem, Long destinoId) {
        if (destinoId.equals(origem.id())) {
            throw new BusinessException("etapa de destino da migração deve ser diferente da que será removida");
        }
        Etapa destino = carregar(destinoId);
        if (!destino.projetoId().equals(origem.projetoId())) {
            throw new BusinessException("etapa de destino pertence a outro projeto");
        }

        // Actor for the migration history: the project owner.
        Projeto projeto = projetoRepository.findById(origem.projetoId())
                .orElseThrow(() -> EntityNotFoundException.of("Projeto", origem.projetoId()));
        OffsetDateTime agora = OffsetDateTime.now();

        for (Tarefa t : tarefaRepository.findByEtapaOrderByOrdem(origem.id())) {
            tarefaRepository.updateEtapaAndOrdem(t.id(), destino.id(), t.ordem());
            historicoRepository.insert(new TarefaHistorico(
                    null, t.id(), origem.id(), destino.id(), projeto.ownerId(), agora));
            if (destino.isFinal()) {
                tarefaRepository.setFimRealIfNull(t.id(), agora);
            } else {
                tarefaRepository.clearFimReal(t.id());
            }
        }
    }

    private Etapa carregar(long id) {
        return etapaRepository.findById(id)
                .orElseThrow(() -> EntityNotFoundException.of("Etapa", id));
    }

    private void exigirProjeto(long projetoId) {
        if (projetoRepository.findById(projetoId).isEmpty()) {
            throw EntityNotFoundException.of("Projeto", projetoId);
        }
    }
}
