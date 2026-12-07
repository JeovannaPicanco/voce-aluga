package br.cefet.vocealuga.model.dto.rental;

import br.cefet.vocealuga.model.dto.enums.TipoVistoria;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Inspeção do carro na entrega ou devolução, com registro de condição e danos.
 * <p>
 * TransferObject correspondente à tabela {@code vistoria_carro}.
 */
public class VistoriaCarro {

    /** Identificador da linha. */
    private Long id;
    /** Locação vistoriada. */
    private Long locacaoId;
    /** Veículo inspecionado. */
    private Long carroId;
    /** Agente responsável. */
    private Long funcionarioId;
    /** Momento da inspeção. */
    private TipoVistoria tipo;
    /** Data e hora da inspeção. */
    private LocalDateTime realizadaEm;
    /** Pneus, freios, luzes, limpeza, combustível e danos. */
    private String condicoes;
    /** Resultado da vistoria. */
    private Boolean aprovada;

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
     * @return locação vistoriada
     */
    public Long getLocacaoId() {
        return this.locacaoId;
    }

    /**
     * Define o valor de {@link #locacaoId}.
     *
     * @param locacaoId locação vistoriada
     */
    public void setLocacaoId(Long locacaoId) {
        this.locacaoId = locacaoId;
    }

    /**
     * Obtém o valor de {@link #carroId}.
     *
     * @return veículo inspecionado
     */
    public Long getCarroId() {
        return this.carroId;
    }

    /**
     * Define o valor de {@link #carroId}.
     *
     * @param carroId veículo inspecionado
     */
    public void setCarroId(Long carroId) {
        this.carroId = carroId;
    }

    /**
     * Obtém o valor de {@link #funcionarioId}.
     *
     * @return agente responsável
     */
    public Long getFuncionarioId() {
        return this.funcionarioId;
    }

    /**
     * Define o valor de {@link #funcionarioId}.
     *
     * @param funcionarioId agente responsável
     */
    public void setFuncionarioId(Long funcionarioId) {
        this.funcionarioId = funcionarioId;
    }

    /**
     * Obtém o valor de {@link #tipo}.
     *
     * @return momento da inspeção
     */
    public TipoVistoria getTipo() {
        return this.tipo;
    }

    /**
     * Define o valor de {@link #tipo}.
     *
     * @param tipo momento da inspeção
     */
    public void setTipo(TipoVistoria tipo) {
        this.tipo = tipo;
    }

    /**
     * Obtém o valor de {@link #realizadaEm}.
     *
     * @return data e hora da inspeção
     */
    public LocalDateTime getRealizadaEm() {
        return this.realizadaEm;
    }

    /**
     * Define o valor de {@link #realizadaEm}.
     *
     * @param realizadaEm data e hora da inspeção
     */
    public void setRealizadaEm(LocalDateTime realizadaEm) {
        this.realizadaEm = realizadaEm;
    }

    /**
     * Obtém o valor de {@link #condicoes}.
     *
     * @return pneus, freios, luzes, limpeza, combustível e danos
     */
    public String getCondicoes() {
        return this.condicoes;
    }

    /**
     * Define o valor de {@link #condicoes}.
     *
     * @param condicoes pneus, freios, luzes, limpeza, combustível e danos
     */
    public void setCondicoes(String condicoes) {
        this.condicoes = condicoes;
    }

    /**
     * Obtém o valor de {@link #aprovada}.
     *
     * @return resultado da vistoria
     */
    public Boolean getAprovada() {
        return this.aprovada;
    }

    /**
     * Define o valor de {@link #aprovada}.
     *
     * @param aprovada resultado da vistoria
     */
    public void setAprovada(Boolean aprovada) {
        this.aprovada = aprovada;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof VistoriaCarro outro)) {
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
        return "VistoriaCarro #" + this.id;
    }
}
