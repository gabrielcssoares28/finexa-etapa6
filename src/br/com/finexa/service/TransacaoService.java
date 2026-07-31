package br.com.finexa.service;

import br.com.finexa.exception.ValidacaoException;
import br.com.finexa.model.Despesa;
import br.com.finexa.model.Receita;
import br.com.finexa.model.Transacao;
import br.com.finexa.repository.DespesaRepository;
import br.com.finexa.repository.ReceitaRepository;
import java.math.BigDecimal;

public class TransacaoService {

    private final ReceitaRepository receitaRepository;
    private final DespesaRepository despesaRepository;

    public TransacaoService(
            ReceitaRepository receitaRepository,
            DespesaRepository despesaRepository
    ) {

        if (receitaRepository == null
                || despesaRepository == null) {

            throw new IllegalArgumentException(
                    "Os repositórios de transações são obrigatórios."
            );
        }

        this.receitaRepository = receitaRepository;
        this.despesaRepository = despesaRepository;
    }

    public Receita cadastrarReceita(Receita receita) {

        validarTransacao(receita);

        if (receita.getFonteRenda() == null
                || receita.getFonteRenda()
                        .getIdFonteRenda() == null
                || receita.getFonteRenda()
                        .getIdFonteRenda() <= 0) {

            throw new ValidacaoException(
                    "Informe uma fonte de renda válida."
            );
        }

        return receitaRepository.salvar(receita);
    }

    public Despesa cadastrarDespesa(Despesa despesa) {

        validarTransacao(despesa);

        if (despesa.getFormaPagamento() == null) {
            throw new ValidacaoException(
                    "Informe a forma de pagamento."
            );
        }

        return despesaRepository.salvar(despesa);
    }

    private void validarTransacao(
            Transacao transacao
    ) {

        if (transacao == null) {
            throw new ValidacaoException(
                    "Os dados da transação são obrigatórios."
            );
        }

        if (transacao.getDescricao() == null
                || transacao.getDescricao().isBlank()) {

            throw new ValidacaoException(
                    "Informe a descrição da transação."
            );
        }

        if (transacao.getValor() == null) {
            throw new ValidacaoException(
                    "Informe o valor da transação."
            );
        }

        if (transacao.getValor()
                .compareTo(BigDecimal.ZERO) <= 0) {

            throw new ValidacaoException(
                    "O valor deve ser maior que zero."
            );
        }

        if (transacao.getData() == null) {
            throw new ValidacaoException(
                    "Informe a data da transação."
            );
        }

        if (transacao.getUsuario() == null
                || transacao.getUsuario()
                        .getIdUsuario() == null
                || transacao.getUsuario()
                        .getIdUsuario() <= 0) {

            throw new ValidacaoException(
                    "Informe um usuário válido."
            );
        }

        if (transacao.getCategoria() == null
                || transacao.getCategoria()
                        .getIdCategoria() == null
                || transacao.getCategoria()
                        .getIdCategoria() <= 0) {

            throw new ValidacaoException(
                    "Informe uma categoria válida."
            );
        }
    }
}