package br.cefet.vocealuga.model.entity.enums;

/**
 * Andamento de uma solicitação de carros feita por uma filial.
 */
public enum StatusSolicitacaoCarro {

    /** Aberta. */
    ABERTA("Aberta"),

    /** Parcial. */
    PARCIAL("Parcial"),

    /** Atendida. */
    ATENDIDA("Atendida"),

    /** Cancelada. */
    CANCELADA("Cancelada");

    /** Texto exibido nas telas. */
    private final String descricao;

    /**
     * Cria a constante com a descrição informada.
     *
     * @param descricao {@link #descricao}
     */
    StatusSolicitacaoCarro(String descricao) {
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
