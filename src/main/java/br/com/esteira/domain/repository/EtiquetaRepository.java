package br.com.esteira.domain.repository;

import br.com.esteira.domain.model.Etiqueta;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class EtiquetaRepository {

    private static final String COLS = "id, projeto_id, nome, cor";

    private final JdbcClient db;

    public EtiquetaRepository(JdbcClient db) {
        this.db = db;
    }

    public List<Etiqueta> findByProjeto(long projetoId) {
        return db.sql("SELECT " + COLS + " FROM etiqueta WHERE projeto_id = :pid ORDER BY nome")
                .param("pid", projetoId).query(Etiqueta.class).list();
    }

    public List<Etiqueta> findByTarefa(long tarefaId) {
        return db.sql("""
                        SELECT e.id, e.projeto_id, e.nome, e.cor
                        FROM etiqueta e
                        JOIN tarefa_etiqueta te ON te.etiqueta_id = e.id
                        WHERE te.tarefa_id = :tid
                        ORDER BY e.nome
                        """)
                .param("tid", tarefaId).query(Etiqueta.class).list();
    }

    public Optional<Etiqueta> findById(long id) {
        return db.sql("SELECT " + COLS + " FROM etiqueta WHERE id = :id")
                .param("id", id).query(Etiqueta.class).optional();
    }

    public long insert(Etiqueta e) {
        return db.sql("""
                        INSERT INTO etiqueta (projeto_id, nome, cor)
                        VALUES (:projetoId, :nome, :cor)
                        RETURNING id
                        """)
                .param("projetoId", e.projetoId())
                .param("nome", e.nome())
                .param("cor", e.cor())
                .query(Long.class).single();
    }

    public int deleteById(long id) {
        return db.sql("DELETE FROM etiqueta WHERE id = :id").param("id", id).update();
    }
}
