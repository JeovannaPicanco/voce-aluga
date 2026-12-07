package br.cefet.vocealuga.model.dto.operation;

import java.time.LocalDateTime;

/**
 * Dados informados pelo agente para registrar uma locação imediata, sem reserva.
 * <p>
 * A retirada é sempre o momento do registro e a devolução prevista é na filial de retirada;
 * o cliente escolhe onde devolver só na devolução.
 */
public class DadosLocacaoImediata {

    /** Cliente que será o motorista principal. */
    private final Long clienteId;
    /** Filial da retirada; nulo usa a filial do agente. */
    private final Long filialRetiradaId;
    /** Grupo requisitado. */
    private final Long grupoCarroId;
    /** Data e hora previstas para a devolução. */
    private final LocalDateTime devolucaoPrevista;
    /** Cartão do cliente que garante a locação. */
    private final Long cartaoGarantidorId;

    /**
     * Cria o objeto com os valores informados.
     *
     * @param clienteId {@link #clienteId}
     * @param filialRetiradaId {@link #filialRetiradaId}
     * @param grupoCarroId {@link #grupoCarroId}
     * @param devolucaoPrevista {@link #devolucaoPrevista}
     * @param cartaoGarantidorId {@link #cartaoGarantidorId}
     */
    public DadosLocacaoImediata(Long clienteId,
                                Long filialRetiradaId,
                                Long grupoCarroId,
                                LocalDateTime devolucaoPrevista,
                                Long cartaoGarantidorId) {
        this.clienteId = clienteId;
        this.filialRetiradaId = filialRetiradaId;
        this.grupoCarroId = grupoCarroId;
        this.devolucaoPrevista = devolucaoPrevista;
        this.cartaoGarantidorId = cartaoGarantidorId;
    }

    /**
     * Obtém o valor de {@link #clienteId}.
     *
     * @return cliente que será o motorista principal
     */
    public Long getClienteId() {
        return this.clienteId;
    }

    /**
     * Obtém o valor de {@link #filialRetiradaId}.
     *
     * @return filial da retirada; nulo usa a filial do agente
     */
    public Long getFilialRetiradaId() {
        return this.filialRetiradaId;
    }

    /**
     * Obtém o valor de {@link #grupoCarroId}.
     *
     * @return grupo requisitado
     */
    public Long getGrupoCarroId() {
        return this.grupoCarroId;
    }

    /**
     * Obtém o valor de {@link #devolucaoPrevista}.
     *
     * @return data e hora previstas para a devolução
     */
    public LocalDateTime getDevolucaoPrevista() {
        return this.devolucaoPrevista;
    }

    /**
     * Obtém o valor de {@link #cartaoGarantidorId}.
     *
     * @return cartão do cliente que garante a locação
     */
    public Long getCartaoGarantidorId() {
        return this.cartaoGarantidorId;
    }
}
