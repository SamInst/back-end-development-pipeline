package br.com.esteira.domain.model;

import java.time.OffsetDateTime;

/**
 * Row model for {@code usuario}. {@code createdAt}/{@code updatedAt} are owned by the
 * DB (default + {@code set_updated_at} trigger) and are only populated on reads.
 */
public record Usuario(
        Long id,
        String nome,
        String email,
        String avatarUrl,
        boolean ativo,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
