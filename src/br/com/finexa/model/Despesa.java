package br.com.finexa.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Despesa extends Transacao {

    private FormaPagamento formaPagamento;

    public Despesa() {
    }

    public Despesa(
            String descricao,
            BigDecimal valor,
            LocalDate data,
            Usuario usuario,
            Categoria categoria,
            FormaPagamento formaPagamento
    ) {
        super(descricao, valor, data, usuario, categoria);
        this.formaPagamento = formaPagamento;
    }

    public Despesa(
            Integer idDespesa,
            String descricao,
            BigDecimal valor,
            LocalDate data,
            Usuario usuario,
            Categoria categoria,
            FormaPagamento formaPagamento
    ) {
        super(
                idDespesa,
                descricao,
                valor,
                data,
                usuario,
                categoria
        );

        this.formaPagamento = formaPagamento;
    }

    @Override
    public TipoTransacao getTipo() {
        return TipoTransacao.DESPESA;
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(FormaPagamento formaPagamento) {
        this.formaPagamento = formaPagamento;
    }
}