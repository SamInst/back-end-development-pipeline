-- Enum types + shared updated_at trigger function.

CREATE TYPE status_projeto    AS ENUM ('ATIVO', 'PAUSADO', 'CONCLUIDO', 'ARQUIVADO');
CREATE TYPE prioridade_tarefa AS ENUM ('BAIXA', 'MEDIA', 'ALTA', 'CRITICA');

CREATE OR REPLACE FUNCTION set_updated_at()
    RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = now();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;
