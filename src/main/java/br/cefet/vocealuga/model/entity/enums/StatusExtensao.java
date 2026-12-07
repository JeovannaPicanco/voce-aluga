package br.cefet.vocealuga.model.entity.enums;

/**
 * Resultado de um pedido de extensão de locação.
 */
public enum StatusExtensao {

    /** Pendente. */
    PENDENTE("Pendente"),

    /** Aprovada. */
    APROVADA("Aprovada"),

    /** Recusada. */
    RECUSADA("Recusada");

    /** Texto exibido nas telas. */
    private final String descricao;

    /**
     * Cria a constante com a descrição informada.
     *
     * @param descricao {@link #descricao}
     */
    StatusExtensao(String descricao) {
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
