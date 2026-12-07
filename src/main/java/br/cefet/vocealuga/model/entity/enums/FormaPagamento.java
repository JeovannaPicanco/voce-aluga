package br.cefet.vocealuga.model.entity.enums;

/**
 * Meio de pagamento aceito na devolução.
 */
public enum FormaPagamento {

    /** Dinheiro. */
    DINHEIRO("Dinheiro"),

    /** Cartão de crédito. */
    CARTAO_CREDITO("Cartão de crédito");

    /** Texto exibido nas telas. */
    private final String descricao;

    /**
     * Cria a constante com a descrição informada.
     *
     * @param descricao {@link #descricao}
     */
    FormaPagamento(String descricao) {
        this.descricao = descricao;
    }

    /**
     * Retorna o texto usado para exibir o valor nas telas.
     *
     * @return descrição legível do valor
     */
    public String getDescricao() {
        return this.descricao;
    }

    @Override
    public String toString() {
        return this.descricao;
    }
}
