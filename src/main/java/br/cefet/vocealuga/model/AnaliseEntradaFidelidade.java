package br.cefet.vocealuga.model;

/**
 * Resultado da análise de entrada de um cliente no programa de fidelidade.
 *
 * @param clienteId        cliente analisado
 * @param locacoesPagas    locações pagas pelo cliente nos últimos 12 meses
 * @param locacoesExigidas locações exigidas pelo programa para a qualificação
 * @param participa        {@code true} se o cliente já está registrado no programa
 */
public record AnaliseEntradaFidelidade(Long clienteId, int locacoesPagas, int locacoesExigidas, boolean participa) {

    /**
     * Verifica se o cliente tem locações pagas suficientes para entrar no programa.
     *
     * @return {@code true} se o cliente tem locações pagas suficientes para entrar no programa
     */
    public boolean atendeCriterio() {
        return this.locacoesPagas >= this.locacoesExigidas;
    }
}
