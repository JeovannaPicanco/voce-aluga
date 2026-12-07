package br.cefet.vocealuga.model.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Contratação excepcional de um carro de locadora externa.
 * <p>
 * TransferObject correspondente à tabela {@code locacao_carro_concorrente}.
 */
public class LocacaoCarroConcorrente {

    /** Identificador da linha. */
    private Long id;
    /** Locação atendida pelo carro externo. */
    private Long locacaoId;
    /** Veículo do concorrente cadastrado em carro. */
    private Long carroId;
    /** Empresa fornecedora. */
    private Long locadoraExternaId;
    /** Gerente que autorizou. */
    private Long gerenteId;
    /** Momento do acordo. */
    private LocalDateTime contratadaEm;
    /** Custo contratado. */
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
     * @return locação atendida pelo carro externo
     */
    public Long getLocacaoId() {
        return locacaoId;
    }

    /**
     * @param locacaoId locação atendida pelo carro externo
     */
    public void setLocacaoId(Long locacaoId) {
        this.locacaoId = locacaoId;
    }

    /**
     * @return veículo do concorrente cadastrado em carro
     */
    public Long getCarroId() {
        return carroId;
    }

    /**
     * @param carroId veículo do concorrente cadastrado em carro
     */
    public void setCarroId(Long carroId) {
        this.carroId = carroId;
    }

    /**
     * @return empresa fornecedora
     */
    public Long getLocadoraExternaId() {
        return locadoraExternaId;
    }

    /**
     * @param locadoraExternaId empresa fornecedora
     */
    public void setLocadoraExternaId(Long locadoraExternaId) {
        this.locadoraExternaId = locadoraExternaId;
    }

    /**
     * @return gerente que autorizou
     */
    public Long getGerenteId() {
        return gerenteId;
    }

    /**
     * @param gerenteId gerente que autorizou
     */
    public void setGerenteId(Long gerenteId) {
        this.gerenteId = gerenteId;
    }

    /**
     * @return momento do acordo
     */
    public LocalDateTime getContratadaEm() {
        return contratadaEm;
    }

    /**
     * @param contratadaEm momento do acordo
     */
    public void setContratadaEm(LocalDateTime contratadaEm) {
        this.contratadaEm = contratadaEm;
    }

    /**
     * @return custo contratado
     */
    public BigDecimal getValor() {
        return valor;
    }

    /**
     * @param valor custo contratado
     */
    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LocacaoCarroConcorrente outro)) {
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
        return "LocacaoCarroConcorrente #" + id;
    }
}
