package br.com.finexa.service;

import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;

public class CalculadoraFinanceiraTest {

    @Test
    public void deveCalcularSaldoPositivo() {
        CalculadoraFinanceira calculadora = new CalculadoraFinanceira();

        BigDecimal resultado = calculadora.calcularSaldo(
                new BigDecimal("1000.00"),
                new BigDecimal("400.00")
        );

        assertEquals(
                new BigDecimal("600.00"),
                resultado
        );
    }

    @Test
    public void deveCalcularSaldoNegativo() {
        CalculadoraFinanceira calculadora = new CalculadoraFinanceira();

        BigDecimal resultado = calculadora.calcularSaldo(
                new BigDecimal("500.00"),
                new BigDecimal("700.00")
        );

        assertEquals(
                new BigDecimal("-200.00"),
                resultado
        );
    }

    @Test
    public void deveCalcularSaldoIgualAZero() {
        CalculadoraFinanceira calculadora = new CalculadoraFinanceira();

        BigDecimal resultado = calculadora.calcularSaldo(
                new BigDecimal("800.00"),
                new BigDecimal("800.00")
        );

        assertEquals(
                new BigDecimal("0.00"),
                resultado
        );
    }
}