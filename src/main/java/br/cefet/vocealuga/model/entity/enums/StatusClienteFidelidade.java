package br.cefet.vocealuga.model.entity.enums;

/**
 * Situação de um cliente no programa de fidelidade.
 */
public enum StatusClienteFidelidade {

    /** Ativo. */
    ATIVO("Ativo"),

    /** Suspenso. */
    SUSPENSO("Suspenso"),

    /** Encerrado. */
    ENCERRADO("Encerrado");

    /** Texto exibido nas telas. */
    private final String descricao;

    /**
     * Cria a constante com a descrição informada.
     *
     * @param descricao {@link #descricao}
     */
    StatusClienteFidelidade(String descricao) {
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
