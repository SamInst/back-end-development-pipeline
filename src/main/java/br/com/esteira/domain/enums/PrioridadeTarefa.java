package br.com.esteira.domain.enums;

/**
 * Mirrors the Postgres enum {@code prioridade_tarefa}.
 * Bound natively via {@code @JdbcTypeCode(SqlTypes.NAMED_ENUM)} on the entity field.
 */
public enum PrioridadeTarefa {
    BAIXA,
    MEDIA,
    ALTA,
    CRITICA
}
