package br.cefet.vocealuga.model.entity;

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
     * @return carro comprado
     */
    public Long getCarroId() {
        return carroId;
    }

    /**
     * @param carroId carro comprado
     */
    public void setCarroId(Long carroId) {
        this.carroId = carroId;
    }

    /**
     * @return evento de entrada por compra
     */
    public Long getTransferenciaCarroId() {
        return transferenciaCarroId;
    }

    /**
     * @param transferenciaCarroId evento de entrada por compra
     */
    public void setTransferenciaCarroId(Long transferenciaCarroId) {
        this.transferenciaCarroId = transferenciaCarroId;
    }

    /**
     * @return data da aquisição
     */
    public LocalDate getCompradoEm() {
        return compradoEm;
    }

    /**
     * @param compradoEm data da aquisição
     */
    public void setCompradoEm(LocalDate compradoEm) {
        this.compradoEm = compradoEm;
    }

    /**
     * @return preço de aquisição
     */
    public BigDecimal getValor() {
        return valor;
    }

    /**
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
        return Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "CompraCarro #" + id;
    }
}
