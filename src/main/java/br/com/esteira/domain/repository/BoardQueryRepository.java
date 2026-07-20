package br.com.esteira.domain.repository;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Read side of the board. The whole card set is fetched with a SINGLE flat query
 * (plus one for tags) and grouped in memory by the service. Do NOT reintroduce a
 * query-per-stage here - that N+1 is exactly what this design avoids.
 */
@Repository
public class BoardQueryRepository {

    private final JdbcClient db;

    public BoardQueryRepository(JdbcClient db) {
        this.db = db;
    }

    /** One query: every task of the project joined to its stage, module and assignee. */
    public List<CardRow> fetchCards(long projetoId) {
        return db.sql("""
                        SELECT
                            e.id          AS etapa_id,
                            e.nome        AS etapa_nome,
                            e.ordem       AS etapa_ordem,
                            e.cor         AS etapa_cor,
                            e.wip_limite  AS etapa_wip_limite,
                            m.id          AS modulo_id,
                            m.nome        AS modulo_nome,
                            m.cor         AS modulo_cor,
                            m.ordem       AS modulo_ordem,
                            t.id          AS tarefa_id,
                            t.codigo      AS codigo,
                            t.titulo      AS titulo,
                            t.prioridade::text AS prioridade,
                            t.fim_previsto AS fim_previsto,
                            t.bloqueada   AS bloqueada,
                            t.ordem       AS tarefa_ordem,
                            d.id          AS designado_id,
                            d.nome        AS designado_nome,
                            d.avatar_url  AS designado_avatar_url,
                            (SELECT COUNT(*) FROM checklist_item ci WHERE ci.tarefa_id = t.id)                  AS checklist_total,
                            (SELECT COUNT(*) FROM checklist_item ci WHERE ci.tarefa_id = t.id AND ci.concluido) AS checklist_concluidos
                        FROM tarefa t
                        JOIN etapa  e ON e.id = t.etapa_id
                        JOIN modulo m ON m.id = t.modulo_id
                        LEFT JOIN usuario d ON d.id = t.designado_id
                        WHERE m.projeto_id = :pid
                        ORDER BY e.ordem, m.ordem, t.ordem, t.id
                        """)
                .param("pid", projetoId)
                .query(CardRow.class)
                .list();
    }

    /** One query: all tag links for the project's tasks, grouped in memory by task. */
    public List<EtiquetaRow> fetchEtiquetas(long projetoId) {
        return db.sql("""
                        SELECT te.tarefa_id AS tarefa_id,
                               et.id         AS id,
                               et.projeto_id AS projeto_id,
                               et.nome       AS nome,
                               et.cor        AS cor
                        FROM tarefa_etiqueta te
                        JOIN etiqueta et ON et.id = te.etiqueta_id
                        JOIN tarefa   t  ON t.id  = te.tarefa_id
                        JOIN modulo   m  ON m.id  = t.modulo_id
                        WHERE m.projeto_id = :pid
                        ORDER BY te.tarefa_id, et.nome
                        """)
                .param("pid", projetoId)
                .query(EtiquetaRow.class)
                .list();
    }

    public record CardRow(
            Long etapaId, String etapaNome, Integer etapaOrdem, String etapaCor, Integer etapaWipLimite,
            Long moduloId, String moduloNome, String moduloCor, Integer moduloOrdem,
            Long tarefaId, String codigo, String titulo, String prioridade, OffsetDateTime fimPrevisto,
            boolean bloqueada, Integer tarefaOrdem,
            Long designadoId, String designadoNome, String designadoAvatarUrl,
            int checklistTotal, int checklistConcluidos
    ) {}

    public record EtiquetaRow(Long tarefaId, Long id, Long projetoId, String nome, String cor) {}
}
