-- Task tables: tarefa, tarefa_historico.

-- ---------------------------------------------------------------------------
-- tarefa
-- ---------------------------------------------------------------------------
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

    -- planejado
    inicio_previsto  TIMESTAMPTZ,
    fim_previsto     TIMESTAMPTZ,
    estimativa_horas NUMERIC(6,2),

    -- realizado
    inicio_real      TIMESTAMPTZ,
    fim_real         TIMESTAMPTZ,
    horas_gastas     NUMERIC(6,2)      NOT NULL DEFAULT 0,

    -- bloqueio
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

-- ---------------------------------------------------------------------------
-- tarefa_historico  (stage movements -> lead time / cycle time)
-- ---------------------------------------------------------------------------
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
