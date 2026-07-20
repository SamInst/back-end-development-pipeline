package br.com.esteira.domain.repository;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class TarefaEtiquetaRepository {

    private final JdbcClient db;

    public TarefaEtiquetaRepository(JdbcClient db) {
        this.db = db;
    }

    public List<Long> findEtiquetaIdsByTarefa(long tarefaId) {
        return db.sql("SELECT etiqueta_id FROM tarefa_etiqueta WHERE tarefa_id = :tid ORDER BY etiqueta_id")
                .param("tid", tarefaId).query(Long.class).list();
    }

    public int add(long tarefaId, long etiquetaId) {
        return db.sql("""
                        INSERT INTO tarefa_etiqueta (tarefa_id, etiqueta_id)
                        VALUES (:tid, :eid)
                        ON CONFLICT DO NOTHING
                        """)
                .param("tid", tarefaId).param("eid", etiquetaId).update();
    }

    public int remove(long tarefaId, long etiquetaId) {
        return db.sql("DELETE FROM tarefa_etiqueta WHERE tarefa_id = :tid AND etiqueta_id = :eid")
                .param("tid", tarefaId).param("eid", etiquetaId).update();
    }
}
