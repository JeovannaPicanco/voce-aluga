package br.cefet.vocealuga.model.entity.enums;

/**
 * Papel do motorista que assina a autorização da locação.
 */
public enum TipoAssinatura {

    /** Principal. */
    PRINCIPAL("Principal"),

    /** Adicional. */
    ADICIONAL("Adicional");

    /** Texto exibido nas telas. */
    private final String descricao;

    /**
     * Cria a constante com a descrição informada.
     *
     * @param descricao {@link #descricao}
     */
    TipoAssinatura(String descricao) {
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
