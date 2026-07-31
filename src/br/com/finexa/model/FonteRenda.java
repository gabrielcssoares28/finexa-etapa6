package br.com.finexa.model;

public class FonteRenda {

    private Integer idFonteRenda;
    private String nome;

    public FonteRenda() {
    }

    public FonteRenda(String nome) {
        this.nome = nome;
    }

    public FonteRenda(Integer idFonteRenda, String nome) {
        this.idFonteRenda = idFonteRenda;
        this.nome = nome;
    }

    public Integer getIdFonteRenda() {
        return idFonteRenda;
    }

    public void setIdFonteRenda(Integer idFonteRenda) {
        this.idFonteRenda = idFonteRenda;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    @Override
    public String toString() {
        return idFonteRenda + " - " + nome;
    }
}