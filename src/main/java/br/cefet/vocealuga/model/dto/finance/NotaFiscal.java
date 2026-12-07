package br.cefet.vocealuga.model.dto.finance;

import br.cefet.vocealuga.model.dto.enums.StatusNotaFiscal;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Documento de cobrança consolidado para uma locação.
 * <p>
 * TransferObject correspondente à tabela {@code nota_fiscal}.
 */
public class NotaFiscal {

    /** Identificador da linha. */
    private Long id;
    /** Locação faturada. */
    private Long locacaoId;
    /** Identificação da nota. */
    private String numero;
    /** Momento da emissão. */
    private LocalDateTime emitidaEm;
    /** Soma dos itens da nota. */
    private BigDecimal valorTotal;
    /** Situação do documento. */
    private StatusNotaFiscal status;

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
     * Obtém o valor de {@link #locacaoId}.
     *
     * @return locação faturada
     */
    public Long getLocacaoId() {
        return this.locacaoId;
    }

    /**
     * Define o valor de {@link #locacaoId}.
     *
     * @param locacaoId locação faturada
     */
    public void setLocacaoId(Long locacaoId) {
        this.locacaoId = locacaoId;
    }

    /**
     * Obtém o valor de {@link #numero}.
     *
     * @return identificação da nota
     */
    public String getNumero() {
        return this.numero;
    }

    /**
     * Define o valor de {@link #numero}.
     *
     * @param numero identificação da nota
     */
    public void setNumero(String numero) {
        this.numero = numero;
    }

    /**
     * Obtém o valor de {@link #emitidaEm}.
     *
     * @return momento da emissão
     */
    public LocalDateTime getEmitidaEm() {
        return this.emitidaEm;
    }

    /**
     * Define o valor de {@link #emitidaEm}.
     *
     * @param emitidaEm momento da emissão
     */
    public void setEmitidaEm(LocalDateTime emitidaEm) {
        this.emitidaEm = emitidaEm;
    }

    /**
     * Obtém o valor de {@link #valorTotal}.
     *
     * @return soma dos itens da nota
     */
    public BigDecimal getValorTotal() {
        return this.valorTotal;
    }

    /**
     * Define o valor de {@link #valorTotal}.
     *
     * @param valorTotal soma dos itens da nota
     */
    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    /**
     * Obtém o valor de {@link #status}.
     *
     * @return situação do documento
     */
    public StatusNotaFiscal getStatus() {
        return this.status;
    }

    /**
     * Define o valor de {@link #status}.
     *
     * @param status situação do documento
     */
    public void setStatus(StatusNotaFiscal status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof NotaFiscal outro)) {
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
        return "NotaFiscal #" + this.id;
    }
}
