package br.com.esteira.domain.enums;

/**
 * Mirrors the Postgres enum {@code status_projeto}.
 * Bound natively via {@code @JdbcTypeCode(SqlTypes.NAMED_ENUM)} on the entity field.
 */
public enum StatusProjeto {
    ATIVO,
    PAUSADO,
    CONCLUIDO,
    ARQUIVADO
}
