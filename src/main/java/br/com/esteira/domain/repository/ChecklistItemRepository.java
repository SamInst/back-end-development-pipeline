package br.com.esteira.domain.repository;

import br.com.esteira.domain.model.ChecklistItem;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ChecklistItemRepository {

    private static final String COLS =
            "id, tarefa_id, descricao, concluido, ordem, created_at";

    private final JdbcClient db;

    public ChecklistItemRepository(JdbcClient db) {
        this.db = db;
    }

    public List<ChecklistItem> findByTarefaOrderByOrdem(long tarefaId) {
        return db.sql("SELECT " + COLS + " FROM checklist_item WHERE tarefa_id = :tid ORDER BY ordem, id")
                .param("tid", tarefaId).query(ChecklistItem.class).list();
    }

    public Optional<ChecklistItem> findById(long id) {
        return db.sql("SELECT " + COLS + " FROM checklist_item WHERE id = :id")
                .param("id", id).query(ChecklistItem.class).optional();
    }

    public int nextOrdem(long tarefaId) {
        return db.sql("SELECT COALESCE(MAX(ordem), 0) + 1 FROM checklist_item WHERE tarefa_id = :tid")
                .param("tid", tarefaId).query(Integer.class).single();
    }

    public long insert(ChecklistItem c) {
        return db.sql("""
                        INSERT INTO checklist_item (tarefa_id, descricao, concluido, ordem)
                        VALUES (:tarefaId, :descricao, :concluido, :ordem)
                        RETURNING id
                        """)
                .param("tarefaId", c.tarefaId())
                .param("descricao", c.descricao())
                .param("concluido", c.concluido())
                .param("ordem", c.ordem())
                .query(Long.class).single();
    }

    public int updateConcluido(long id, boolean concluido) {
        return db.sql("UPDATE checklist_item SET concluido = :concluido WHERE id = :id")
                .param("id", id).param("concluido", concluido).update();
    }

    public int deleteById(long id) {
        return db.sql("DELETE FROM checklist_item WHERE id = :id").param("id", id).update();
    }
}
