package br.cefet.vocealuga.model.entity.enums;

/**
 * Natureza de um serviço de manutenção.
 */
public enum TipoManutencao {

    /** Revisão. */
    REVISAO("Revisão"),

    /** Conserto. */
    CONSERTO("Conserto");

    /** Texto exibido nas telas. */
    private final String descricao;

    /**
     * Cria a constante com a descrição informada.
     *
     * @param descricao {@link #descricao}
     */
    TipoManutencao(String descricao) {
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
