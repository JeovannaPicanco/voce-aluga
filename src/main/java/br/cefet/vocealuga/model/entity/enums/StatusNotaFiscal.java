package br.cefet.vocealuga.model.entity.enums;

/**
 * Situação de uma nota fiscal.
 */
public enum StatusNotaFiscal {

    /** Rascunho. */
    RASCUNHO("Rascunho"),

    /** Emitida. */
    EMITIDA("Emitida"),

    /** Cancelada. */
    CANCELADA("Cancelada");

    /** Texto exibido nas telas. */
    private final String descricao;

    /**
     * Cria a constante com a descrição informada.
     *
     * @param descricao {@link #descricao}
     */
    StatusNotaFiscal(String descricao) {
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
