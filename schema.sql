-- =============================================================================
-- DevTrack / Esteira - Schema PostgreSQL (authoritative)
-- Ferramenta de acompanhamento de processos de desenvolvimento
-- =============================================================================

-- -----------------------------------------------------------------------------
-- Tipos
-- -----------------------------------------------------------------------------
CREATE TYPE status_projeto     AS ENUM ('ATIVO', 'PAUSADO', 'CONCLUIDO', 'ARQUIVADO');
CREATE TYPE prioridade_tarefa  AS ENUM ('BAIXA', 'MEDIA', 'ALTA', 'CRITICA');

-- -----------------------------------------------------------------------------
-- Função de auditoria (updated_at automático)
-- -----------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION set_updated_at()
    RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = now();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- -----------------------------------------------------------------------------
-- usuario
-- -----------------------------------------------------------------------------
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

-- -----------------------------------------------------------------------------
-- projeto
-- -----------------------------------------------------------------------------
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

-- -----------------------------------------------------------------------------
-- etapa  (colunas do board — configuráveis por projeto)
-- -----------------------------------------------------------------------------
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

CREATE UNIQUE INDEX uk_etapa_inicial
    ON etapa (projeto_id) WHERE is_inicial;

CREATE TRIGGER trg_etapa_updated_at
    BEFORE UPDATE ON etapa
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- -----------------------------------------------------------------------------
-- modulo  (pertence ao PROJETO, não à etapa)
-- -----------------------------------------------------------------------------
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

-- -----------------------------------------------------------------------------
-- tarefa
-- -----------------------------------------------------------------------------
CREATE TABLE tarefa (
                        id               BIGINT            GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                        modulo_id        BIGINT            NOT NULL,
                        etapa_id         BIGINT            NOT NULL,
                        codigo           VARCHAR(20)       NOT NULL,
                        titulo           VARCHAR(200)      NOT NULL,
                        descricao        TEXT,
                        prioridade       prioridade_tarefa NOT NULL DEFAULT 'MEDIA',
                        ordem            INTEGER           NOT NULL DEFAULT 0,

                        autor_id         BIGINT            NOT NULL,
                        designado_id     BIGINT,

                        inicio_previsto  TIMESTAMPTZ,
                        fim_previsto     TIMESTAMPTZ,
                        estimativa_horas NUMERIC(6,2),

                        inicio_real      TIMESTAMPTZ,
                        fim_real         TIMESTAMPTZ,
                        horas_gastas     NUMERIC(6,2)      NOT NULL DEFAULT 0,

                        bloqueada        BOOLEAN           NOT NULL DEFAULT FALSE,
                        motivo_bloqueio  TEXT,

                        created_at       TIMESTAMPTZ       NOT NULL DEFAULT now(),
                        updated_at       TIMESTAMPTZ       NOT NULL DEFAULT now(),

                        CONSTRAINT uk_tarefa_codigo     UNIQUE (codigo),
                        CONSTRAINT fk_tarefa_modulo     FOREIGN KEY (modulo_id)    REFERENCES modulo (id)  ON DELETE CASCADE,
                        CONSTRAINT fk_tarefa_etapa      FOREIGN KEY (etapa_id)     REFERENCES etapa (id),
                        CONSTRAINT fk_tarefa_autor      FOREIGN KEY (autor_id)     REFERENCES usuario (id),
                        CONSTRAINT fk_tarefa_designado  FOREIGN KEY (designado_id) REFERENCES usuario (id),
                        CONSTRAINT ck_tarefa_previsto   CHECK (fim_previsto IS NULL OR inicio_previsto IS NULL OR fim_previsto >= inicio_previsto),
                        CONSTRAINT ck_tarefa_real       CHECK (fim_real     IS NULL OR inicio_real     IS NULL OR fim_real     >= inicio_real),
                        CONSTRAINT ck_tarefa_bloqueio   CHECK (NOT bloqueada OR motivo_bloqueio IS NOT NULL),
                        CONSTRAINT ck_tarefa_estimativa CHECK (estimativa_horas IS NULL OR estimativa_horas >= 0)
);

