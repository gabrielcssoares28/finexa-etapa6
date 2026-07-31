package br.com.finexa.app;

import br.com.finexa.exception.ValidacaoException;
import br.com.finexa.service.AutenticacaoService;
import br.com.finexa.service.DashboardService;
import br.com.finexa.service.HistoricoService;
import br.com.finexa.service.TransacaoService;
import br.com.finexa.service.UsuarioService;
import br.com.finexa.repository.TransacaoRepository;
import br.com.finexa.repository.jdbc.TransacaoRepositoryJDBC;
import br.com.finexa.repository.ReceitaRepository;
import br.com.finexa.repository.DespesaRepository;
import br.com.finexa.repository.jdbc.ReceitaRepositoryJDBC;
import br.com.finexa.repository.jdbc.DespesaRepositoryJDBC;
import br.com.finexa.exception.PersistenciaException;
import br.com.finexa.repository.UsuarioRepository;
import br.com.finexa.repository.jdbc.UsuarioRepositoryJDBC;
import java.util.Optional;
import br.com.finexa.config.ConexaoFactory;
import br.com.finexa.exception.ConexaoException;
import java.sql.Connection;
import java.sql.SQLException;
import br.com.finexa.model.Categoria;
import br.com.finexa.model.Despesa;
import br.com.finexa.model.FormaPagamento;
import br.com.finexa.model.FonteRenda;
import br.com.finexa.model.Receita;
import br.com.finexa.model.ResumoFinanceiro;
import br.com.finexa.model.TipoUsuario;
import br.com.finexa.model.Transacao;
import br.com.finexa.model.Usuario;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        System.out.println("=== TESTE DOS MODELOS FINEXA ===");

        Usuario usuario = new Usuario(
                1,
                "Administrador",
                "admin@finexa.com",
                "123456",
                TipoUsuario.ADMINISTRADOR
        );

        Categoria categoriaReceita = new Categoria(
                3,
                "Salário"
        );

        Categoria categoriaDespesa = new Categoria(
                1,
                "Alimentação"
        );

        FonteRenda fonteRenda = new FonteRenda(
                1,
                "Trabalho"
        );

        Receita receita = new Receita(
                1,
                "Salário mensal",
                new BigDecimal("3800.00"),
                LocalDate.of(2026, 7, 28),
                usuario,
                categoriaReceita,
                fonteRenda
        );

        Despesa despesa = new Despesa(
                1,
                "Compras no supermercado",
                new BigDecimal("400.00"),
                LocalDate.of(2026, 7, 28),
                usuario,
                categoriaDespesa,
                FormaPagamento.PIX
        );

        List<Transacao> transacoes = new ArrayList<>();

        transacoes.add(receita);
        transacoes.add(despesa);

        System.out.println("\nUsuário:");
        System.out.println(usuario);

        System.out.println("\nTransações:");

        for (Transacao transacao : transacoes) {
            System.out.println(transacao);
        }

        ResumoFinanceiro resumo = new ResumoFinanceiro(
                receita.getValor(),
                despesa.getValor()
        );

        System.out.println("\n" + resumo);

        System.out.println(
                "\n[OK] Teste dos modelos concluído com sucesso."
        );
    
    System.out.println("\n=== TESTE DE CONEXÃO ===");

try (Connection conexao = ConexaoFactory.criarConexao()) {

    if (!conexao.isClosed()) {
        System.out.println(
                "[OK] Conexão com o banco Finexa realizada."
        );
    }

} catch (ConexaoException e) {

    System.out.println(
            "[ERRO] " + e.getMessage()
    );

    if (e.getCause() != null) {
        System.out.println(
                "Motivo: " + e.getCause().getMessage()
        );
    }

} catch (SQLException e) {

    System.out.println(
            "[ERRO] Não foi possível verificar a conexão."
    );

    System.out.println(
            "Motivo: " + e.getMessage()
    );
}
    System.out.println(
        "\n=== TESTE DO REPOSITÓRIO DE USUÁRIOS ==="
);

UsuarioRepository usuarioRepository
        = new UsuarioRepositoryJDBC();

