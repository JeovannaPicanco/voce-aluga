package br.cefet.vocealuga.model.dto.finance;

import br.cefet.vocealuga.model.dto.enums.TipoItemNotaFiscal;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Parcela discriminada da cobrança de uma nota fiscal.
 * <p>
 * TransferObject correspondente à tabela {@code nota_fiscal_item}.
 */
public class NotaFiscalItem {

    /** Identificador da linha. */
    private Long id;
    /** Nota que contém o item. */
    private Long notaFiscalId;
    /** Classificação de cobrança. */
    private TipoItemNotaFiscal tipo;
    /** Descrição legível. */
    private String descricao;
    /** Valor cobrado. */
    private BigDecimal valor;
    /** Somente custo básico pode ser pago com pontos. */
    private Boolean elegivelPontos;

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
     * @return nota que contém o item
     */
    public Long getNotaFiscalId() {
        return this.notaFiscalId;
    }

    /**
     * Define o valor de {@link #notaFiscalId}.
     *
     * @param notaFiscalId nota que contém o item
     */
    public void setNotaFiscalId(Long notaFiscalId) {
        this.notaFiscalId = notaFiscalId;
    }

    /**
     * Obtém o valor de {@link #tipo}.
     *
     * @return classificação de cobrança
     */
    public TipoItemNotaFiscal getTipo() {
        return this.tipo;
    }

    /**
     * Define o valor de {@link #tipo}.
     *
     * @param tipo classificação de cobrança
     */
    public void setTipo(TipoItemNotaFiscal tipo) {
        this.tipo = tipo;
    }

    /**
     * Obtém o valor de {@link #descricao}.
     *
     * @return descrição legível
     */
    public String getDescricao() {
        return this.descricao;
    }

    /**
     * Define o valor de {@link #descricao}.
     *
     * @param descricao descrição legível
     */
    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    /**
     * Obtém o valor de {@link #valor}.
     *
     * @return valor cobrado
     */
    public BigDecimal getValor() {
        return this.valor;
    }

    /**
     * Define o valor de {@link #valor}.
     *
     * @param valor valor cobrado
     */
    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    /**
     * Obtém o valor de {@link #elegivelPontos}.
     *
     * @return somente custo básico pode ser pago com pontos
     */
    public Boolean getElegivelPontos() {
        return this.elegivelPontos;
    }

    /**
     * Define o valor de {@link #elegivelPontos}.
     *
     * @param elegivelPontos somente custo básico pode ser pago com pontos
     */
    public void setElegivelPontos(Boolean elegivelPontos) {
        this.elegivelPontos = elegivelPontos;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof NotaFiscalItem outro)) {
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
        return "NotaFiscalItem #" + this.id;
    }
}
