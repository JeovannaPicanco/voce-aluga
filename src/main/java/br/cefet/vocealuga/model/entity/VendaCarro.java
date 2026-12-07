package br.cefet.vocealuga.model.entity;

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
     * @return carro vendido
     */
    public Long getCarroId() {
        return carroId;
    }

    /**
     * @param carroId carro vendido
     */
    public void setCarroId(Long carroId) {
        this.carroId = carroId;
    }

    /**
     * @return filial proprietária na venda
     */
    public Long getFilialId() {
        return filialId;
    }

    /**
     * @param filialId filial proprietária na venda
     */
    public void setFilialId(Long filialId) {
        this.filialId = filialId;
    }

    /**
     * @return data da venda
     */
    public LocalDate getVendidoEm() {
        return vendidoEm;
    }

    /**
     * @param vendidoEm data da venda
     */
    public void setVendidoEm(LocalDate vendidoEm) {
        this.vendidoEm = vendidoEm;
    }

    /**
     * @return leitura no ato da venda
     */
    public Integer getQuilometragem() {
        return quilometragem;
    }

    /**
     * @param quilometragem leitura no ato da venda
     */
    public void setQuilometragem(Integer quilometragem) {
        this.quilometragem = quilometragem;
    }

    /**
     * @return valor obtido
     */
    public BigDecimal getValor() {
        return valor;
    }

    /**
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
        return Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "VendaCarro #" + id;
    }
}
