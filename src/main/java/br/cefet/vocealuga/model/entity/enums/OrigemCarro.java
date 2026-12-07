package br.cefet.vocealuga.model.entity.enums;

/**
 * Origem de um carro conhecido pelo sistema.
 */
public enum OrigemCarro {

    /** Próprio. */
    PROPRIO("Próprio"),

    /** Concorrente. */
    CONCORRENTE("Concorrente");

    /** Texto exibido nas telas. */
    private final String descricao;

    /**
     * @param descricao texto exibido nas telas
     */
    OrigemCarro(String descricao) {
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
