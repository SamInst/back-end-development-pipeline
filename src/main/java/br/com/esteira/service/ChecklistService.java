package br.com.esteira.service;

import br.com.esteira.domain.model.ChecklistItem;
import br.com.esteira.domain.repository.ChecklistItemRepository;
import br.com.esteira.domain.repository.TarefaRepository;
import br.com.esteira.exception.EntityNotFoundException;
import br.com.esteira.web.dto.request.ChecklistItemRequest;
import br.com.esteira.web.dto.request.ChecklistToggleRequest;
import br.com.esteira.web.dto.response.ChecklistItemResponse;
import br.com.esteira.web.mapper.ChecklistItemMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChecklistService {

    private final ChecklistItemRepository checklistRepository;
    private final TarefaRepository tarefaRepository;

    public ChecklistService(ChecklistItemRepository checklistRepository,
                            TarefaRepository tarefaRepository) {
        this.checklistRepository = checklistRepository;
        this.tarefaRepository = tarefaRepository;
    }

    @Transactional
    public ChecklistItemResponse adicionar(long tarefaId, ChecklistItemRequest req) {
        if (tarefaRepository.findById(tarefaId).isEmpty()) {
            throw EntityNotFoundException.of("Tarefa", tarefaId);
        }
        int ordem = checklistRepository.nextOrdem(tarefaId);
        long id = checklistRepository.insert(new ChecklistItem(
                null, tarefaId, req.descricao(), false, ordem, null));
        return ChecklistItemMapper.toResponse(carregar(id));
    }

    @Transactional
    public ChecklistItemResponse alternar(long id, ChecklistToggleRequest req) {
        carregar(id);
        checklistRepository.updateConcluido(id, Boolean.TRUE.equals(req.concluido()));
        return ChecklistItemMapper.toResponse(carregar(id));
    }

    @Transactional
    public void excluir(long id) {
        carregar(id);
        checklistRepository.deleteById(id);
    }

    private ChecklistItem carregar(long id) {
        return checklistRepository.findById(id)
                .orElseThrow(() -> EntityNotFoundException.of("Item de checklist", id));
    }
}
