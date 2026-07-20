package br.com.esteira.service;

import br.com.esteira.domain.enums.StatusProjeto;
import br.com.esteira.domain.model.Etapa;
import br.com.esteira.domain.model.Projeto;
import br.com.esteira.domain.repository.EtapaRepository;
import br.com.esteira.domain.repository.ProjetoRepository;
import br.com.esteira.domain.repository.UsuarioRepository;
import br.com.esteira.exception.BusinessException;
import br.com.esteira.exception.ConflictException;
import br.com.esteira.exception.EntityNotFoundException;
import br.com.esteira.web.dto.request.ProjetoRequest;
import br.com.esteira.web.dto.response.ProjetoResponse;
import br.com.esteira.web.mapper.ProjetoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjetoService {

    /** Default board seeded on project creation: {nome, ordem, cor, is_inicial, is_final}. */
    private record EtapaPadrao(String nome, int ordem, String cor, boolean inicial, boolean fim) {}

    private static final List<EtapaPadrao> ETAPAS_PADRAO = List.of(
            new EtapaPadrao("A FAZER", 1, "#94A3B8", true, false),
            new EtapaPadrao("EM DESENVOLVIMENTO", 2, "#3B82F6", false, false),
            new EtapaPadrao("HOMOLOGAÇÃO", 3, "#F59E0B", false, false),
            new EtapaPadrao("PRODUÇÃO", 4, "#22C55E", false, true));

    private final ProjetoRepository projetoRepository;
    private final UsuarioRepository usuarioRepository;
    private final EtapaRepository etapaRepository;

    public ProjetoService(ProjetoRepository projetoRepository,
                          UsuarioRepository usuarioRepository,
                          EtapaRepository etapaRepository) {
        this.projetoRepository = projetoRepository;
        this.usuarioRepository = usuarioRepository;
        this.etapaRepository = etapaRepository;
    }

    @Transactional(readOnly = true)
    public List<ProjetoResponse> listar(StatusProjeto status) {
        List<Projeto> projetos = status == null
                ? projetoRepository.findAll()
                : projetoRepository.findByStatus(status);
        return projetos.stream().map(ProjetoMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProjetoResponse buscar(long id) {
        return ProjetoMapper.toResponse(carregar(id));
    }

    @Transactional
    public ProjetoResponse criar(ProjetoRequest req) {
        if (!usuarioRepository.existsById(req.ownerId())) {
            throw new BusinessException("owner não encontrado: " + req.ownerId());
        }
        if (projetoRepository.existsBySlug(req.slug())) {
            throw new ConflictException("slug já em uso: " + req.slug());
        }

        long projetoId = projetoRepository.insert(ProjetoMapper.toNewModel(req));

        // Seed the four default stages in the same transaction.
        for (EtapaPadrao p : ETAPAS_PADRAO) {
            etapaRepository.insert(new Etapa(
                    null, projetoId, p.nome(), p.cor(), p.ordem(), null,
                    p.inicial(), p.fim(), null, null));
        }

        return ProjetoMapper.toResponse(carregar(projetoId));
    }

    @Transactional
    public ProjetoResponse atualizar(long id, ProjetoRequest req) {
        Projeto atual = carregar(id);
        if (!req.slug().equals(atual.slug()) && projetoRepository.existsBySlug(req.slug())) {
            throw new ConflictException("slug já em uso: " + req.slug());
        }
        projetoRepository.update(ProjetoMapper.applyUpdate(atual, req));
        return ProjetoMapper.toResponse(carregar(id));
    }

    @Transactional
    public void excluir(long id) {
        carregar(id);
        projetoRepository.deleteById(id); // etapas/modulos/tarefas cascade via FK
    }

    /** Shared lookup; throws 404 when absent. */
    Projeto carregar(long id) {
        return projetoRepository.findById(id)
                .orElseThrow(() -> EntityNotFoundException.of("Projeto", id));
    }
}
