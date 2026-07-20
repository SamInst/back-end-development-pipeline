package br.com.esteira.web.mapper;

import br.com.esteira.domain.enums.StatusProjeto;
import br.com.esteira.domain.model.Projeto;
import br.com.esteira.web.dto.request.ProjetoRequest;
import br.com.esteira.web.dto.response.ProjetoResponse;
import br.com.esteira.web.dto.response.ProjetoResumo;

public final class ProjetoMapper {

    private static final String COR_PADRAO = "#6366F1";

    private ProjetoMapper() {
    }

    public static ProjetoResponse toResponse(Projeto p) {
        return new ProjetoResponse(
                p.id(), p.nome(), p.slug(), p.descricao(), p.cor(), p.status(),
                p.dataInicio(), p.dataFim(), p.ownerId(), p.createdAt(), p.updatedAt());
    }

    public static ProjetoResumo toResumo(Projeto p) {
        return new ProjetoResumo(p.id(), p.nome(), p.slug());
    }

    /** Insert model. cor/status fall back to defaults when omitted. */
    public static Projeto toNewModel(ProjetoRequest r) {
        return new Projeto(
                null,
                r.nome(),
                r.slug(),
                r.descricao(),
                r.cor() != null ? r.cor() : COR_PADRAO,
                r.status() != null ? r.status() : StatusProjeto.ATIVO,
                r.dataInicio(),
                r.dataFim(),
                r.ownerId(),
                null, null);
    }

    /** Merges an update onto the existing row, preserving id/owner/timestamps. */
    public static Projeto applyUpdate(Projeto existing, ProjetoRequest r) {
        return new Projeto(
                existing.id(),
                r.nome(),
                r.slug(),
                r.descricao(),
                r.cor() != null ? r.cor() : existing.cor(),
                r.status() != null ? r.status() : existing.status(),
                r.dataInicio(),
                r.dataFim(),
                existing.ownerId(),
                existing.createdAt(),
                existing.updatedAt());
    }
}
