package br.com.esteira.domain.repository;

import br.com.esteira.domain.model.TarefaHistorico;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class TarefaHistoricoRepository {

    private static final String COLS =
            "id, tarefa_id, etapa_origem, etapa_destino, usuario_id, movido_em";

    private final JdbcClient db;

    public TarefaHistoricoRepository(JdbcClient db) {
        this.db = db;
    }

    public List<TarefaHistorico> findByTarefaOrderByMovidoEm(long tarefaId) {
        return db.sql("SELECT " + COLS + " FROM tarefa_historico WHERE tarefa_id = :tid ORDER BY movido_em, id")
                .param("tid", tarefaId).query(TarefaHistorico.class).list();
    }

    /** movido_em falls back to the DB default now() when not supplied. */
    public long insert(TarefaHistorico h) {
        return db.sql("""
                        INSERT INTO tarefa_historico (tarefa_id, etapa_origem, etapa_destino, usuario_id, movido_em)
                        VALUES (:tarefaId, :etapaOrigem, :etapaDestino, :usuarioId, COALESCE(:movidoEm, now()))
                        RETURNING id
                        """)
                .param("tarefaId", h.tarefaId())
                .param("etapaOrigem", h.etapaOrigem())
                .param("etapaDestino", h.etapaDestino())
                .param("usuarioId", h.usuarioId())
                .param("movidoEm", h.movidoEm())
                .query(Long.class).single();
    }
}
