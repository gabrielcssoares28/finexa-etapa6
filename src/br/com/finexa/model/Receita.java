package br.com.finexa.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Receita extends Transacao {

    private FonteRenda fonteRenda;

    public Receita() {
    }

    public Receita(
            String descricao,
            BigDecimal valor,
            LocalDate data,
            Usuario usuario,
            Categoria categoria,
            FonteRenda fonteRenda
    ) {
        super(descricao, valor, data, usuario, categoria);
        this.fonteRenda = fonteRenda;
    }

    public Receita(
            Integer idReceita,
            String descricao,
            BigDecimal valor,
            LocalDate data,
            Usuario usuario,
            Categoria categoria,
            FonteRenda fonteRenda
    ) {
        super(
                idReceita,
                descricao,
                valor,
                data,
                usuario,
                categoria
        );

        this.fonteRenda = fonteRenda;
    }

    @Override
    public TipoTransacao getTipo() {
        return TipoTransacao.RECEITA;
    }

    public FonteRenda getFonteRenda() {
        return fonteRenda;
    }

    public void setFonteRenda(FonteRenda fonteRenda) {
        this.fonteRenda = fonteRenda;
    }
}