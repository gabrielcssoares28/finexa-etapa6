package br.com.finexa.repository.jdbc;

import br.com.finexa.config.ConexaoFactory;
import br.com.finexa.exception.PersistenciaException;
import br.com.finexa.model.Categoria;
import br.com.finexa.model.FonteRenda;
import br.com.finexa.model.Receita;
import br.com.finexa.model.Usuario;
import br.com.finexa.repository.ReceitaRepository;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ReceitaRepositoryJDBC
        implements ReceitaRepository {

    @Override
    public Receita salvar(Receita receita) {

        String sql = """
                INSERT INTO receitas
                (
                    descricao,
                    valor,
                    data_recebimento,
                    id_usuario,
                    id_fonte_renda,
                    id_categoria
                )
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (
                Connection conexao
                        = ConexaoFactory.criarConexao();

                PreparedStatement comando
                        = conexao.prepareStatement(
                                sql,
                                Statement.RETURN_GENERATED_KEYS
                        )
        ) {

            comando.setString(
                    1,
                    receita.getDescricao()
            );

            comando.setBigDecimal(
                    2,
                    receita.getValor()
            );

            comando.setDate(
                    3,
                    java.sql.Date.valueOf(receita.getData())
            );

            comando.setInt(
                    4,
                    receita.getUsuario().getIdUsuario()
            );

            comando.setInt(
                    5,
                    receita.getFonteRenda().getIdFonteRenda()
            );

            comando.setInt(
                    6,
                    receita.getCategoria().getIdCategoria()
            );

            int linhasAfetadas = comando.executeUpdate();

            if (linhasAfetadas == 0) {
                throw new PersistenciaException(
                        "Nenhuma receita foi cadastrada."
                );
            }

            try (
                    ResultSet chavesGeradas
                            = comando.getGeneratedKeys()
            ) {

                if (chavesGeradas.next()) {
                    receita.setIdTransacao(
                            chavesGeradas.getInt(1)
                    );
                } else {
                    throw new PersistenciaException(
                            "O banco não retornou o ID da receita."
                    );
                }
            }

            return receita;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao cadastrar a receita.",
                    e
            );
        }
    }

    @Override
    public BigDecimal calcularTotalPorUsuario(
            int idUsuario
    ) {

        String sql = """
                SELECT COALESCE(SUM(valor), 0) AS total
                FROM receitas
                WHERE id_usuario = ?
                """;

        try (
                Connection conexao
                        = ConexaoFactory.criarConexao();

                PreparedStatement comando
                        = conexao.prepareStatement(sql)
        ) {

            comando.setInt(1, idUsuario);

            try (
                    ResultSet resultado
                            = comando.executeQuery()
            ) {

                if (resultado.next()) {
                    return resultado.getBigDecimal("total");
                }

                return BigDecimal.ZERO;
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao calcular o total de receitas.",
                    e
            );
        }
    }

    @Override
    public List<Receita> listarPorUsuario(
            int idUsuario
    ) {

        String sql = """
                SELECT
                    id_receita,
                    descricao,
                    valor,
                    data_recebimento,
                    id_usuario,
                    id_fonte_renda,
                    id_categoria
                FROM receitas
                WHERE id_usuario = ?
                ORDER BY data_recebimento DESC
                """;

        List<Receita> receitas = new ArrayList<>();

        try (
                Connection conexao
                        = ConexaoFactory.criarConexao();

                PreparedStatement comando
                        = conexao.prepareStatement(sql)
        ) {

            comando.setInt(1, idUsuario);

            try (
                    ResultSet resultado
                            = comando.executeQuery()
            ) {

                while (resultado.next()) {
                    receitas.add(
                            mapearReceita(resultado)
                    );
                }
            }

            return receitas;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao listar as receitas.",
                    e
            );
        }
    }

    private Receita mapearReceita(
            ResultSet resultado
    ) throws SQLException {

        Usuario usuario = new Usuario();
        usuario.setIdUsuario(
                resultado.getInt("id_usuario")
        );

        Categoria categoria = new Categoria();
        categoria.setIdCategoria(
                resultado.getInt("id_categoria")
        );

        FonteRenda fonteRenda = new FonteRenda();
        fonteRenda.setIdFonteRenda(
                resultado.getInt("id_fonte_renda")
        );

        return new Receita(
                resultado.getInt("id_receita"),
                resultado.getString("descricao"),
                resultado.getBigDecimal("valor"),
                resultado.getDate(
                        "data_recebimento"
                ).toLocalDate(),
                usuario,
                categoria,
                fonteRenda
        );
    }
}