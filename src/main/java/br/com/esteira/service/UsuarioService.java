package br.com.esteira.service;

import br.com.esteira.domain.model.Usuario;
import br.com.esteira.domain.repository.UsuarioRepository;
import br.com.esteira.exception.ConflictException;
import br.com.esteira.exception.EntityNotFoundException;
import br.com.esteira.web.dto.request.UsuarioRequest;
import br.com.esteira.web.dto.response.UsuarioResponse;
import br.com.esteira.web.mapper.UsuarioMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream().map(UsuarioMapper::toResponse).toList();
    }

    @Transactional
    public UsuarioResponse criar(UsuarioRequest req) {
        if (usuarioRepository.existsByEmail(req.email())) {
            throw new ConflictException("email já cadastrado: " + req.email());
        }
        long id = usuarioRepository.insert(UsuarioMapper.toNewModel(req));
        return UsuarioMapper.toResponse(carregar(id));
    }

    /** Shared lookup used by other services; throws 404 when absent. */
    Usuario carregar(long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> EntityNotFoundException.of("Usuário", id));
    }
}
