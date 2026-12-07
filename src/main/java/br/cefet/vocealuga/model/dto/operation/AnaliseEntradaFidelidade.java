package br.cefet.vocealuga.model.dto.operation;

/**
 * Resultado da análise de entrada de um cliente no programa de fidelidade.
 */
public class AnaliseEntradaFidelidade {

    /** Cliente analisado. */
    private final Long clienteId;
    /** Locações pagas pelo cliente nos últimos 12 meses. */
    private final int locacoesPagas;
    /** Locações exigidas pelo programa para a qualificação. */
    private final int locacoesExigidas;
    /** {@code true} se o cliente já está registrado no programa. */
    private final boolean participa;

    /**
     * Cria o objeto com os valores informados.
     *
     * @param clienteId {@link #clienteId}
     * @param locacoesPagas {@link #locacoesPagas}
     * @param locacoesExigidas {@link #locacoesExigidas}
     * @param participa {@link #participa}
     */
    public AnaliseEntradaFidelidade(Long clienteId, int locacoesPagas, int locacoesExigidas, boolean participa) {
        this.clienteId = clienteId;
        this.locacoesPagas = locacoesPagas;
        this.locacoesExigidas = locacoesExigidas;
        this.participa = participa;
    }

    /**
     * Obtém o valor de {@link #clienteId}.
     *
     * @return cliente analisado
     */
    public Long getClienteId() {
        return this.clienteId;
    }

    /**
     * Obtém o valor de {@link #locacoesPagas}.
     *
     * @return locações pagas pelo cliente nos últimos 12 meses
     */
    public int getLocacoesPagas() {
        return this.locacoesPagas;
    }

    /**
     * Obtém o valor de {@link #locacoesExigidas}.
     *
     * @return locações exigidas pelo programa para a qualificação
     */
    public int getLocacoesExigidas() {
        return this.locacoesExigidas;
    }

    /**
     * Obtém o valor de {@link #participa}.
     *
     * @return {@code true} se o cliente já está registrado no programa
     */
    public boolean isParticipa() {
        return this.participa;
    }

    /**
     * Verifica se o cliente tem locações pagas suficientes para entrar no programa.
     *
     * @return {@code true} se o cliente tem locações pagas suficientes para entrar no programa
     */
    public boolean atendeCriterio() {
        return this.locacoesPagas >= this.locacoesExigidas;
    }
}
