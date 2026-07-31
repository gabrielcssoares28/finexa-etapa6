package br.com.finexa.service;

import br.com.finexa.exception.ValidacaoException;
import br.com.finexa.model.ResumoFinanceiro;
import br.com.finexa.repository.DespesaRepository;
import br.com.finexa.repository.ReceitaRepository;
import java.math.BigDecimal;

public class DashboardService {

    private final ReceitaRepository receitaRepository;
    private final DespesaRepository despesaRepository;

    public DashboardService(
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

    public ResumoFinanceiro gerarResumo(
            int idUsuario
    ) {

        validarIdUsuario(idUsuario);

        BigDecimal totalReceitas
                = receitaRepository
                        .calcularTotalPorUsuario(idUsuario);

        BigDecimal totalDespesas
                = despesaRepository
                        .calcularTotalPorUsuario(idUsuario);

        return new ResumoFinanceiro(
                totalReceitas,
                totalDespesas
        );
    }

    private void validarIdUsuario(int idUsuario) {

        if (idUsuario <= 0) {
            throw new ValidacaoException(
                    "O ID do usuário é inválido."
            );
        }
    }
}