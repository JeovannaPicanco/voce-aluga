package br.cefet.vocealuga.model.entity.enums;

/**
 * Resultado financeiro de um pagamento.
 */
public enum StatusPagamento {

    /** Pendente. */
    PENDENTE("Pendente"),

    /** Confirmado. */
    CONFIRMADO("Confirmado"),

    /** Estornado. */
    ESTORNADO("Estornado");

    /** Texto exibido nas telas. */
    private final String descricao;

    /**
     * Cria a constante com a descrição informada.
     *
     * @param descricao {@link #descricao}
     */
    StatusPagamento(String descricao) {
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
