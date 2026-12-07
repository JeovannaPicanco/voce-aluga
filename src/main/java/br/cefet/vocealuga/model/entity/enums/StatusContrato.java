package br.cefet.vocealuga.model.entity.enums;

/**
 * Estado de um contrato de locação.
 */
public enum StatusContrato {

    /** Pendente. */
    PENDENTE("Pendente"),

    /** Assinado. */
    ASSINADO("Assinado"),

    /** Cancelado. */
    CANCELADO("Cancelado");

    /** Texto exibido nas telas. */
    private final String descricao;

    /**
     * Cria a constante com a descrição informada.
     *
     * @param descricao {@link #descricao}
     */
    StatusContrato(String descricao) {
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
