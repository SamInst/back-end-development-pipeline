-- Core tables: usuario, projeto, etapa, modulo.

-- ---------------------------------------------------------------------------
-- usuario
-- ---------------------------------------------------------------------------
CREATE TABLE usuario (
    id          BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome        VARCHAR(120) NOT NULL,
    email       VARCHAR(180) NOT NULL,
    avatar_url  VARCHAR(500),
    ativo       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_usuario_email UNIQUE (email)
);

CREATE TRIGGER trg_usuario_updated_at
    BEFORE UPDATE ON usuario
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ---------------------------------------------------------------------------
-- projeto
-- ---------------------------------------------------------------------------
CREATE TABLE projeto (
    id           BIGINT         GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome         VARCHAR(150)   NOT NULL,
    slug         VARCHAR(60)    NOT NULL,
    descricao    TEXT,
    cor          CHAR(7)        NOT NULL DEFAULT '#6366F1',
    status       status_projeto NOT NULL DEFAULT 'ATIVO',
    data_inicio  DATE,
    data_fim     DATE,
    owner_id     BIGINT         NOT NULL,
    created_at   TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ    NOT NULL DEFAULT now(),
    CONSTRAINT uk_projeto_slug   UNIQUE (slug),
    CONSTRAINT fk_projeto_owner  FOREIGN KEY (owner_id) REFERENCES usuario (id),
    CONSTRAINT ck_projeto_datas  CHECK (data_fim IS NULL OR data_inicio IS NULL OR data_fim >= data_inicio)
);

CREATE INDEX idx_projeto_status ON projeto (status);

CREATE TRIGGER trg_projeto_updated_at
    BEFORE UPDATE ON projeto
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ---------------------------------------------------------------------------
-- etapa  (board columns, configurable per project)
-- ---------------------------------------------------------------------------
CREATE TABLE etapa (
    id          BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    projeto_id  BIGINT       NOT NULL,
    nome        VARCHAR(80)  NOT NULL,
    cor         CHAR(7)      NOT NULL DEFAULT '#94A3B8',
    ordem       INTEGER      NOT NULL,
    wip_limite  INTEGER,
    is_inicial  BOOLEAN      NOT NULL DEFAULT FALSE,
    is_final    BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT fk_etapa_projeto FOREIGN KEY (projeto_id) REFERENCES projeto (id) ON DELETE CASCADE,
    CONSTRAINT uk_etapa_nome    UNIQUE (projeto_id, nome),
    CONSTRAINT uk_etapa_ordem   UNIQUE (projeto_id, ordem) DEFERRABLE INITIALLY DEFERRED,
    CONSTRAINT ck_etapa_wip     CHECK (wip_limite IS NULL OR wip_limite > 0)
);

-- At most one initial stage per project.
CREATE UNIQUE INDEX uk_etapa_inicial
    ON etapa (projeto_id) WHERE is_inicial;

CREATE TRIGGER trg_etapa_updated_at
    BEFORE UPDATE ON etapa
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- ---------------------------------------------------------------------------
-- modulo  (belongs to the PROJECT, not the stage)
-- ---------------------------------------------------------------------------
CREATE TABLE modulo (
    id          BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    projeto_id  BIGINT       NOT NULL,
    nome        VARCHAR(120) NOT NULL,
    descricao   TEXT,
    cor         CHAR(7)      NOT NULL DEFAULT '#64748B',
    ordem       INTEGER      NOT NULL,
    arquivado   BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT fk_modulo_projeto FOREIGN KEY (projeto_id) REFERENCES projeto (id) ON DELETE CASCADE,
    CONSTRAINT uk_modulo_nome    UNIQUE (projeto_id, nome)
);

CREATE INDEX idx_modulo_projeto ON modulo (projeto_id) WHERE NOT arquivado;

CREATE TRIGGER trg_modulo_updated_at
    BEFORE UPDATE ON modulo
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
