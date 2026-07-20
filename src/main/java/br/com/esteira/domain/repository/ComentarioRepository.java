package br.com.esteira.domain.repository;

import br.com.esteira.domain.model.Comentario;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ComentarioRepository {

    private static final String COLS =
            "id, tarefa_id, autor_id, conteudo, created_at, updated_at";

    private final JdbcClient db;

    public ComentarioRepository(JdbcClient db) {
        this.db = db;
    }

    public List<Comentario> findByTarefaOrderByCreatedAt(long tarefaId) {
        return db.sql("SELECT " + COLS + " FROM comentario WHERE tarefa_id = :tid ORDER BY created_at, id")
                .param("tid", tarefaId).query(Comentario.class).list();
    }

    public Optional<Comentario> findById(long id) {
        return db.sql("SELECT " + COLS + " FROM comentario WHERE id = :id")
                .param("id", id).query(Comentario.class).optional();
    }

    public long insert(Comentario c) {
        return db.sql("""
                        INSERT INTO comentario (tarefa_id, autor_id, conteudo)
                        VALUES (:tarefaId, :autorId, :conteudo)
                        RETURNING id
                        """)
                .param("tarefaId", c.tarefaId())
                .param("autorId", c.autorId())
                .param("conteudo", c.conteudo())
                .query(Long.class).single();
    }

    public int deleteById(long id) {
        return db.sql("DELETE FROM comentario WHERE id = :id").param("id", id).update();
    }
}
