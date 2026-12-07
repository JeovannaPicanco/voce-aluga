package br.cefet.vocealuga.model.entity;

import br.cefet.vocealuga.model.entity.enums.StatusPreAutorizacao;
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
     * @return identificador da linha
     */
    public Long getId() {
        return id;
    }

    /**
     * @param id identificador da linha
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * @return contrato garantido
     */
    public Long getContratoId() {
        return contratoId;
    }

    /**
     * @param contratoId contrato garantido
     */
    public void setContratoId(Long contratoId) {
        this.contratoId = contratoId;
    }

    /**
     * @return cartão utilizado na autorização
     */
    public Long getCartaoCreditoId() {
        return cartaoCreditoId;
    }

    /**
     * @param cartaoCreditoId cartão utilizado na autorização
     */
    public void setCartaoCreditoId(Long cartaoCreditoId) {
        this.cartaoCreditoId = cartaoCreditoId;
    }

    /**
     * @return valor reservado
     */
    public BigDecimal getValor() {
        return valor;
    }

    /**
     * @param valor valor reservado
     */
    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    /**
     * @return resultado da operação
     */
    public StatusPreAutorizacao getStatus() {
        return status;
    }

    /**
     * @param status resultado da operação
     */
    public void setStatus(StatusPreAutorizacao status) {
        this.status = status;
    }

    /**
     * @return momento do pedido
     */
    public LocalDateTime getSolicitadaEm() {
        return solicitadaEm;
    }

    /**
     * @param solicitadaEm momento do pedido
     */
    public void setSolicitadaEm(LocalDateTime solicitadaEm) {
        this.solicitadaEm = solicitadaEm;
    }

    /**
     * @return identificação no provedor
     */
    public String getCodigoReferencia() {
        return codigoReferencia;
    }

    /**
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
        return Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "PreAutorizacaoCredito #" + id;
    }
}
