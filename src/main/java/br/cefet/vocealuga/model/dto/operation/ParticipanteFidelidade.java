package br.cefet.vocealuga.model.dto.operation;

import br.cefet.vocealuga.model.dto.customer.Cliente;
import br.cefet.vocealuga.model.dto.finance.ClienteFidelidade;

/**
 * Participante do programa de fidelidade com o saldo de pontos válidos.
 */
public class ParticipanteFidelidade {

    /** Registro do cliente no programa. */
    private final ClienteFidelidade participacao;
    /** Dados cadastrais do cliente. */
    private final Cliente cliente;
    /** Pontos válidos disponíveis para resgate. */
    private final int saldo;

    /**
     * Cria o objeto com os valores informados.
     *
     * @param participacao {@link #participacao}
     * @param cliente {@link #cliente}
     * @param saldo {@link #saldo}
     */
    public ParticipanteFidelidade(ClienteFidelidade participacao, Cliente cliente, int saldo) {
        this.participacao = participacao;
        this.cliente = cliente;
        this.saldo = saldo;
    }

    /**
     * Obtém o valor de {@link #participacao}.
     *
     * @return registro do cliente no programa
     */
    public ClienteFidelidade getParticipacao() {
        return this.participacao;
    }

    /**
     * Obtém o valor de {@link #cliente}.
     *
     * @return dados cadastrais do cliente
     */
    public Cliente getCliente() {
        return this.cliente;
    }

    /**
     * Obtém o valor de {@link #saldo}.
     *
     * @return pontos válidos disponíveis para resgate
     */
    public int getSaldo() {
        return this.saldo;
    }
}
