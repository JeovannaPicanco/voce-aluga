package br.cefet.vocealuga.model.dto.finance;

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
     * Obtém o valor de {@link #nome}.
     *
     * @return nome do programa
     */
    public String getNome() {
        return this.nome;
    }

    /**
     * Define o valor de {@link #nome}.
     *
     * @param nome nome do programa
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * Obtém o valor de {@link #locacoesQualificacao}.
     *
     * @return locações exigidas em um ano
     */
    public Integer getLocacoesQualificacao() {
        return this.locacoesQualificacao;
    }

    /**
     * Define o valor de {@link #locacoesQualificacao}.
     *
     * @param locacoesQualificacao locações exigidas em um ano
     */
    public void setLocacoesQualificacao(Integer locacoesQualificacao) {
        this.locacoesQualificacao = locacoesQualificacao;
    }

    /**
     * Obtém o valor de {@link #pontosPorReal}.
     *
     * @return taxa configurável de acúmulo
     */
    public BigDecimal getPontosPorReal() {
        return this.pontosPorReal;
    }

    /**
     * Define o valor de {@link #pontosPorReal}.
     *
     * @param pontosPorReal taxa configurável de acúmulo
     */
    public void setPontosPorReal(BigDecimal pontosPorReal) {
        this.pontosPorReal = pontosPorReal;
    }

    /**
     * Obtém o valor de {@link #ativo}.
     *
     * @return programa vigente
     */
    public Boolean getAtivo() {
        return this.ativo;
    }

    /**
     * Define o valor de {@link #ativo}.
     *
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
        return Objects.equals(this.id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public String toString() {
        return this.nome;
    }
}
