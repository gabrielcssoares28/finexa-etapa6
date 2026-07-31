package br.com.finexa.config;

import br.com.finexa.exception.ConexaoException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class ConexaoFactory {

    private static final String NOME_ARQUIVO
            = "db.properties";

    private ConexaoFactory() {
    }

    public static Connection criarConexao() {

        Properties configuracoes
                = carregarConfiguracoes();

        String url = configuracoes.getProperty("db.url");
        String usuario = configuracoes.getProperty("db.user");
        String senha = configuracoes.getProperty("db.password");

        try {
            return DriverManager.getConnection(
                    url,
                    usuario,
                    senha
            );

        } catch (SQLException e) {
            throw new ConexaoException(
                    "Não foi possível conectar ao banco Finexa.",
                    e
            );
        }
    }

    private static Properties carregarConfiguracoes() {

        Path caminhoArquivo = Path.of(
                System.getProperty("user.dir"),
                NOME_ARQUIVO
        );

        Properties configuracoes = new Properties();

        try (
                InputStream arquivo
                        = Files.newInputStream(caminhoArquivo)
        ) {

            configuracoes.load(arquivo);

        } catch (IOException e) {
            throw new ConexaoException(
                    "O arquivo db.properties não foi encontrado "
                    + "na pasta principal do projeto.",
                    e
            );
        }

        validarConfiguracao(
                configuracoes,
                "db.url"
        );

        validarConfiguracao(
                configuracoes,
                "db.user"
        );

        validarConfiguracao(
                configuracoes,
                "db.password"
        );

        return configuracoes;
    }

    private static void validarConfiguracao(
            Properties configuracoes,
            String chave
    ) {

        String valor = configuracoes.getProperty(chave);

        if (valor == null || valor.isBlank()) {
            throw new ConexaoException(
                    "A configuração " + chave
                    + " não foi informada no arquivo "
                    + NOME_ARQUIVO + "."
            );
        }
    }
}