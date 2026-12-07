package br.cefet.vocealuga.model.dto.fleet;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Registro comercial da aquisição de um veículo próprio.
 * <p>
 * TransferObject correspondente à tabela {@code compra_carro}.
 */
public class CompraCarro {

    /** Identificador da linha. */
    private Long id;
    /** Carro comprado. */
    private Long carroId;
    /** Evento de entrada por compra. */
    private Long transferenciaCarroId;
    /** Data da aquisição. */
    private LocalDate compradoEm;
    /** Preço de aquisição. */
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
     * @return carro comprado
     */
    public Long getCarroId() {
        return this.carroId;
    }

    /**
     * Define o valor de {@link #carroId}.
     *
     * @param carroId carro comprado
     */
    public void setCarroId(Long carroId) {
        this.carroId = carroId;
    }

    /**
     * Obtém o valor de {@link #transferenciaCarroId}.
     *
     * @return evento de entrada por compra
     */
    public Long getTransferenciaCarroId() {
        return this.transferenciaCarroId;
    }

    /**
     * Define o valor de {@link #transferenciaCarroId}.
     *
     * @param transferenciaCarroId evento de entrada por compra
     */
    public void setTransferenciaCarroId(Long transferenciaCarroId) {
        this.transferenciaCarroId = transferenciaCarroId;
    }

    /**
     * Obtém o valor de {@link #compradoEm}.
     *
     * @return data da aquisição
     */
    public LocalDate getCompradoEm() {
        return this.compradoEm;
    }

    /**
     * Define o valor de {@link #compradoEm}.
     *
     * @param compradoEm data da aquisição
     */
    public void setCompradoEm(LocalDate compradoEm) {
        this.compradoEm = compradoEm;
    }

    /**
     * Obtém o valor de {@link #valor}.
     *
     * @return preço de aquisição
     */
    public BigDecimal getValor() {
        return this.valor;
    }

    /**
     * Define o valor de {@link #valor}.
     *
     * @param valor preço de aquisição
     */
    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CompraCarro outro)) {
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
        return "CompraCarro #" + this.id;
    }
}
