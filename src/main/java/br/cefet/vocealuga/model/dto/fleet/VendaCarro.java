package br.cefet.vocealuga.model.dto.fleet;

import br.cefet.vocealuga.model.dto.admin.Filial;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Registro comercial da saída definitiva de um carro próprio.
 * <p>
 * TransferObject correspondente à tabela {@code venda_carro}.
 */
public class VendaCarro {

    /** Identificador da linha. */
    private Long id;
    /** Carro vendido. */
    private Long carroId;
    /** Filial proprietária na venda. */
    private Long filialId;
    /** Data da venda. */
    private LocalDate vendidoEm;
    /** Leitura no ato da venda. */
    private Integer quilometragem;
    /** Valor obtido. */
    private BigDecimal valor;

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
     * Obtém o valor de {@link #carroId}.
     *
     * @return carro vendido
     */
    public Long getCarroId() {
        return this.carroId;
    }

    /**
     * Define o valor de {@link #carroId}.
     *
     * @param carroId carro vendido
     */
    public void setCarroId(Long carroId) {
        this.carroId = carroId;
    }

    /**
     * Obtém o valor de {@link #filialId}.
     *
     * @return filial proprietária na venda
     */
    public Long getFilialId() {
        return this.filialId;
    }

    /**
     * Define o valor de {@link #filialId}.
     *
     * @param filialId filial proprietária na venda
     */
    public void setFilialId(Long filialId) {
        this.filialId = filialId;
    }

    /**
     * Obtém o valor de {@link #vendidoEm}.
     *
     * @return data da venda
     */
    public LocalDate getVendidoEm() {
        return this.vendidoEm;
    }

    /**
     * Define o valor de {@link #vendidoEm}.
     *
     * @param vendidoEm data da venda
     */
    public void setVendidoEm(LocalDate vendidoEm) {
        this.vendidoEm = vendidoEm;
    }

    /**
     * Obtém o valor de {@link #quilometragem}.
     *
     * @return leitura no ato da venda
     */
    public Integer getQuilometragem() {
        return this.quilometragem;
    }

    /**
     * Define o valor de {@link #quilometragem}.
     *
     * @param quilometragem leitura no ato da venda
     */
    public void setQuilometragem(Integer quilometragem) {
        this.quilometragem = quilometragem;
    }

    /**
     * Obtém o valor de {@link #valor}.
     *
     * @return valor obtido
     */
    public BigDecimal getValor() {
        return this.valor;
    }

    /**
     * Define o valor de {@link #valor}.
     *
     * @param valor valor obtido
     */
    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof VendaCarro outro)) {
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
        return "VendaCarro #" + this.id;
    }
}
