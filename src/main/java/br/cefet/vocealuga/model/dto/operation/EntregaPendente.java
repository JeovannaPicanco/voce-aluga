package br.cefet.vocealuga.model.dto.operation;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Reserva alocada ou locação programada que aguarda a entrega do carro na filial.
 */
public class EntregaPendente {

    /** Reserva de origem, se houver. */
    private final Long reservaId;
    /** Locação programada, se já existir. */
    private final Long locacaoId;
    /** Cliente principal. */
    private final Long clienteId;
    /** Nome do cliente principal. */
    private final String cliente;
    /** Carro alocado, se houver. */
    private final Long carroId;
    /** Descrição do carro alocado, ou aviso de ausência. */
    private final String carro;
    /** Horário combinado de retirada. */
    private final LocalDateTime retiradaPrevista;
    /** Horário previsto de devolução. */
    private final LocalDateTime devolucaoPrevista;
    /** Valor estimado da locação. */
    private final BigDecimal valorEstimado;

    /**
     * Cria o objeto com os valores informados.
     *
     * @param reservaId {@link #reservaId}
     * @param locacaoId {@link #locacaoId}
     * @param clienteId {@link #clienteId}
     * @param cliente {@link #cliente}
     * @param carroId {@link #carroId}
     * @param carro {@link #carro}
     * @param retiradaPrevista {@link #retiradaPrevista}
     * @param devolucaoPrevista {@link #devolucaoPrevista}
     * @param valorEstimado {@link #valorEstimado}
     */
    public EntregaPendente(Long reservaId,
                           Long locacaoId,
                           Long clienteId,
                           String cliente,
                           Long carroId,
                           String carro,
                           LocalDateTime retiradaPrevista,
                           LocalDateTime devolucaoPrevista,
                           BigDecimal valorEstimado) {
        this.reservaId = reservaId;
        this.locacaoId = locacaoId;
        this.clienteId = clienteId;
        this.cliente = cliente;
        this.carroId = carroId;
        this.carro = carro;
        this.retiradaPrevista = retiradaPrevista;
        this.devolucaoPrevista = devolucaoPrevista;
        this.valorEstimado = valorEstimado;
    }

    /**
     * Obtém o valor de {@link #reservaId}.
     *
     * @return reserva de origem, se houver
     */
    public Long getReservaId() {
        return this.reservaId;
    }

    /**
     * Obtém o valor de {@link #locacaoId}.
     *
     * @return locação programada, se já existir
     */
    public Long getLocacaoId() {
        return this.locacaoId;
    }

    /**
     * Obtém o valor de {@link #clienteId}.
     *
     * @return cliente principal
     */
    public Long getClienteId() {
        return this.clienteId;
    }

    /**
     * Obtém o valor de {@link #cliente}.
     *
     * @return nome do cliente principal
     */
    public String getCliente() {
        return this.cliente;
    }

    /**
     * Obtém o valor de {@link #carroId}.
     *
     * @return carro alocado, se houver
     */
    public Long getCarroId() {
        return this.carroId;
    }

    /**
     * Obtém o valor de {@link #carro}.
     *
     * @return descrição do carro alocado, ou aviso de ausência
     */
    public String getCarro() {
        return this.carro;
    }

    /**
     * Obtém o valor de {@link #retiradaPrevista}.
     *
     * @return horário combinado de retirada
     */
    public LocalDateTime getRetiradaPrevista() {
        return this.retiradaPrevista;
    }

    /**
     * Obtém o valor de {@link #devolucaoPrevista}.
     *
     * @return horário previsto de devolução
     */
    public LocalDateTime getDevolucaoPrevista() {
        return this.devolucaoPrevista;
    }

    /**
     * Obtém o valor de {@link #valorEstimado}.
     *
     * @return valor estimado da locação
     */
    public BigDecimal getValorEstimado() {
        return this.valorEstimado;
    }

    /**
     * Obtém identificação curta exibida na lista, como "Reserva #3" ou "Locação #7".
     *
     * @return identificação curta exibida na lista, como "Reserva #3" ou "Locação #7"
     */
    public String origem() {
        if (this.reservaId != null) {
            return this.locacaoId == null ? "Reserva #" + this.reservaId : "Reserva #" + this.reservaId + " / Locação #" + this.locacaoId;
        }
        return "Locação imediata #" + this.locacaoId;
    }
}
