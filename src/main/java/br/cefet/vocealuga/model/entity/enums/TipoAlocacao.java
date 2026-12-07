package br.cefet.vocealuga.model.entity.enums;

/**
 * Forma pela qual um carro foi escolhido para atender uma reserva.
 */
public enum TipoAlocacao {

    /** Normal. */
    NORMAL("Normal"),

    /** Upgrade. */
    UPGRADE("Upgrade"),

    /** Downgrade. */
    DOWNGRADE("Downgrade"),

    /** Outra filial. */
    OUTRA_FILIAL("Outra filial"),

    /** Exceção. */
    EXCECAO("Exceção");

    /** Texto exibido nas telas. */
    private final String descricao;

    /**
     * Cria a constante com a descrição informada.
     *
     * @param descricao {@link #descricao}
     */
    TipoAlocacao(String descricao) {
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
