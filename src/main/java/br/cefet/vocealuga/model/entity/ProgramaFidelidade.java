package br.cefet.vocealuga.model.entity;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Definição do programa gratuito de pontos.
 * <p>
 * TransferObject correspondente à tabela {@code programa_fidelidade}.
 */
public class ProgramaFidelidade {

    /** Identificador da linha. */
    private Long id;
    /** Nome do programa. */
    private String nome;
    /** Locações exigidas em um ano. */
    private Integer locacoesQualificacao;
    /** Taxa configurável de acúmulo. */
    private BigDecimal pontosPorReal;
    /** Programa vigente. */
    private Boolean ativo;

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
     * @return nome do programa
     */
    public String getNome() {
        return nome;
    }

    /**
     * @param nome nome do programa
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * @return locações exigidas em um ano
     */
    public Integer getLocacoesQualificacao() {
        return locacoesQualificacao;
    }

    /**
     * @param locacoesQualificacao locações exigidas em um ano
     */
    public void setLocacoesQualificacao(Integer locacoesQualificacao) {
        this.locacoesQualificacao = locacoesQualificacao;
    }

    /**
     * @return taxa configurável de acúmulo
     */
    public BigDecimal getPontosPorReal() {
        return pontosPorReal;
    }

    /**
     * @param pontosPorReal taxa configurável de acúmulo
     */
    public void setPontosPorReal(BigDecimal pontosPorReal) {
        this.pontosPorReal = pontosPorReal;
    }

    /**
     * @return programa vigente
     */
    public Boolean getAtivo() {
        return ativo;
    }

    /**
     * @param ativo programa vigente
     */
    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProgramaFidelidade outro)) {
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
        return nome;
    }
}