CREATE INDEX idx_tarefa_etapa      ON tarefa (etapa_id, ordem);
CREATE INDEX idx_tarefa_modulo     ON tarefa (modulo_id);
CREATE INDEX idx_tarefa_designado  ON tarefa (designado_id) WHERE fim_real IS NULL;
CREATE INDEX idx_tarefa_abertas    ON tarefa (etapa_id) WHERE fim_real IS NULL;

CREATE TRIGGER trg_tarefa_updated_at
    BEFORE UPDATE ON tarefa
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- -----------------------------------------------------------------------------
-- tarefa_historico
-- -----------------------------------------------------------------------------
CREATE TABLE tarefa_historico (
                                  id             BIGINT      GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                  tarefa_id      BIGINT      NOT NULL,
                                  etapa_origem   BIGINT,
                                  etapa_destino  BIGINT      NOT NULL,
                                  usuario_id     BIGINT      NOT NULL,
                                  movido_em      TIMESTAMPTZ NOT NULL DEFAULT now(),
                                  CONSTRAINT fk_hist_tarefa   FOREIGN KEY (tarefa_id)     REFERENCES tarefa (id) ON DELETE CASCADE,
                                  CONSTRAINT fk_hist_origem   FOREIGN KEY (etapa_origem)  REFERENCES etapa (id),
                                  CONSTRAINT fk_hist_destino  FOREIGN KEY (etapa_destino) REFERENCES etapa (id),
                                  CONSTRAINT fk_hist_usuario  FOREIGN KEY (usuario_id)    REFERENCES usuario (id)
);

CREATE INDEX idx_hist_tarefa ON tarefa_historico (tarefa_id, movido_em);

-- -----------------------------------------------------------------------------
-- etiqueta / tarefa_etiqueta
-- -----------------------------------------------------------------------------
CREATE TABLE etiqueta (
                          id          BIGINT      GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                          projeto_id  BIGINT      NOT NULL,
                          nome        VARCHAR(50) NOT NULL,
                          cor         CHAR(7)     NOT NULL DEFAULT '#0EA5E9',
                          CONSTRAINT fk_etiqueta_projeto FOREIGN KEY (projeto_id) REFERENCES projeto (id) ON DELETE CASCADE,
                          CONSTRAINT uk_etiqueta_nome    UNIQUE (projeto_id, nome)
);

CREATE TABLE tarefa_etiqueta (
                                 tarefa_id    BIGINT NOT NULL,
                                 etiqueta_id  BIGINT NOT NULL,
                                 PRIMARY KEY (tarefa_id, etiqueta_id),
                                 CONSTRAINT fk_te_tarefa   FOREIGN KEY (tarefa_id)   REFERENCES tarefa (id)   ON DELETE CASCADE,
                                 CONSTRAINT fk_te_etiqueta FOREIGN KEY (etiqueta_id) REFERENCES etiqueta (id) ON DELETE CASCADE
);

-- -----------------------------------------------------------------------------
-- checklist_item
-- -----------------------------------------------------------------------------
CREATE TABLE checklist_item (
                                id          BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                tarefa_id   BIGINT       NOT NULL,
                                descricao   VARCHAR(300) NOT NULL,
                                concluido   BOOLEAN      NOT NULL DEFAULT FALSE,
                                ordem       INTEGER      NOT NULL DEFAULT 0,
                                created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
                                CONSTRAINT fk_checklist_tarefa FOREIGN KEY (tarefa_id) REFERENCES tarefa (id) ON DELETE CASCADE
);

CREATE INDEX idx_checklist_tarefa ON checklist_item (tarefa_id, ordem);

-- -----------------------------------------------------------------------------
-- comentario
-- -----------------------------------------------------------------------------
CREATE TABLE comentario (
                            id          BIGINT      GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                            tarefa_id   BIGINT      NOT NULL,
                            autor_id    BIGINT      NOT NULL,
                            conteudo    TEXT        NOT NULL,
                            created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
                            updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
                            CONSTRAINT fk_comentario_tarefa FOREIGN KEY (tarefa_id) REFERENCES tarefa (id) ON DELETE CASCADE,
                            CONSTRAINT fk_comentario_autor  FOREIGN KEY (autor_id)  REFERENCES usuario (id)
);

CREATE INDEX idx_comentario_tarefa ON comentario (tarefa_id, created_at);

CREATE TRIGGER trg_comentario_updated_at
    BEFORE UPDATE ON comentario
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
