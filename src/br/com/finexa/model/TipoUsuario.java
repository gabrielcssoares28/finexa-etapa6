package br.com.finexa.model;

public enum TipoUsuario {

    ADMINISTRADOR("administrador"),
    COMUM("comum"),
    CONVIDADO("convidado");

    private final String valorBanco;

    TipoUsuario(String valorBanco) {
        this.valorBanco = valorBanco;
    }

    public String getValorBanco() {
        return valorBanco;
    }

    public static TipoUsuario fromBanco(String valor) {
        for (TipoUsuario tipo : TipoUsuario.values()) {
            if (tipo.valorBanco.equalsIgnoreCase(valor)) {
                return tipo;
            }
        }

        throw new IllegalArgumentException(
                "Tipo de usuário inválido: " + valor
        );
    }
}