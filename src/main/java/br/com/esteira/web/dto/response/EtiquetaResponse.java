package br.com.esteira.web.dto.response;

public record EtiquetaResponse(
        Long id,
        Long projetoId,
        String nome,
        String cor
) {}
