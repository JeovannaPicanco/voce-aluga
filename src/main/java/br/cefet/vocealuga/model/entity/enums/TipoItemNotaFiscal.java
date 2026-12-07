package br.cefet.vocealuga.model.entity.enums;

/**
 * Classificação de um item de cobrança da nota fiscal.
 */
public enum TipoItemNotaFiscal {

    /** Diárias. */
    DIARIA("Diárias"),

    /** Atraso. */
    ATRASO("Atraso"),

    /** Retorno fora de ponto. */
    RETORNO_FORA_PONTO("Retorno fora de ponto"),

    /** Combustível. */
    COMBUSTIVEL("Combustível"),

    /** Dano. */
    DANO("Dano"),

    /** Seguro. */
    SEGURO("Seguro"),

    /** Imposto. */
    IMPOSTO("Imposto"),

    /** Outro. */
    OUTRO("Outro");

    /** Texto exibido nas telas. */
    private final String descricao;

    /**
     * Cria a constante com a descrição informada.
     *
     * @param descricao {@link #descricao}
     */
    TipoItemNotaFiscal(String descricao) {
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
