package br.com.esteira.domain.repository;

import br.com.esteira.domain.enums.StatusProjeto;
import br.com.esteira.domain.model.Projeto;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ProjetoRepository {

    // status cast to text so DataClassRowMapper can convert it to the Java enum.
    private static final String COLS = """
            id, nome, slug, descricao, cor, status::text AS status,
            data_inicio, data_fim, owner_id, created_at, updated_at
            """;

    private final JdbcClient db;

    public ProjetoRepository(JdbcClient db) {
        this.db = db;
    }

    public List<Projeto> findAll() {
        return db.sql("SELECT " + COLS + " FROM projeto ORDER BY nome")
                .query(Projeto.class).list();
    }

    public List<Projeto> findByStatus(StatusProjeto status) {
        return db.sql("SELECT " + COLS + " FROM projeto WHERE status = CAST(:status AS status_projeto) ORDER BY nome")
                .param("status", status.name())
                .query(Projeto.class).list();
    }

    public Optional<Projeto> findById(long id) {
        return db.sql("SELECT " + COLS + " FROM projeto WHERE id = :id")
                .param("id", id).query(Projeto.class).optional();
    }

    /** Locks the project row to serialize concurrent task-code generation. */
    public Optional<Projeto> lockById(long id) {
        return db.sql("SELECT " + COLS + " FROM projeto WHERE id = :id FOR UPDATE")
                .param("id", id).query(Projeto.class).optional();
    }

    public boolean existsBySlug(String slug) {
        return Boolean.TRUE.equals(db.sql("SELECT EXISTS(SELECT 1 FROM projeto WHERE slug = :slug)")
                .param("slug", slug).query(Boolean.class).single());
    }

    public long insert(Projeto p) {
        return db.sql("""
                        INSERT INTO projeto (nome, slug, descricao, cor, status, data_inicio, data_fim, owner_id)
                        VALUES (:nome, :slug, :descricao, :cor, CAST(:status AS status_projeto),
                                :dataInicio, :dataFim, :ownerId)
                        RETURNING id
                        """)
                .param("nome", p.nome())
                .param("slug", p.slug())
                .param("descricao", p.descricao())
                .param("cor", p.cor())
                .param("status", p.status().name())
                .param("dataInicio", p.dataInicio())
                .param("dataFim", p.dataFim())
                .param("ownerId", p.ownerId())
                .query(Long.class).single();
    }

    public int update(Projeto p) {
        return db.sql("""
                        UPDATE projeto SET
                            nome = :nome,
                            slug = :slug,
                            descricao = :descricao,
                            cor = :cor,
                            status = CAST(:status AS status_projeto),
                            data_inicio = :dataInicio,
                            data_fim = :dataFim
                        WHERE id = :id
                        """)
                .param("id", p.id())
                .param("nome", p.nome())
                .param("slug", p.slug())
                .param("descricao", p.descricao())
                .param("cor", p.cor())
                .param("status", p.status().name())
                .param("dataInicio", p.dataInicio())
                .param("dataFim", p.dataFim())
                .update();
    }

    public int deleteById(long id) {
        return db.sql("DELETE FROM projeto WHERE id = :id").param("id", id).update();
    }
}
