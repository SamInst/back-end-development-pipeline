package br.com.esteira.domain.model;

/** Row model for the {@code tarefa_etiqueta} join table (composite key). */
public record TarefaEtiqueta(
        Long tarefaId,
        Long etiquetaId
) {}
