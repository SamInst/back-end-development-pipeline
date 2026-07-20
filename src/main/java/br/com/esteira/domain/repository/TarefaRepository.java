package br.com.esteira.domain.repository;

import br.com.esteira.domain.model.Tarefa;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class TarefaRepository {

    // prioridade cast to text so DataClassRowMapper can convert it to the Java enum.
    private static final String COLS = """
            id, modulo_id, etapa_id, codigo, titulo, descricao,
            prioridade::text AS prioridade, ordem, autor_id, designado_id,
            inicio_previsto, fim_previsto, estimativa_horas,
            inicio_real, fim_real, horas_gastas, bloqueada, motivo_bloqueio,
            created_at, updated_at
            """;

    private final JdbcClient db;

    public TarefaRepository(JdbcClient db) {
        this.db = db;
    }

    public Optional<Tarefa> findById(long id) {
        return db.sql("SELECT " + COLS + " FROM tarefa WHERE id = :id")
                .param("id", id).query(Tarefa.class).optional();
    }

    public List<Tarefa> findByEtapaOrderByOrdem(long etapaId) {
        return db.sql("SELECT " + COLS + " FROM tarefa WHERE etapa_id = :eid ORDER BY ordem, id")
                .param("eid", etapaId).query(Tarefa.class).list();
    }

    /** Open tasks (not concluded) currently sitting in a stage - used for WIP limits. */
    public int countOpenByEtapa(long etapaId) {
        return db.sql("SELECT COUNT(*) FROM tarefa WHERE etapa_id = :eid AND fim_real IS NULL")
                .param("eid", etapaId).query(Integer.class).single();
    }

    public int countByEtapa(long etapaId) {
        return db.sql("SELECT COUNT(*) FROM tarefa WHERE etapa_id = :eid")
                .param("eid", etapaId).query(Integer.class).single();
    }

    /**
     * Next sequential number for a project's task codes, derived from the numeric
     * suffix of existing {@code codigo} values ({slug}-{n}). Call inside the
     * transaction that holds the project row lock.
     */
    public int nextSequenceForProjeto(long projetoId) {
        return db.sql("""
                        SELECT COALESCE(MAX((regexp_replace(t.codigo, '^.*-', ''))::int), 0) + 1
                        FROM tarefa t
                        JOIN modulo m ON m.id = t.modulo_id
                        WHERE m.projeto_id = :pid
                        """)
                .param("pid", projetoId).query(Integer.class).single();
    }

    public long insert(Tarefa t) {
        return db.sql("""
                        INSERT INTO tarefa (
                            modulo_id, etapa_id, codigo, titulo, descricao, prioridade, ordem,
                            autor_id, designado_id, inicio_previsto, fim_previsto, estimativa_horas,
                            inicio_real, fim_real, horas_gastas, bloqueada, motivo_bloqueio)
                        VALUES (
                            :moduloId, :etapaId, :codigo, :titulo, :descricao,
                            CAST(:prioridade AS prioridade_tarefa), :ordem,
                            :autorId, :designadoId, :inicioPrevisto, :fimPrevisto, :estimativaHoras,
                            :inicioReal, :fimReal, :horasGastas, :bloqueada, :motivoBloqueio)
                        RETURNING id
                        """)
                .param("moduloId", t.moduloId())
                .param("etapaId", t.etapaId())
                .param("codigo", t.codigo())
                .param("titulo", t.titulo())
                .param("descricao", t.descricao())
                .param("prioridade", t.prioridade().name())
                .param("ordem", t.ordem())
                .param("autorId", t.autorId())
                .param("designadoId", t.designadoId())
                .param("inicioPrevisto", t.inicioPrevisto())
                .param("fimPrevisto", t.fimPrevisto())
                .param("estimativaHoras", t.estimativaHoras())
                .param("inicioReal", t.inicioReal())
                .param("fimReal", t.fimReal())
                .param("horasGastas", t.horasGastas())
                .param("bloqueada", t.bloqueada())
                .param("motivoBloqueio", t.motivoBloqueio())
                .query(Long.class).single();
    }

    /** Updates the editable planning fields (not codigo, stage, block, or system timestamps). */
    public int update(Tarefa t) {
        return db.sql("""
                        UPDATE tarefa SET
                            modulo_id = :moduloId,
                            titulo = :titulo,
                            descricao = :descricao,
                            prioridade = CAST(:prioridade AS prioridade_tarefa),
                            designado_id = :designadoId,
                            inicio_previsto = :inicioPrevisto,
                            fim_previsto = :fimPrevisto,
                            estimativa_horas = :estimativaHoras,
                            horas_gastas = :horasGastas
                        WHERE id = :id
                        """)
                .param("id", t.id())
                .param("moduloId", t.moduloId())
                .param("titulo", t.titulo())
                .param("descricao", t.descricao())
                .param("prioridade", t.prioridade().name())
                .param("designadoId", t.designadoId())
                .param("inicioPrevisto", t.inicioPrevisto())
                .param("fimPrevisto", t.fimPrevisto())
                .param("estimativaHoras", t.estimativaHoras())
                .param("horasGastas", t.horasGastas())
                .update();
    }

    public int updateEtapaAndOrdem(long id, long etapaId, int ordem) {
        return db.sql("UPDATE tarefa SET etapa_id = :eid, ordem = :ordem WHERE id = :id")
                .param("id", id).param("eid", etapaId).param("ordem", ordem).update();
    }

    /** Moves a task to a (module, stage) slot at a position — used by cross-module board drops. */
    public int updateModuloEtapaAndOrdem(long id, long moduloId, long etapaId, int ordem) {
        return db.sql("UPDATE tarefa SET modulo_id = :mid, etapa_id = :eid, ordem = :ordem WHERE id = :id")
                .param("id", id).param("mid", moduloId).param("eid", etapaId).param("ordem", ordem).update();
    }

    public int updateOrdem(long id, int ordem) {
        return db.sql("UPDATE tarefa SET ordem = :ordem WHERE id = :id")
                .param("id", id).param("ordem", ordem).update();
    }

    /** Sets inicio_real only if it is still null (crossing out of the initial stage). */
    public int setInicioRealIfNull(long id, OffsetDateTime ts) {
        return db.sql("UPDATE tarefa SET inicio_real = :ts WHERE id = :id AND inicio_real IS NULL")
                .param("id", id).param("ts", ts).update();
    }

    /** Sets fim_real only if it is still null (reaching a final stage). */
    public int setFimRealIfNull(long id, OffsetDateTime ts) {
        return db.sql("UPDATE tarefa SET fim_real = :ts WHERE id = :id AND fim_real IS NULL")
                .param("id", id).param("ts", ts).update();
    }

    /** Clears fim_real (moving back out of a final stage). */
    public int clearFimReal(long id) {
        return db.sql("UPDATE tarefa SET fim_real = NULL WHERE id = :id")
                .param("id", id).update();
    }

    public int updateBloqueio(long id, boolean bloqueada, String motivo) {
        return db.sql("UPDATE tarefa SET bloqueada = :bloqueada, motivo_bloqueio = :motivo WHERE id = :id")
                .param("id", id).param("bloqueada", bloqueada).param("motivo", motivo).update();
    }

    public int deleteById(long id) {
        return db.sql("DELETE FROM tarefa WHERE id = :id").param("id", id).update();
    }
}
