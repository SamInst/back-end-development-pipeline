package br.com.esteira.web.dto.response;

public record LoginResponse(
        String token,
        Long usuarioId,
        String nome,
        String email
) {}
