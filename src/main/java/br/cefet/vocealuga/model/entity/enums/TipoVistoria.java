package br.cefet.vocealuga.model.entity.enums;

/**
 * Momento em que a vistoria do carro é realizada.
 */
public enum TipoVistoria {

    /** Pré-entrega. */
    PRE_ENTREGA("Pré-entrega"),

    /** Devolução. */
    DEVOLUCAO("Devolução");

    /** Texto exibido nas telas. */
    private final String descricao;

    /**
     * Cria a constante com a descrição informada.
     *
     * @param descricao {@link #descricao}
     */
    TipoVistoria(String descricao) {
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
