package br.cefet.vocealuga.model.entity.enums;

/**
 * Estados do ciclo de vida de uma reserva.
 */
public enum StatusReserva {

    /** Pendente. */
    PENDENTE("Pendente"),

    /** Confirmada. */
    CONFIRMADA("Confirmada"),

    /** Alocada. */
    ALOCADA("Alocada"),

    /** Atendida. */
    ATENDIDA("Atendida"),

    /** Cancelada. */
    CANCELADA("Cancelada"),

    /** Não compareceu. */
    NAO_COMPARECEU("Não compareceu");

    /** Texto exibido nas telas. */
    private final String descricao;

    /**
     * Cria a constante com a descrição informada.
     *
     * @param descricao {@link #descricao}
     */
    StatusReserva(String descricao) {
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
