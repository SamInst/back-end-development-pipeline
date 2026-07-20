package br.com.esteira.domain.repository;

import br.com.esteira.domain.model.Modulo;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ModuloRepository {

    private static final String COLS = """
            id, projeto_id, nome, descricao, cor, ordem, arquivado,
            created_at, updated_at
            """;

    private final JdbcClient db;

    public ModuloRepository(JdbcClient db) {
        this.db = db;
    }

    public List<Modulo> findByProjetoOrderByOrdem(long projetoId) {
        return db.sql("SELECT " + COLS + " FROM modulo WHERE projeto_id = :pid ORDER BY ordem")
                .param("pid", projetoId).query(Modulo.class).list();
    }

    public Optional<Modulo> findById(long id) {
        return db.sql("SELECT " + COLS + " FROM modulo WHERE id = :id")
                .param("id", id).query(Modulo.class).optional();
    }

    public int nextOrdem(long projetoId) {
        return db.sql("SELECT COALESCE(MAX(ordem), 0) + 1 FROM modulo WHERE projeto_id = :pid")
                .param("pid", projetoId).query(Integer.class).single();
    }

    public long insert(Modulo m) {
        return db.sql("""
                        INSERT INTO modulo (projeto_id, nome, descricao, cor, ordem, arquivado)
                        VALUES (:projetoId, :nome, :descricao, :cor, :ordem, :arquivado)
                        RETURNING id
                        """)
                .param("projetoId", m.projetoId())
                .param("nome", m.nome())
                .param("descricao", m.descricao())
                .param("cor", m.cor())
                .param("ordem", m.ordem())
                .param("arquivado", m.arquivado())
                .query(Long.class).single();
    }

    public int update(Modulo m) {
        return db.sql("""
                        UPDATE modulo SET
                            nome = :nome,
                            descricao = :descricao,
                            cor = :cor,
                            ordem = :ordem,
                            arquivado = :arquivado
                        WHERE id = :id
                        """)
                .param("id", m.id())
                .param("nome", m.nome())
                .param("descricao", m.descricao())
                .param("cor", m.cor())
                .param("ordem", m.ordem())
                .param("arquivado", m.arquivado())
                .update();
    }

    public int deleteById(long id) {
        return db.sql("DELETE FROM modulo WHERE id = :id").param("id", id).update();
    }
}
