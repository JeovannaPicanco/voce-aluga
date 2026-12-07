package br.cefet.vocealuga.model.entity;

import br.cefet.vocealuga.model.entity.enums.StatusNotaFiscal;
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
     * @return locação faturada
     */
    public Long getLocacaoId() {
        return locacaoId;
    }

    /**
     * @param locacaoId locação faturada
     */
    public void setLocacaoId(Long locacaoId) {
        this.locacaoId = locacaoId;
    }

    /**
     * @return identificação da nota
     */
    public String getNumero() {
        return numero;
    }

    /**
     * @param numero identificação da nota
     */
    public void setNumero(String numero) {
        this.numero = numero;
    }

    /**
     * @return momento da emissão
     */
    public LocalDateTime getEmitidaEm() {
        return emitidaEm;
    }

    /**
     * @param emitidaEm momento da emissão
     */
    public void setEmitidaEm(LocalDateTime emitidaEm) {
        this.emitidaEm = emitidaEm;
    }

    /**
     * @return soma dos itens da nota
     */
    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    /**
     * @param valorTotal soma dos itens da nota
     */
    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    /**
     * @return situação do documento
     */
    public StatusNotaFiscal getStatus() {
        return status;
    }

    /**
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
        return Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "NotaFiscal #" + id;
    }
}
