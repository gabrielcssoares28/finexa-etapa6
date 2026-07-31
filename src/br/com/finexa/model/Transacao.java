package br.com.finexa.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public abstract class Transacao {

    private Integer idTransacao;
    private String descricao;
    private BigDecimal valor;
    private LocalDate data;
    private Usuario usuario;
    private Categoria categoria;

    public Transacao() {
    }

    public Transacao(
            String descricao,
            BigDecimal valor,
            LocalDate data,
            Usuario usuario,
            Categoria categoria
    ) {
        this.descricao = descricao;
        this.valor = valor;
        this.data = data;
        this.usuario = usuario;
        this.categoria = categoria;
    }

    public Transacao(
            Integer idTransacao,
            String descricao,
            BigDecimal valor,
            LocalDate data,
            Usuario usuario,
            Categoria categoria
    ) {
        this.idTransacao = idTransacao;
        this.descricao = descricao;
        this.valor = valor;
        this.data = data;
        this.usuario = usuario;
        this.categoria = categoria;
    }

    public abstract TipoTransacao getTipo();

    public Integer getIdTransacao() {
        return idTransacao;
    }

    public void setIdTransacao(Integer idTransacao) {
        this.idTransacao = idTransacao;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    @Override
public String toString() {

    String categoriaTexto;

    if (categoria == null) {
        categoriaTexto = "Sem categoria";
    } else if (categoria.getNome() != null) {
        categoriaTexto = categoria.getNome();
    } else {
        categoriaTexto = "Categoria #"
                + categoria.getIdCategoria();
    }

    return getTipo()
            + " | " + descricao
            + " | R$ " + valor
            + " | " + data
            + " | " + categoriaTexto;
}
}