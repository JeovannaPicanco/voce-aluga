package br.cefet.vocealuga.model.entity.enums;

/**
 * Papel de um funcionário na operação da filial.
 */
public enum PapelFuncionario {

    /** Gerente. */
    GERENTE("Gerente"),

    /** Agente de locação. */
    AGENTE("Agente de locação");

    /** Texto exibido nas telas. */
    private final String descricao;

    /**
     * @param descricao texto exibido nas telas
     */
    PapelFuncionario(String descricao) {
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
