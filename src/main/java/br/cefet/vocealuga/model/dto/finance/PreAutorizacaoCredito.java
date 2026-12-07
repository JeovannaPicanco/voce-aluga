package br.cefet.vocealuga.model.dto.finance;

import br.cefet.vocealuga.model.dto.enums.StatusPreAutorizacao;
import br.cefet.vocealuga.model.dto.rental.Contrato;
import br.cefet.vocealuga.model.dto.rental.Reserva;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Reserva de crédito efetuada antes de liberar o carro.
 * <p>
 * TransferObject correspondente à tabela {@code pre_autorizacao_credito}.
 */
public class PreAutorizacaoCredito {

    /** Identificador da linha. */
    private Long id;
    /** Contrato garantido. */
    private Long contratoId;
    /** Cartão utilizado na autorização. */
    private Long cartaoCreditoId;
    /** Valor reservado. */
    private BigDecimal valor;
    /** Resultado da operação. */
    private StatusPreAutorizacao status;
    /** Momento do pedido. */
    private LocalDateTime solicitadaEm;
    /** Identificação no provedor. */
    private String codigoReferencia;

    /**
     * Obtém o valor de {@link #id}.
     *
     * @return identificador da linha
     */
    public Long getId() {
        return this.id;
    }

    /**
     * Define o valor de {@link #id}.
     *
     * @param id identificador da linha
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Obtém o valor de {@link #contratoId}.
     *
     * @return contrato garantido
     */
    public Long getContratoId() {
        return this.contratoId;
    }

    /**
     * Define o valor de {@link #contratoId}.
     *
     * @param contratoId contrato garantido
     */
    public void setContratoId(Long contratoId) {
        this.contratoId = contratoId;
    }

    /**
     * Obtém o valor de {@link #cartaoCreditoId}.
     *
     * @return cartão utilizado na autorização
     */
    public Long getCartaoCreditoId() {
        return this.cartaoCreditoId;
    }

    /**
     * Define o valor de {@link #cartaoCreditoId}.
     *
     * @param cartaoCreditoId cartão utilizado na autorização
     */
    public void setCartaoCreditoId(Long cartaoCreditoId) {
        this.cartaoCreditoId = cartaoCreditoId;
    }

    /**
     * Obtém o valor de {@link #valor}.
     *
     * @return valor reservado
     */
    public BigDecimal getValor() {
        return this.valor;
    }

    /**
     * Define o valor de {@link #valor}.
     *
     * @param valor valor reservado
     */
    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    /**
     * Obtém o valor de {@link #status}.
     *
     * @return resultado da operação
     */
    public StatusPreAutorizacao getStatus() {
        return this.status;
    }

    /**
     * Define o valor de {@link #status}.
     *
     * @param status resultado da operação
     */
    public void setStatus(StatusPreAutorizacao status) {
        this.status = status;
    }

    /**
     * Obtém o valor de {@link #solicitadaEm}.
     *
     * @return momento do pedido
     */
    public LocalDateTime getSolicitadaEm() {
        return this.solicitadaEm;
    }

    /**
     * Define o valor de {@link #solicitadaEm}.
     *
     * @param solicitadaEm momento do pedido
     */
    public void setSolicitadaEm(LocalDateTime solicitadaEm) {
        this.solicitadaEm = solicitadaEm;
    }

    /**
     * Obtém o valor de {@link #codigoReferencia}.
     *
     * @return identificação no provedor
     */
    public String getCodigoReferencia() {
        return this.codigoReferencia;
    }

    /**
     * Define o valor de {@link #codigoReferencia}.
     *
     * @param codigoReferencia identificação no provedor
     */
    public void setCodigoReferencia(String codigoReferencia) {
        this.codigoReferencia = codigoReferencia;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PreAutorizacaoCredito outro)) {
            return false;
        }
        return Objects.equals(this.id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public String toString() {
        return "PreAutorizacaoCredito #" + this.id;
    }
}
