package br.com.esteira.service;

import br.com.esteira.domain.model.UsuarioAuth;
import br.com.esteira.domain.repository.UsuarioRepository;
import br.com.esteira.exception.UnauthorizedException;
import br.com.esteira.security.JwtService;
import br.com.esteira.web.dto.request.LoginRequest;
import br.com.esteira.web.dto.response.LoginResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest req) {
        // Same generic message whether the user is missing, inactive, has no
        // password set, or the password is wrong — never reveal which.
        UsuarioAuth usuario = usuarioRepository.findAuthByLogin(req.login())
                .orElseThrow(() -> new UnauthorizedException("Usuário ou senha inválidos"));

        boolean ok = usuario.ativo()
                && usuario.senhaHash() != null
                && passwordEncoder.matches(req.senha(), usuario.senhaHash());
        if (!ok) {
            throw new UnauthorizedException("Usuário ou senha inválidos");
        }

        String token = jwtService.generate(usuario.id(), usuario.email());
        return new LoginResponse(token, usuario.id(), usuario.nome(), usuario.email());
    }
}
