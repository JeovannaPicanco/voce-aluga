package br.cefet.vocealuga.model.entity.enums;

/**
 * Andamento de um serviço de manutenção.
 */
public enum StatusManutencao {

    /** Agendada. */
    AGENDADA("Agendada"),

    /** Em andamento. */
    EM_ANDAMENTO("Em andamento"),

    /** Concluída. */
    CONCLUIDA("Concluída"),

    /** Cancelada. */
    CANCELADA("Cancelada");

    /** Texto exibido nas telas. */
    private final String descricao;

    /**
     * Cria a constante com a descrição informada.
     *
     * @param descricao {@link #descricao}
     */
    StatusManutencao(String descricao) {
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
