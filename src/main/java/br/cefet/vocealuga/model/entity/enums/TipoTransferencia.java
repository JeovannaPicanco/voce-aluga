package br.cefet.vocealuga.model.entity.enums;

/**
 * Razão de uma mudança de propriedade de carro.
 */
public enum TipoTransferencia {

    /** Entre filiais. */
    ENTRE_FILIAIS("Entre filiais"),

    /** Devolução em outra filial. */
    DEVOLUCAO_OUTRA_FILIAL("Devolução em outra filial"),

    /** Compra. */
    COMPRA("Compra");

    /** Texto exibido nas telas. */
    private final String descricao;

    /**
     * @param descricao texto exibido nas telas
     */
    TipoTransferencia(String descricao) {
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
