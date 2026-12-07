package br.cefet.vocealuga.model.entity;

import br.cefet.vocealuga.model.entity.enums.TipoItemNotaFiscal;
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
     * @return nota que contém o item
     */
    public Long getNotaFiscalId() {
        return notaFiscalId;
    }

    /**
     * @param notaFiscalId nota que contém o item
     */
    public void setNotaFiscalId(Long notaFiscalId) {
        this.notaFiscalId = notaFiscalId;
    }

    /**
     * @return classificação de cobrança
     */
    public TipoItemNotaFiscal getTipo() {
        return tipo;
    }

    /**
     * @param tipo classificação de cobrança
     */
    public void setTipo(TipoItemNotaFiscal tipo) {
        this.tipo = tipo;
    }

    /**
     * @return descrição legível
     */
    public String getDescricao() {
        return descricao;
    }

    /**
     * @param descricao descrição legível
     */
    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    /**
     * @return valor cobrado
     */
    public BigDecimal getValor() {
        return valor;
    }

    /**
     * @param valor valor cobrado
     */
    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    /**
     * @return somente custo básico pode ser pago com pontos
     */
    public Boolean getElegivelPontos() {
        return elegivelPontos;
    }

    /**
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
        return Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "NotaFiscalItem #" + id;
    }
}
