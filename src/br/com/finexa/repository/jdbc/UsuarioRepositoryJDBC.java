package br.com.finexa.repository.jdbc;

import br.com.finexa.config.ConexaoFactory;
import br.com.finexa.exception.PersistenciaException;
import br.com.finexa.model.TipoUsuario;
import br.com.finexa.model.Usuario;
import br.com.finexa.repository.UsuarioRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class UsuarioRepositoryJDBC implements UsuarioRepository {

    @Override
    public Usuario salvar(Usuario usuario) {

        String sql = """
                INSERT INTO usuarios
                (nome, email, senha, tipo_usuario)
                VALUES (?, ?, ?, ?)
                """;

        try (
                Connection conexao = ConexaoFactory.criarConexao();
                PreparedStatement comando = conexao.prepareStatement(
                        sql,
                        Statement.RETURN_GENERATED_KEYS
                )
        ) {

            comando.setString(1, usuario.getNome());
            comando.setString(2, usuario.getEmail());
            comando.setString(3, usuario.getSenha());
            comando.setString(
                    4,
                    usuario.getTipoUsuario().getValorBanco()
            );

            int linhasAfetadas = comando.executeUpdate();

            if (linhasAfetadas == 0) {
                throw new PersistenciaException(
                        "Nenhum usuário foi cadastrado."
                );
            }

            try (ResultSet chavesGeradas = comando.getGeneratedKeys()) {

                if (chavesGeradas.next()) {
                    usuario.setIdUsuario(chavesGeradas.getInt(1));
                } else {
                    throw new PersistenciaException(
                            "O banco não retornou o ID do usuário."
                    );
                }
            }

            return usuario;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao cadastrar o usuário.",
                    e
            );
        }
    }

    @Override
    public Optional<Usuario> autenticar(
            String email,
            String senha
    ) {

        String sql = """
                SELECT
                    id_usuario,
                    nome,
                    email,
                    senha,
                    tipo_usuario
                FROM usuarios
                WHERE email = ?
                  AND senha = ?
                """;

        try (
                Connection conexao = ConexaoFactory.criarConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)
        ) {

            comando.setString(1, email);
            comando.setString(2, senha);

            try (ResultSet resultado = comando.executeQuery()) {

                if (resultado.next()) {
                    return Optional.of(mapearUsuario(resultado));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao autenticar o usuário.",
                    e
            );
        }
    }

    @Override
    public Optional<Usuario> buscarPorId(int idUsuario) {

        String sql = """
                SELECT
                    id_usuario,
                    nome,
                    email,
                    senha,
                    tipo_usuario
                FROM usuarios
                WHERE id_usuario = ?
                """;

        try (
                Connection conexao = ConexaoFactory.criarConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)
        ) {

            comando.setInt(1, idUsuario);

            try (ResultSet resultado = comando.executeQuery()) {

                if (resultado.next()) {
                    return Optional.of(mapearUsuario(resultado));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao buscar o usuário.",
                    e
            );
        }
    }

    @Override
    public void atualizar(Usuario usuario) {

        String sql = """
                UPDATE usuarios
                SET nome = ?,
                    email = ?,
                    senha = ?,
                    tipo_usuario = ?
                WHERE id_usuario = ?
                """;

        try (
                Connection conexao = ConexaoFactory.criarConexao();
                PreparedStatement comando = conexao.prepareStatement(sql)
        ) {

            comando.setString(1, usuario.getNome());
            comando.setString(2, usuario.getEmail());
            comando.setString(3, usuario.getSenha());
            comando.setString(
                    4,
                    usuario.getTipoUsuario().getValorBanco()
            );
            comando.setInt(5, usuario.getIdUsuario());

            int linhasAfetadas = comando.executeUpdate();

            if (linhasAfetadas == 0) {
                throw new PersistenciaException(
                        "Usuário não encontrado para atualização."
                );
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao atualizar o usuário.",
                    e
            );
        }
    }

    private Usuario mapearUsuario(ResultSet resultado)
            throws SQLException {

        return new Usuario(
                resultado.getInt("id_usuario"),
                resultado.getString("nome"),
                resultado.getString("email"),
                resultado.getString("senha"),
                TipoUsuario.fromBanco(
                        resultado.getString("tipo_usuario")
                )
        );
    }
}