package br.com.esteira.domain.repository;

import br.com.esteira.domain.model.Etapa;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class EtapaRepository {

    private static final String COLS = """
            id, projeto_id, nome, cor, ordem, wip_limite, is_inicial, is_final,
            created_at, updated_at
            """;

    private final JdbcClient db;

    public EtapaRepository(JdbcClient db) {
        this.db = db;
    }

    public List<Etapa> findByProjetoOrderByOrdem(long projetoId) {
        return db.sql("SELECT " + COLS + " FROM etapa WHERE projeto_id = :pid ORDER BY ordem")
                .param("pid", projetoId).query(Etapa.class).list();
    }

    public Optional<Etapa> findById(long id) {
        return db.sql("SELECT " + COLS + " FROM etapa WHERE id = :id")
                .param("id", id).query(Etapa.class).optional();
    }

    public Optional<Etapa> findInicialByProjeto(long projetoId) {
        return db.sql("SELECT " + COLS + " FROM etapa WHERE projeto_id = :pid AND is_inicial ORDER BY ordem LIMIT 1")
                .param("pid", projetoId).query(Etapa.class).optional();
    }

    public int countByProjeto(long projetoId) {
        return db.sql("SELECT COUNT(*) FROM etapa WHERE projeto_id = :pid")
                .param("pid", projetoId).query(Integer.class).single();
    }

    public int nextOrdem(long projetoId) {
        return db.sql("SELECT COALESCE(MAX(ordem), 0) + 1 FROM etapa WHERE projeto_id = :pid")
                .param("pid", projetoId).query(Integer.class).single();
    }

    public long insert(Etapa e) {
        return db.sql("""
                        INSERT INTO etapa (projeto_id, nome, cor, ordem, wip_limite, is_inicial, is_final)
                        VALUES (:projetoId, :nome, :cor, :ordem, :wipLimite, :isInicial, :isFinal)
                        RETURNING id
                        """)
                .param("projetoId", e.projetoId())
                .param("nome", e.nome())
                .param("cor", e.cor())
                .param("ordem", e.ordem())
                .param("wipLimite", e.wipLimite())
                .param("isInicial", e.isInicial())
                .param("isFinal", e.isFinal())
                .query(Long.class).single();
    }

    public int update(Etapa e) {
        return db.sql("""
                        UPDATE etapa SET
                            nome = :nome,
                            cor = :cor,
                            ordem = :ordem,
                            wip_limite = :wipLimite,
                            is_inicial = :isInicial,
                            is_final = :isFinal
                        WHERE id = :id
                        """)
                .param("id", e.id())
                .param("nome", e.nome())
                .param("cor", e.cor())
                .param("ordem", e.ordem())
                .param("wipLimite", e.wipLimite())
                .param("isInicial", e.isInicial())
                .param("isFinal", e.isFinal())
                .update();
    }

    /** Single-row ordem update; the DEFERRABLE unique constraint tolerates transient collisions. */
    public int updateOrdem(long id, int ordem) {
        return db.sql("UPDATE etapa SET ordem = :ordem WHERE id = :id")
                .param("id", id).param("ordem", ordem).update();
    }

    public int deleteById(long id) {
        return db.sql("DELETE FROM etapa WHERE id = :id").param("id", id).update();
    }
}
