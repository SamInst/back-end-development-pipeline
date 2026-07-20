package br.com.esteira.web.dto.response;

import java.util.List;

/**
 * The whole board in one payload. Grouped stage -> module, ordered by
 * etapa.ordem -> modulo.ordem -> tarefa.ordem. Only modules with tasks in a
 * given stage are included.
 */
public record BoardResponse(
        ProjetoResumo projeto,
        List<BoardEtapa> etapas
) {

    public record BoardEtapa(
            Long id,
            String nome,
            Integer ordem,
            String cor,
            Integer wipLimite,
            boolean isFinal,
            int totalTarefas,
            List<BoardModulo> modulos
    ) {}

    public record BoardModulo(
            Long id,
            String nome,
            String cor,
            List<TarefaCardResponse> tarefas
    ) {}
}
