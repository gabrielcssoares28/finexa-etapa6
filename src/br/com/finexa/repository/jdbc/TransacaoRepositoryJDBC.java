package br.com.finexa.repository.jdbc;

import br.com.finexa.config.ConexaoFactory;
import br.com.finexa.exception.PersistenciaException;
import br.com.finexa.model.Categoria;
import br.com.finexa.model.Despesa;
import br.com.finexa.model.FormaPagamento;
import br.com.finexa.model.FonteRenda;
import br.com.finexa.model.Receita;
import br.com.finexa.model.Transacao;
import br.com.finexa.model.Usuario;
import br.com.finexa.repository.TransacaoRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TransacaoRepositoryJDBC
        implements TransacaoRepository {

    @Override
    public List<Transacao> listarHistoricoPorUsuario(
            int idUsuario
    ) {

        String sql = """
                SELECT
                    id_receita AS id_transacao,
                    descricao,
                    valor,
                    data_recebimento AS data,
                    id_usuario,
                    id_categoria,
                    id_fonte_renda,
                    NULL AS forma_pagamento,
                    'RECEITA' AS tipo
                FROM receitas
                WHERE id_usuario = ?

                UNION ALL

                SELECT
                    id_despesa AS id_transacao,
                    descricao,
                    valor,
                    data_pagamento AS data,
                    id_usuario,
                    id_categoria,
                    NULL AS id_fonte_renda,
                    forma_pagamento,
                    'DESPESA' AS tipo
                FROM despesas
                WHERE id_usuario = ?

                ORDER BY data DESC, id_transacao DESC
                """;

        List<Transacao> historico = new ArrayList<>();

        try (
                Connection conexao
                        = ConexaoFactory.criarConexao();

                PreparedStatement comando
                        = conexao.prepareStatement(sql)
        ) {

            comando.setInt(1, idUsuario);
            comando.setInt(2, idUsuario);

            try (
                    ResultSet resultado
                            = comando.executeQuery()
            ) {

                while (resultado.next()) {
                    historico.add(
                            mapearTransacao(resultado)
                    );
                }
            }

            return historico;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Erro ao listar o histórico de transações.",
                    e
            );
        }
    }

    private Transacao mapearTransacao(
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

        String tipo = resultado.getString("tipo");

        if ("RECEITA".equalsIgnoreCase(tipo)) {

            FonteRenda fonteRenda = new FonteRenda();

            fonteRenda.setIdFonteRenda(
                    resultado.getInt("id_fonte_renda")
            );

            return new Receita(
                    resultado.getInt("id_transacao"),
                    resultado.getString("descricao"),
                    resultado.getBigDecimal("valor"),
                    resultado.getDate("data").toLocalDate(),
                    usuario,
                    categoria,
                    fonteRenda
            );
        }

        return new Despesa(
                resultado.getInt("id_transacao"),
                resultado.getString("descricao"),
                resultado.getBigDecimal("valor"),
                resultado.getDate("data").toLocalDate(),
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