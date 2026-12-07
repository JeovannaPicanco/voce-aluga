package br.cefet.vocealuga.model.entity;

import br.cefet.vocealuga.model.entity.enums.TipoVistoria;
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
     * @return locação vistoriada
     */
    public Long getLocacaoId() {
        return locacaoId;
    }

    /**
     * @param locacaoId locação vistoriada
     */
    public void setLocacaoId(Long locacaoId) {
        this.locacaoId = locacaoId;
    }

    /**
     * @return veículo inspecionado
     */
    public Long getCarroId() {
        return carroId;
    }

    /**
     * @param carroId veículo inspecionado
     */
    public void setCarroId(Long carroId) {
        this.carroId = carroId;
    }

    /**
     * @return agente responsável
     */
    public Long getFuncionarioId() {
        return funcionarioId;
    }

    /**
     * @param funcionarioId agente responsável
     */
    public void setFuncionarioId(Long funcionarioId) {
        this.funcionarioId = funcionarioId;
    }

    /**
     * @return momento da inspeção
     */
    public TipoVistoria getTipo() {
        return tipo;
    }

    /**
     * @param tipo momento da inspeção
     */
    public void setTipo(TipoVistoria tipo) {
        this.tipo = tipo;
    }

    /**
     * @return data e hora da inspeção
     */
    public LocalDateTime getRealizadaEm() {
        return realizadaEm;
    }

    /**
     * @param realizadaEm data e hora da inspeção
     */
    public void setRealizadaEm(LocalDateTime realizadaEm) {
        this.realizadaEm = realizadaEm;
    }

    /**
     * @return pneus, freios, luzes, limpeza, combustível e danos
     */
    public String getCondicoes() {
        return condicoes;
    }

    /**
     * @param condicoes pneus, freios, luzes, limpeza, combustível e danos
     */
    public void setCondicoes(String condicoes) {
        this.condicoes = condicoes;
    }

    /**
     * @return resultado da vistoria
     */
    public Boolean getAprovada() {
        return aprovada;
    }

    /**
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
        return Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "VistoriaCarro #" + id;
    }
}
