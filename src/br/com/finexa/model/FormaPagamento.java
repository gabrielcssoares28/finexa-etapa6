package br.com.finexa.model;

public enum FormaPagamento {

    PIX("Pix"),
    CARTAO("Cartão"),
    DINHEIRO("Dinheiro"),
    BOLETO("Boleto");

    private final String descricao;

    FormaPagamento(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public static FormaPagamento fromBanco(String valor) {
        for (FormaPagamento forma : FormaPagamento.values()) {
            if (forma.descricao.equalsIgnoreCase(valor)) {
                return forma;
            }
        }

        throw new IllegalArgumentException(
                "Forma de pagamento inválida: " + valor
        );
    }

    @Override
    public String toString() {
        return descricao;
    }
}