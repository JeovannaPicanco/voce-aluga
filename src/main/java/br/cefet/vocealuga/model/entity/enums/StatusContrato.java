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
     * @param descricao texto exibido nas telas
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
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
