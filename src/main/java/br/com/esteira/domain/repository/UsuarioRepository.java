package br.com.esteira.domain.repository;

import br.com.esteira.domain.model.Usuario;
import br.com.esteira.domain.model.UsuarioAuth;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public class UsuarioRepository {

    private static final String COLS =
            "id, nome, email, avatar_url, ativo, created_at, updated_at";

    private final JdbcClient db;

    public UsuarioRepository(JdbcClient db) {
        this.db = db;
    }

    public List<Usuario> findAll() {
        return db.sql("SELECT " + COLS + " FROM usuario ORDER BY nome")
                .query(Usuario.class).list();
    }

    public Optional<Usuario> findById(long id) {
        return db.sql("SELECT " + COLS + " FROM usuario WHERE id = :id")
                .param("id", id).query(Usuario.class).optional();
    }

    public List<Usuario> findAllByIds(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        return db.sql("SELECT " + COLS + " FROM usuario WHERE id IN (:ids)")
                .param("ids", ids).query(Usuario.class).list();
    }

    public boolean existsById(long id) {
        return Boolean.TRUE.equals(db.sql("SELECT EXISTS(SELECT 1 FROM usuario WHERE id = :id)")
                .param("id", id).query(Boolean.class).single());
    }

    public boolean existsByEmail(String email) {
        return Boolean.TRUE.equals(db.sql("SELECT EXISTS(SELECT 1 FROM usuario WHERE email = :email)")
                .param("email", email).query(Boolean.class).single());
    }

    /** Credential lookup for login; {@code login} is matched against the email column. */
    public Optional<UsuarioAuth> findAuthByLogin(String login) {
        return db.sql("SELECT id, nome, email, senha_hash, ativo FROM usuario WHERE email = :login")
                .param("login", login).query(UsuarioAuth.class).optional();
    }

    public long insert(Usuario u) {
        return db.sql("""
                        INSERT INTO usuario (nome, email, avatar_url, ativo)
                        VALUES (:nome, :email, :avatarUrl, :ativo)
                        RETURNING id
                        """)
                .param("nome", u.nome())
                .param("email", u.email())
                .param("avatarUrl", u.avatarUrl())
                .param("ativo", u.ativo())
                .query(Long.class).single();
    }
}
