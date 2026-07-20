package br.com.esteira.service;

import br.com.esteira.domain.model.Modulo;
import br.com.esteira.domain.repository.ModuloRepository;
import br.com.esteira.domain.repository.ProjetoRepository;
import br.com.esteira.exception.EntityNotFoundException;
import br.com.esteira.web.dto.request.ModuloRequest;
import br.com.esteira.web.dto.response.ModuloResponse;
import br.com.esteira.web.mapper.ModuloMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ModuloService {

    private static final String COR_PADRAO = "#64748B";

    private final ModuloRepository moduloRepository;
    private final ProjetoRepository projetoRepository;

    public ModuloService(ModuloRepository moduloRepository, ProjetoRepository projetoRepository) {
        this.moduloRepository = moduloRepository;
        this.projetoRepository = projetoRepository;
    }

    @Transactional(readOnly = true)
    public List<ModuloResponse> listar(long projetoId) {
        exigirProjeto(projetoId);
        return moduloRepository.findByProjetoOrderByOrdem(projetoId).stream()
                .map(ModuloMapper::toResponse).toList();
    }

    @Transactional
    public ModuloResponse criar(long projetoId, ModuloRequest req) {
        exigirProjeto(projetoId);
        int ordem = moduloRepository.nextOrdem(projetoId);
        Modulo novo = new Modulo(
                null, projetoId, req.nome(), req.descricao(),
                req.cor() != null ? req.cor() : COR_PADRAO, ordem, false, null, null);
        long id = moduloRepository.insert(novo);
        return ModuloMapper.toResponse(carregar(id));
    }

    @Transactional
    public ModuloResponse atualizar(long id, ModuloRequest req) {
        Modulo atual = carregar(id);
        Modulo atualizado = new Modulo(
                atual.id(), atual.projetoId(), req.nome(), req.descricao(),
                req.cor() != null ? req.cor() : atual.cor(), atual.ordem(), atual.arquivado(),
                atual.createdAt(), atual.updatedAt());
        moduloRepository.update(atualizado);
        return ModuloMapper.toResponse(carregar(id));
    }

    @Transactional
    public void excluir(long id) {
        carregar(id);
        moduloRepository.deleteById(id); // tasks cascade via FK
    }

    private Modulo carregar(long id) {
        return moduloRepository.findById(id)
                .orElseThrow(() -> EntityNotFoundException.of("Módulo", id));
    }

    private void exigirProjeto(long projetoId) {
        if (!projetoRepository.findById(projetoId).isPresent()) {
            throw EntityNotFoundException.of("Projeto", projetoId);
        }
    }
}