try {

    Optional<Usuario> resultadoLogin
            = usuarioRepository.autenticar(
                    "admin@finexa.com",
                    "123456"
            );

    if (resultadoLogin.isPresent()) {

        Usuario usuarioAutenticado = resultadoLogin.get();

        System.out.println(
                "[OK] Usuário autenticado: "
                + usuarioAutenticado.getNome()
        );

        System.out.println(
                "ID: " + usuarioAutenticado.getIdUsuario()
        );

        System.out.println(
                "E-mail: " + usuarioAutenticado.getEmail()
        );

        System.out.println(
                "Tipo: "
                + usuarioAutenticado.getTipoUsuario()
        );

        Optional<Usuario> resultadoBusca
                = usuarioRepository.buscarPorId(
                        usuarioAutenticado.getIdUsuario()
                );

        if (resultadoBusca.isPresent()) {
            System.out.println(
                    "[OK] Usuário localizado pelo ID."
            );

            System.out.println(resultadoBusca.get());
        } else {
            System.out.println(
                    "[ERRO] Usuário não localizado pelo ID."
            );
        }

        System.out.println(
        "\n=== TESTE DOS REPOSITÓRIOS DE TRANSAÇÕES ==="
);

ReceitaRepository receitaRepository
        = new ReceitaRepositoryJDBC();

DespesaRepository despesaRepository
        = new DespesaRepositoryJDBC();

BigDecimal totalReceitasBanco
        = receitaRepository.calcularTotalPorUsuario(
                usuarioAutenticado.getIdUsuario()
        );

BigDecimal totalDespesasBanco
        = despesaRepository.calcularTotalPorUsuario(
                usuarioAutenticado.getIdUsuario()
        );

ResumoFinanceiro resumoBanco
        = new ResumoFinanceiro(
                totalReceitasBanco,
                totalDespesasBanco
        );

System.out.println(
        "[OK] Totais consultados no banco."
);

System.out.println(resumoBanco);

List<Receita> receitasBanco
        = receitaRepository.listarPorUsuario(
                usuarioAutenticado.getIdUsuario()
        );

List<Despesa> despesasBanco
        = despesaRepository.listarPorUsuario(
                usuarioAutenticado.getIdUsuario()
        );

System.out.println(
        "\nReceitas encontradas: "
        + receitasBanco.size()
);

for (Receita receitaBanco : receitasBanco) {
    System.out.println(receitaBanco);
}

System.out.println(
        "\nDespesas encontradas: "
        + despesasBanco.size()
);

for (Despesa despesaBanco : despesasBanco) {
    System.out.println(despesaBanco);
}

System.out.println(
        "\n[OK] Repositórios de receitas "
        + "e despesas testados."
);
   
System.out.println(
        "\n=== TESTE DO HISTÓRICO UNIFICADO ==="
);

TransacaoRepository transacaoRepository
        = new TransacaoRepositoryJDBC();

List<Transacao> historicoBanco
        = transacaoRepository.listarHistoricoPorUsuario(
                usuarioAutenticado.getIdUsuario()
        );

System.out.println(
        "Transações encontradas no histórico: "
        + historicoBanco.size()
);

for (Transacao transacaoBanco : historicoBanco) {
    System.out.println(transacaoBanco);
}

System.out.println(
        "\n[OK] Histórico unificado consultado com sucesso."
);

System.out.println(
        "\n=== TESTE DA CAMADA SERVICE ==="
);

AutenticacaoService autenticacaoService
        = new AutenticacaoService(
                usuarioRepository
        );

UsuarioService servicoUsuario
        = new UsuarioService(
                usuarioRepository
        );

DashboardService dashboardService
        = new DashboardService(
                receitaRepository,
                despesaRepository
        );

HistoricoService historicoService
        = new HistoricoService(
                transacaoRepository
        );

TransacaoService transacaoService
        = new TransacaoService(
                receitaRepository,
                despesaRepository
        );

Usuario usuarioPeloService
        = autenticacaoService.autenticar(
                "admin@finexa.com",
                "123456"
        );

System.out.println(
        "[OK] Autenticação realizada pelo Service: "
        + usuarioPeloService.getNome()
);

Usuario usuarioBuscadoPeloService
        = servicoUsuario.buscarPorId(
                usuarioPeloService.getIdUsuario()
        );

System.out.println(
        "[OK] Usuário buscado pelo Service: "
        + usuarioBuscadoPeloService.getNome()
);

ResumoFinanceiro resumoPeloService
        = dashboardService.gerarResumo(
                usuarioPeloService.getIdUsuario()
        );

System.out.println(
        "[OK] Resumo gerado pelo DashboardService."
);

System.out.println(resumoPeloService);

List<Transacao> historicoPeloService
        = historicoService.listarHistorico(
                usuarioPeloService.getIdUsuario()
        );

System.out.println(
        "[OK] Histórico consultado pelo Service: "
        + historicoPeloService.size()
        + " transações."
);

try {

    Despesa despesaInvalida = new Despesa(
            "Teste de validação",
            BigDecimal.ZERO,
            LocalDate.of(2026, 7, 30),
            usuarioPeloService,
            new Categoria(1, "Alimentação"),
            FormaPagamento.PIX
    );

    transacaoService.cadastrarDespesa(
            despesaInvalida
    );

    System.out.println(
            "[ERRO] A validação deveria impedir o cadastro."
    );

} catch (ValidacaoException e) {

    System.out.println(
            "[OK] Validação de transação funcionando: "
            + e.getMessage()
    );
}

System.out.println(
        "[OK] Camada Service testada com sucesso."
);

System.out.println(
        "\n=== TESTE CONTROLADO DE CADASTRO ==="
);

String descricaoReceitaTeste
        = "TESTE ETAPA 6 - RECEITA";

String descricaoDespesaTeste
        = "TESTE ETAPA 6 - DESPESA";

// Verifica se a receita de teste já existe.
boolean receitaTesteExiste
        = receitaRepository
                .listarPorUsuario(
                        usuarioPeloService.getIdUsuario()
                )
                .stream()
                .anyMatch(receitaExistente
                        -> descricaoReceitaTeste.equalsIgnoreCase(
                                receitaExistente.getDescricao()
                        )
                );

if (!receitaTesteExiste) {

    Receita receitaTeste = new Receita(
            descricaoReceitaTeste,
            new BigDecimal("10.00"),
            LocalDate.now(),
            usuarioPeloService,
            new Categoria(3, "Salário"),
            new FonteRenda(1, "Trabalho")
    );

    Receita receitaCadastrada
            = transacaoService.cadastrarReceita(
                    receitaTeste
            );

    System.out.println(
            "[OK] Receita cadastrada pelo Service."
    );

    System.out.println(
            "ID gerado: "
            + receitaCadastrada.getIdTransacao()
    );

} else {

    System.out.println(
            "[OK] Receita de teste já estava cadastrada."
    );
}

// Verifica se a despesa de teste já existe.
boolean despesaTesteExiste
        = despesaRepository
                .listarPorUsuario(
                        usuarioPeloService.getIdUsuario()
                )
                .stream()
                .anyMatch(despesaExistente
                        -> descricaoDespesaTeste.equalsIgnoreCase(
                                despesaExistente.getDescricao()
                        )
                );

if (!despesaTesteExiste) {

    Despesa despesaTeste = new Despesa(
            descricaoDespesaTeste,
            new BigDecimal("5.00"),
            LocalDate.now(),
            usuarioPeloService,
            new Categoria(1, "Alimentação"),
            FormaPagamento.PIX
    );

    Despesa despesaCadastrada
            = transacaoService.cadastrarDespesa(
                    despesaTeste
            );

    System.out.println(
            "[OK] Despesa cadastrada pelo Service."
    );

    System.out.println(
            "ID gerado: "
            + despesaCadastrada.getIdTransacao()
    );

} else {

    System.out.println(
            "[OK] Despesa de teste já estava cadastrada."
    );
}

ResumoFinanceiro resumoAposCadastro
        = dashboardService.gerarResumo(
                usuarioPeloService.getIdUsuario()
        );

System.out.println(
        "\nResumo após o teste de cadastro:"
);

System.out.println(resumoAposCadastro);

List<Transacao> historicoAposCadastro
        = historicoService.listarHistorico(
                usuarioPeloService.getIdUsuario()
        );

System.out.println(
        "\nQuantidade atual de transações: "
        + historicoAposCadastro.size()
);

System.out.println(
        "[OK] Teste controlado de cadastro concluído."
);

    } else {
        System.out.println(
                "[ERRO] E-mail ou senha inválidos."
        );
    }

} catch (PersistenciaException e) {

    System.out.println(
            "[ERRO] " + e.getMessage()
    );

    if (e.getCause() != null) {
        System.out.println(
                "Motivo: " + e.getCause().getMessage()
        );
    }
}
    
    }
    
}