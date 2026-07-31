package br.com.finexa.repository.jdbc;

import br.com.finexa.config.ConexaoFactory;
import br.com.finexa.exception.PersistenciaException;
import br.com.finexa.model.Categoria;
import br.com.finexa.model.Despesa;
import br.com.finexa.model.FormaPagamento;
import br.com.finexa.model.Usuario;
import br.com.finexa.repository.DespesaRepository;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DespesaRepositoryJDBC
        implements DespesaRepository {

    @Override
    public Despesa salvar(Despesa despesa) {

        String sql = """
                INSERT INTO despesas
                (
                    descricao,
                    valor,
                    data_pagamento,
                    forma_pagamento,
                    id_usuario,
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
                    despesa.getDescricao()
            );

            comando.setBigDecimal(
                    2,
                    despesa.getValor()
            );

            comando.setDate(
                    3,
                    java.sql.Date.valueOf(despesa.getData())
            );

            comando.setString(
                    4,
                    despesa.getFormaPagamento()
                            .getDescricao()
            );

            comando.setInt(
                    5,
                    despesa.getUsuario().getIdUsuario()
            );

            comando.setInt(
                    6,
                    despesa.getCategoria().getIdCategoria()
            );

            int linhasAfetadas = comando.executeUpdate();

            if (linhasAfetadas == 0) {
                throw new PersistenciaException(
                        "Nenhuma despesa foi cadastrada."
                );
            }

            try (
                    ResultSet chavesGeradas
                            = comando.getGeneratedKeys()
            ) {

                if (chavesGeradas.next()) {
                    despesa.setIdTransacao(
                            chavesGeradas.getInt(1)
                    );
                } else {
                    throw new PersistenciaException(
                            "O banco não retornou o ID da despesa."
                    );
                }
            }

            return despesa;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao cadastrar a despesa.",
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
                FROM despesas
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
                    "Erro ao calcular o total de despesas.",
                    e
            );
        }
    }

    @Override
    public List<Despesa> listarPorUsuario(
            int idUsuario
    ) {

        String sql = """
                SELECT
                    id_despesa,
                    descricao,
                    valor,
                    data_pagamento,
                    forma_pagamento,
                    id_usuario,
                    id_categoria
                FROM despesas
                WHERE id_usuario = ?
                ORDER BY data_pagamento DESC
                """;

        List<Despesa> despesas = new ArrayList<>();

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
                    despesas.add(
                            mapearDespesa(resultado)
                    );
                }
            }

            return despesas;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao listar as despesas.",
                    e
            );
        }
    }

    private Despesa mapearDespesa(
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

        return new Despesa(
                resultado.getInt("id_despesa"),
                resultado.getString("descricao"),
                resultado.getBigDecimal("valor"),
                resultado.getDate(
                        "data_pagamento"
                ).toLocalDate(),
                usuario,
                categoria,
                FormaPagamento.fromBanco(
                        resultado.getString(
                                "forma_pagamento"
                        )
                )
        );
    }
}