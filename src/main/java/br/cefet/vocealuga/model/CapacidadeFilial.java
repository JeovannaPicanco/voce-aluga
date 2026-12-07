package br.cefet.vocealuga.model;

/**
 * Capacidade de um grupo de carros em uma filial em determinado dia.
 *
 * @param cota       quantidade alvo do grupo na filial; zero quando não há cota cadastrada
 * @param reservas   reservas não canceladas do grupo que ocupam o dia
 * @param locacoes   locações programadas ou em andamento de carros do grupo que ocupam o dia
 * @param disponivel vagas restantes, nunca negativa
 */
public record CapacidadeFilial(int cota, int reservas, int locacoes, int disponivel) {

    /**
     * Verifica se ainda há vaga para uma nova reserva.
     *
     * @return {@code true} se ainda há vaga para uma nova reserva
     */
    public boolean temVaga() {
        return this.disponivel > 0;
    }
}
