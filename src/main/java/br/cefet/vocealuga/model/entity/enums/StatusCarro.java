package br.cefet.vocealuga.model.entity.enums;

/**
 * Situação operacional de um carro.
 */
public enum StatusCarro {

    /** Disponível. */
    DISPONIVEL("Disponível"),

    /** Reservado. */
    RESERVADO("Reservado"),

    /** Locado. */
    LOCADO("Locado"),

    /** Em transferência. */
    EM_TRANSFERENCIA("Em transferência"),

    /** Em manutenção. */
    EM_MANUTENCAO("Em manutenção"),

    /** Indisponível. */
    INDISPONIVEL("Indisponível"),

    /** Vendido. */
    VENDIDO("Vendido");

    /** Texto exibido nas telas. */
    private final String descricao;

    /**
     * Cria a constante com a descrição informada.
     *
     * @param descricao {@link #descricao}
     */
    StatusCarro(String descricao) {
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
