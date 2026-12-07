package br.cefet.vocealuga.model.dto.operation;

/**
 * Capacidade de um grupo de carros em uma filial em determinado dia.
 */
public class CapacidadeFilial {

    /** Quantidade alvo do grupo na filial; zero quando não há cota cadastrada. */
    private final int cota;
    /** Reservas não canceladas do grupo que ocupam o dia. */
    private final int reservas;
    /** Locações programadas ou em andamento de carros do grupo que ocupam o dia. */
    private final int locacoes;
    /** Vagas restantes, nunca negativa. */
    private final int disponivel;

    /**
     * Cria o objeto com os valores informados.
     *
     * @param cota {@link #cota}
     * @param reservas {@link #reservas}
     * @param locacoes {@link #locacoes}
     * @param disponivel {@link #disponivel}
     */
    public CapacidadeFilial(int cota, int reservas, int locacoes, int disponivel) {
        this.cota = cota;
        this.reservas = reservas;
        this.locacoes = locacoes;
        this.disponivel = disponivel;
    }

    /**
     * Obtém o valor de {@link #cota}.
     *
     * @return quantidade alvo do grupo na filial; zero quando não há cota cadastrada
     */
    public int getCota() {
        return this.cota;
    }

    /**
     * Obtém o valor de {@link #reservas}.
     *
     * @return reservas não canceladas do grupo que ocupam o dia
     */
    public int getReservas() {
        return this.reservas;
    }

    /**
     * Obtém o valor de {@link #locacoes}.
     *
     * @return locações programadas ou em andamento de carros do grupo que ocupam o dia
     */
    public int getLocacoes() {
        return this.locacoes;
    }

    /**
     * Obtém o valor de {@link #disponivel}.
     *
     * @return vagas restantes, nunca negativa
     */
    public int getDisponivel() {
        return this.disponivel;
    }

    /**
     * Verifica se ainda há vaga para uma nova reserva.
     *
     * @return {@code true} se ainda há vaga para uma nova reserva
     */
    public boolean temVaga() {
        return this.disponivel > 0;
    }
}
