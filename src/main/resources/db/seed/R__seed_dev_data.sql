-- Repeatable seed for local development ONLY.
-- This file lives under db/seed (not db/migration) so it is picked up solely by
-- the dev profile, where application.yml adds classpath:db/seed to flyway.locations.
-- Written to be idempotent: re-runs on every checksum change and must not duplicate.

-- usuario -------------------------------------------------------------------
INSERT INTO usuario (nome, email)
VALUES ('Sam Diniz', 'sam@devtrack.local')
ON CONFLICT (email) DO NOTHING;

-- projeto -------------------------------------------------------------------
INSERT INTO projeto (nome, slug, descricao, owner_id)
SELECT 'Isto É Pousada', 'ISTOEP', 'SaaS de gestão hoteleira', u.id
FROM usuario u
WHERE u.email = 'sam@devtrack.local'
ON CONFLICT (slug) DO NOTHING;

-- etapas (default board) ----------------------------------------------------
INSERT INTO etapa (projeto_id, nome, ordem, cor, is_inicial, is_final)
SELECT p.id, v.nome, v.ordem, v.cor, v.is_inicial, v.is_final
FROM projeto p
CROSS JOIN (VALUES
    ('A FAZER',            1, '#94A3B8', TRUE,  FALSE),
    ('EM DESENVOLVIMENTO', 2, '#3B82F6', FALSE, FALSE),
    ('HOMOLOGAÇÃO',        3, '#F59E0B', FALSE, FALSE),
    ('PRODUÇÃO',           4, '#22C55E', FALSE, TRUE )
) AS v(nome, ordem, cor, is_inicial, is_final)
WHERE p.slug = 'ISTOEP'
ON CONFLICT (projeto_id, nome) DO NOTHING;

-- modulos -------------------------------------------------------------------
INSERT INTO modulo (projeto_id, nome, ordem)
SELECT p.id, v.nome, v.ordem
FROM projeto p
CROSS JOIN (VALUES
    ('Cadastro de Clientes', 1),
    ('Financeiro',           2),
    ('Reservas',             3)
) AS v(nome, ordem)
WHERE p.slug = 'ISTOEP'
ON CONFLICT (projeto_id, nome) DO NOTHING;
