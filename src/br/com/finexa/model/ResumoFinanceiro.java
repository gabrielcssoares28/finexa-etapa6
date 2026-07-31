package br.com.finexa.model;

import java.math.BigDecimal;

public class ResumoFinanceiro {

    private final BigDecimal totalReceitas;
    private final BigDecimal totalDespesas;

    public ResumoFinanceiro(
            BigDecimal totalReceitas,
            BigDecimal totalDespesas
    ) {
        this.totalReceitas = totalReceitas == null
                ? BigDecimal.ZERO
                : totalReceitas;

        this.totalDespesas = totalDespesas == null
                ? BigDecimal.ZERO
                : totalDespesas;
    }

    public BigDecimal getTotalReceitas() {
        return totalReceitas;
    }

    public BigDecimal getTotalDespesas() {
        return totalDespesas;
    }

    public BigDecimal getSaldo() {
        return totalReceitas.subtract(totalDespesas);
    }

    @Override
    public String toString() {
        return "Resumo Financeiro"
                + "\nReceitas: R$ " + totalReceitas
                + "\nDespesas: R$ " + totalDespesas
                + "\nSaldo: R$ " + getSaldo();
    }
}