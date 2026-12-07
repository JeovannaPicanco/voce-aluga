package br.cefet.vocealuga.model.entity.enums;

/**
 * Estado operacional de uma locação.
 */
public enum StatusLocacao {

    /** Programada. */
    PROGRAMADA("Programada"),

    /** Em andamento. */
    EM_ANDAMENTO("Em andamento"),

    /** Encerrada. */
    ENCERRADA("Encerrada"),

    /** Cancelada. */
    CANCELADA("Cancelada");

    /** Texto exibido nas telas. */
    private final String descricao;

    /**
     * Cria a constante com a descrição informada.
     *
     * @param descricao {@link #descricao}
     */
    StatusLocacao(String descricao) {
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
