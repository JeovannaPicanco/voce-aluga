package br.cefet.vocealuga.model.entity;

import br.cefet.vocealuga.model.entity.enums.FormaPagamento;
import br.cefet.vocealuga.model.entity.enums.StatusPagamento;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Operação financeira que aponta diretamente para a nota fiscal.
 * <p>
 * TransferObject correspondente à tabela {@code pagamento}.
 */
public class Pagamento {

    /** Identificador da linha. */
    private Long id;
    /** Nota quitada. */
    private Long notaFiscalId;
    /** Pagador. */
    private Long clienteId;
    /** Cartão usado, se pagamento por cartão. */
    private Long cartaoCreditoId;
    /** Meio de pagamento. */
    private FormaPagamento forma;
    /** Valor pago. */
    private BigDecimal valor;
    /** Data e hora do pagamento. */
    private LocalDateTime pagoEm;
    /** Resultado financeiro. */
    private StatusPagamento status;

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
     * @return nota quitada
     */
    public Long getNotaFiscalId() {
        return notaFiscalId;
    }

    /**
     * @param notaFiscalId nota quitada
     */
    public void setNotaFiscalId(Long notaFiscalId) {
        this.notaFiscalId = notaFiscalId;
    }

    /**
     * @return pagador
     */
    public Long getClienteId() {
        return clienteId;
    }

    /**
     * @param clienteId pagador
     */
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    /**
     * @return cartão usado, se pagamento por cartão
     */
    public Long getCartaoCreditoId() {
        return cartaoCreditoId;
    }

    /**
     * @param cartaoCreditoId cartão usado, se pagamento por cartão
     */
    public void setCartaoCreditoId(Long cartaoCreditoId) {
        this.cartaoCreditoId = cartaoCreditoId;
    }

    /**
     * @return meio de pagamento
     */
    public FormaPagamento getForma() {
        return forma;
    }

    /**
     * @param forma meio de pagamento
     */
    public void setForma(FormaPagamento forma) {
        this.forma = forma;
    }

    /**
     * @return valor pago
     */
    public BigDecimal getValor() {
        return valor;
    }

    /**
     * @param valor valor pago
     */
    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    /**
     * @return data e hora do pagamento
     */
    public LocalDateTime getPagoEm() {
        return pagoEm;
    }

    /**
     * @param pagoEm data e hora do pagamento
     */
    public void setPagoEm(LocalDateTime pagoEm) {
        this.pagoEm = pagoEm;
    }

    /**
     * @return resultado financeiro
     */
    public StatusPagamento getStatus() {
        return status;
    }

    /**
     * @param status resultado financeiro
     */
    public void setStatus(StatusPagamento status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Pagamento outro)) {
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
        return "Pagamento #" + id;
    }
}
