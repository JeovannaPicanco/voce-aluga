package br.cefet.vocealuga.model.data.dao.mysql;

import br.cefet.vocealuga.model.data.dao.Transacao;
import br.cefet.vocealuga.model.data.factory.ConnectionFactory;
import java.util.function.Supplier;

/**
 * Transação JDBC baseada na conexão compartilhada da {@link ConnectionFactory}.
 * <p>
 * Chamadas aninhadas reaproveitam a transação externa: apenas a chamada mais
 * externa confirma ou desfaz as alterações.
 */
public class TransacaoMySQL implements Transacao {

    @Override
    public void executar(Runnable operacao) {
        this.executarComResultado(() -> {
            operacao.run();
            return null;
        });
    }

    @Override
    public <T> T executarComResultado(Supplier<T> operacao) {
        ConnectionFactory fabrica = ConnectionFactory.getInstancia();
        if (fabrica.emTransacao()) {
            return operacao.get();
        }
        fabrica.iniciarTransacao();
        try {
            T resultado = operacao.get();
            fabrica.confirmarTransacao();
            return resultado;
        } catch (RuntimeException e) {
            fabrica.desfazerTransacao();
            throw e;
        }
    }
}
