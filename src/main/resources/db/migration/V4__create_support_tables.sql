-- Support tables: etiqueta, tarefa_etiqueta, checklist_item, comentario.

-- ---------------------------------------------------------------------------
-- etiqueta / tarefa_etiqueta
-- ---------------------------------------------------------------------------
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

-- ---------------------------------------------------------------------------
-- checklist_item
-- ---------------------------------------------------------------------------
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

-- ---------------------------------------------------------------------------
-- comentario
-- ---------------------------------------------------------------------------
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
