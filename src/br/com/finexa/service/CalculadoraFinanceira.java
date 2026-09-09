package br.com.finexa.service;

import java.math.BigDecimal;

public class CalculadoraFinanceira {

    public BigDecimal calcularSaldo(
            BigDecimal totalReceitas,
            BigDecimal totalDespesas
    ) {
        return totalReceitas.subtract(totalDespesas);
    }
}