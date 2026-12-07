package br.cefet.vocealuga.model.entity.enums;

/**
 * Resultado de uma pré-autorização de crédito no cartão garantidor.
 */
public enum StatusPreAutorizacao {

    /** Solicitada. */
    SOLICITADA("Solicitada"),

    /** Autorizada. */
    AUTORIZADA("Autorizada"),

    /** Negada. */
    NEGADA("Negada"),

    /** Cancelada. */
    CANCELADA("Cancelada"),

    /** Capturada. */
    CAPTURADA("Capturada");

    /** Texto exibido nas telas. */
    private final String descricao;

    /**
     * Cria a constante com a descrição informada.
     *
     * @param descricao {@link #descricao}
     */
    StatusPreAutorizacao(String descricao) {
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
