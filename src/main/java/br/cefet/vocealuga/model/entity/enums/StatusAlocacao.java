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
     * Cria a constante com a descrição informada.
     *
     * @param descricao {@link #descricao}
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
        return this.descricao;
    }

    @Override
    public String toString() {
        return this.descricao;
    }
}
