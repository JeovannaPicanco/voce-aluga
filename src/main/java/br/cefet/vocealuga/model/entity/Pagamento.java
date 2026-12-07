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
     * Obtém o valor de {@link #notaFiscalId}.
     *
     * @return nota quitada
     */
    public Long getNotaFiscalId() {
        return this.notaFiscalId;
    }

    /**
     * Define o valor de {@link #notaFiscalId}.
     *
     * @param notaFiscalId nota quitada
     */
    public void setNotaFiscalId(Long notaFiscalId) {
        this.notaFiscalId = notaFiscalId;
    }

    /**
     * Obtém o valor de {@link #clienteId}.
     *
     * @return pagador
     */
    public Long getClienteId() {
        return this.clienteId;
    }

    /**
     * Define o valor de {@link #clienteId}.
     *
     * @param clienteId pagador
     */
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    /**
     * Obtém o valor de {@link #cartaoCreditoId}.
     *
     * @return cartão usado, se pagamento por cartão
     */
    public Long getCartaoCreditoId() {
        return this.cartaoCreditoId;
    }

    /**
     * Define o valor de {@link #cartaoCreditoId}.
     *
     * @param cartaoCreditoId cartão usado, se pagamento por cartão
     */
    public void setCartaoCreditoId(Long cartaoCreditoId) {
        this.cartaoCreditoId = cartaoCreditoId;
    }

    /**
     * Obtém o valor de {@link #forma}.
     *
     * @return meio de pagamento
     */
    public FormaPagamento getForma() {
        return this.forma;
    }

    /**
     * Define o valor de {@link #forma}.
     *
     * @param forma meio de pagamento
     */
    public void setForma(FormaPagamento forma) {
        this.forma = forma;
    }

    /**
     * Obtém o valor de {@link #valor}.
     *
     * @return valor pago
     */
    public BigDecimal getValor() {
        return this.valor;
    }

    /**
     * Define o valor de {@link #valor}.
     *
     * @param valor valor pago
     */
    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    /**
     * Obtém o valor de {@link #pagoEm}.
     *
     * @return data e hora do pagamento
     */
    public LocalDateTime getPagoEm() {
        return this.pagoEm;
    }

    /**
     * Define o valor de {@link #pagoEm}.
     *
     * @param pagoEm data e hora do pagamento
     */
    public void setPagoEm(LocalDateTime pagoEm) {
        this.pagoEm = pagoEm;
    }

    /**
     * Obtém o valor de {@link #status}.
     *
     * @return resultado financeiro
     */
    public StatusPagamento getStatus() {
        return this.status;
    }

    /**
     * Define o valor de {@link #status}.
     *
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
        return Objects.equals(this.id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public String toString() {
        return "Pagamento #" + this.id;
    }
}
