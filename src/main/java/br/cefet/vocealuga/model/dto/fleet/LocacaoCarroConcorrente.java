package br.cefet.vocealuga.model.dto.fleet;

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
     * @return locação atendida pelo carro externo
     */
    public Long getLocacaoId() {
        return this.locacaoId;
    }

    /**
     * Define o valor de {@link #locacaoId}.
     *
     * @param locacaoId locação atendida pelo carro externo
     */
    public void setLocacaoId(Long locacaoId) {
        this.locacaoId = locacaoId;
    }

    /**
     * Obtém o valor de {@link #carroId}.
     *
     * @return veículo do concorrente cadastrado em carro
     */
    public Long getCarroId() {
        return this.carroId;
    }

    /**
     * Define o valor de {@link #carroId}.
     *
     * @param carroId veículo do concorrente cadastrado em carro
     */
    public void setCarroId(Long carroId) {
        this.carroId = carroId;
    }

    /**
     * Obtém o valor de {@link #locadoraExternaId}.
     *
     * @return empresa fornecedora
     */
    public Long getLocadoraExternaId() {
        return this.locadoraExternaId;
    }

    /**
     * Define o valor de {@link #locadoraExternaId}.
     *
     * @param locadoraExternaId empresa fornecedora
     */
    public void setLocadoraExternaId(Long locadoraExternaId) {
        this.locadoraExternaId = locadoraExternaId;
    }

    /**
     * Obtém o valor de {@link #gerenteId}.
     *
     * @return gerente que autorizou
     */
    public Long getGerenteId() {
        return this.gerenteId;
    }

    /**
     * Define o valor de {@link #gerenteId}.
     *
     * @param gerenteId gerente que autorizou
     */
    public void setGerenteId(Long gerenteId) {
        this.gerenteId = gerenteId;
    }

    /**
     * Obtém o valor de {@link #contratadaEm}.
     *
     * @return momento do acordo
     */
    public LocalDateTime getContratadaEm() {
        return this.contratadaEm;
    }

    /**
     * Define o valor de {@link #contratadaEm}.
     *
     * @param contratadaEm momento do acordo
     */
    public void setContratadaEm(LocalDateTime contratadaEm) {
        this.contratadaEm = contratadaEm;
    }

    /**
     * Obtém o valor de {@link #valor}.
     *
     * @return custo contratado
     */
    public BigDecimal getValor() {
        return this.valor;
    }

    /**
     * Define o valor de {@link #valor}.
     *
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
        return Objects.equals(this.id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public String toString() {
        return "LocacaoCarroConcorrente #" + this.id;
    }
}
