package br.cefet.vocealuga.model.dao;

import java.util.function.Supplier;

/**
 * Delimita uma unidade de trabalho atômica sobre a fonte de dados.
 * <p>
 * Todas as operações de DAO executadas dentro da mesma transação são confirmadas
 * juntas ou desfeitas juntas, o que evita deixar reservas, locações, carros e
 * pagamentos em estado inconsistente quando uma operação falha no meio (RNF03).
 */
public interface Transacao {

    /**
     * Executa a operação dentro de uma transação.
     *
     * @param operacao trabalho a executar
     */
    void executar(Runnable operacao);

    /**
     * Executa a operação dentro de uma transação e devolve o resultado produzido.
     *
     * @param operacao trabalho a executar
     * @param <T>      tipo do resultado
     * @return resultado da operação
     */
    <T> T executarComResultado(Supplier<T> operacao);
}
