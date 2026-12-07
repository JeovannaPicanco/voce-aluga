package br.cefet.vocealuga.model.entity.enums;

/**
 * Natureza de uma movimentação de pontos de fidelidade.
 */
public enum TipoMovimentoPontos {

    /** Ganho. */
    GANHO("Ganho"),

    /** Resgate. */
    RESGATE("Resgate"),

    /** Expiração. */
    EXPIRACAO("Expiração"),

    /** Ajuste. */
    AJUSTE("Ajuste");

    /** Texto exibido nas telas. */
    private final String descricao;

    /**
     * Cria a constante com a descrição informada.
     *
     * @param descricao {@link #descricao}
     */
    TipoMovimentoPontos(String descricao) {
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
