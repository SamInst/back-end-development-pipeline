package br.com.esteira.service;

import br.com.esteira.domain.model.Comentario;
import br.com.esteira.domain.repository.ComentarioRepository;
import br.com.esteira.domain.repository.TarefaRepository;
import br.com.esteira.domain.repository.UsuarioRepository;
import br.com.esteira.exception.BusinessException;
import br.com.esteira.exception.EntityNotFoundException;
import br.com.esteira.web.dto.request.ComentarioRequest;
import br.com.esteira.web.dto.response.ComentarioResponse;
import br.com.esteira.web.mapper.ComentarioMapper;
import br.com.esteira.web.mapper.UsuarioMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ComentarioService {

    private final ComentarioRepository comentarioRepository;
    private final TarefaRepository tarefaRepository;
    private final UsuarioRepository usuarioRepository;

    public ComentarioService(ComentarioRepository comentarioRepository,
                             TarefaRepository tarefaRepository,
                             UsuarioRepository usuarioRepository) {
        this.comentarioRepository = comentarioRepository;
        this.tarefaRepository = tarefaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public ComentarioResponse adicionar(long tarefaId, ComentarioRequest req) {
        if (tarefaRepository.findById(tarefaId).isEmpty()) {
            throw EntityNotFoundException.of("Tarefa", tarefaId);
        }
        var autor = usuarioRepository.findById(req.autorId())
                .orElseThrow(() -> new BusinessException("autor não encontrado: " + req.autorId()));

        long id = comentarioRepository.insert(new Comentario(
                null, tarefaId, req.autorId(), req.conteudo(), null, null));
        Comentario salvo = comentarioRepository.findById(id)
                .orElseThrow(() -> EntityNotFoundException.of("Comentário", id));
        return ComentarioMapper.toResponse(salvo, UsuarioMapper.toResumo(autor));
    }

    @Transactional
    public void excluir(long id) {
        if (comentarioRepository.findById(id).isEmpty()) {
            throw EntityNotFoundException.of("Comentário", id);
        }
        comentarioRepository.deleteById(id);
    }
}
