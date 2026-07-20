package br.com.esteira.domain.repository;

import br.com.esteira.web.dto.response.MetricasResponse.AcuraciaEstimativa;
import br.com.esteira.web.dto.response.MetricasResponse.CycleTimeEtapa;
import br.com.esteira.web.dto.response.MetricasResponse.ThroughputSemana;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;

/** All metric aggregates derive from tarefa_historico + tarefa, scoped to one project. */
@Repository
public class MetricasQueryRepository {

    private final JdbcClient db;

    public MetricasQueryRepository(JdbcClient db) {
        this.db = db;
    }

    /**
     * Cycle time per stage: average hours a task sat in each stage, measured as the
     * gap between a move INTO the stage and the next move out (LEAD over history).
     */
    public List<CycleTimeEtapa> cycleTimePorEtapa(long projetoId) {
        return db.sql("""
                        WITH mov AS (
                            SELECT h.etapa_destino AS etapa_id,
                                   h.movido_em,
                                   LEAD(h.movido_em) OVER (PARTITION BY h.tarefa_id ORDER BY h.movido_em) AS proximo
                            FROM tarefa_historico h
                        )
                        SELECT e.id   AS etapa_id,
                               e.nome AS etapa_nome,
                               AVG(EXTRACT(EPOCH FROM (mov.proximo - mov.movido_em)) / 3600.0) AS horas_media
                        FROM mov
                        JOIN etapa e ON e.id = mov.etapa_id
                        WHERE e.projeto_id = :pid AND mov.proximo IS NOT NULL
                        GROUP BY e.id, e.nome, e.ordem
                        ORDER BY e.ordem
                        """)
                .param("pid", projetoId)
                .query(CycleTimeEtapa.class)
                .list();
    }

    /** Lead time: average hours from a task's first history row to its fim_real. */
    public Double leadTimeMedioHoras(long projetoId) {
        return db.sql("""
                        SELECT AVG(EXTRACT(EPOCH FROM (t.fim_real - fh.primeiro)) / 3600.0)
                        FROM tarefa t
                        JOIN modulo m ON m.id = t.modulo_id
                        JOIN (SELECT tarefa_id, MIN(movido_em) AS primeiro
                              FROM tarefa_historico GROUP BY tarefa_id) fh ON fh.tarefa_id = t.id
                        WHERE m.projeto_id = :pid AND t.fim_real IS NOT NULL
                        """)
                .param("pid", projetoId)
                .query(Double.class)
                .optional()
                .orElse(null);
    }

    /** Throughput: distinct tasks reaching an is_final stage per ISO week, last 8 weeks. */
    public List<ThroughputSemana> throughputSemanal(long projetoId) {
        return db.sql("""
                        SELECT date_trunc('week', h.movido_em)::date AS semana,
                               COUNT(DISTINCT h.tarefa_id)           AS concluidas
                        FROM tarefa_historico h
                        JOIN etapa e ON e.id = h.etapa_destino
                        WHERE e.projeto_id = :pid AND e.is_final
                          AND h.movido_em >= date_trunc('week', now()) - INTERVAL '7 weeks'
                        GROUP BY semana
                        ORDER BY semana
                        """)
                .param("pid", projetoId)
                .query(ThroughputSemana.class)
                .list();
    }

    public int tarefasBloqueadas(long projetoId) {
        return db.sql("""
                        SELECT COUNT(*)
                        FROM tarefa t
                        JOIN modulo m ON m.id = t.modulo_id
                        WHERE m.projeto_id = :pid AND t.bloqueada
                        """)
                .param("pid", projetoId)
                .query(Integer.class)
                .single();
    }

    /** Estimate accuracy over tasks that have both estimativa_horas (>0) and horas_gastas. */
    public AcuraciaEstimativa acuracia(long projetoId) {
        return db.sql("""
                        SELECT COUNT(*)                                              AS amostra,
                               COALESCE(SUM(t.estimativa_horas), 0)                  AS horas_estimadas_total,
                               COALESCE(SUM(t.horas_gastas), 0)                      AS horas_gastas_total,
                               AVG(t.horas_gastas / NULLIF(t.estimativa_horas, 0))   AS razao_media_gasto_estimado
                        FROM tarefa t
                        JOIN modulo m ON m.id = t.modulo_id
                        WHERE m.projeto_id = :pid
                          AND t.estimativa_horas IS NOT NULL
                          AND t.estimativa_horas > 0
                        """)
                .param("pid", projetoId)
                .query(AcuraciaEstimativa.class)
                .single();
    }
}
