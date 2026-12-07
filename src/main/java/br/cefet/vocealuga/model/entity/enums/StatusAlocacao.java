package br.cefet.vocealuga.model.entity.enums;

/**
 * Estado de uma escolha de carro para uma reserva.
 */
public enum StatusAlocacao {

    /** Ativa. */
    ATIVA("Ativa"),

    /** Substituída. */
    SUBSTITUIDA("Substituída"),

    /** Cancelada. */
    CANCELADA("Cancelada");

    /** Texto exibido nas telas. */
    private final String descricao;

    /**
     * @param descricao texto exibido nas telas
     */
    StatusAlocacao(String descricao) {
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
