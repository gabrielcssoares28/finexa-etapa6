package br.com.finexa.service;

import br.com.finexa.exception.ValidacaoException;
import br.com.finexa.model.Transacao;
import br.com.finexa.repository.TransacaoRepository;
import java.util.List;

public class HistoricoService {

    private final TransacaoRepository transacaoRepository;

    public HistoricoService(
            TransacaoRepository transacaoRepository
    ) {

        if (transacaoRepository == null) {
            throw new IllegalArgumentException(
                    "O repositório de transações é obrigatório."
            );
        }

        this.transacaoRepository = transacaoRepository;
    }

    public List<Transacao> listarHistorico(
            int idUsuario
    ) {

        if (idUsuario <= 0) {
            throw new ValidacaoException(
                    "O ID do usuário é inválido."
            );
        }

        return transacaoRepository
                .listarHistoricoPorUsuario(idUsuario);
    }
}