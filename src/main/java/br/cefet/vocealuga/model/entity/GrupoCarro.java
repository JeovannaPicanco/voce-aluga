package br.cefet.vocealuga.model.entity;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Categoria comercial usada para reservas, tarifa e upgrades.
 * <p>
 * TransferObject correspondente à tabela {@code grupo_carro}.
 */
public class GrupoCarro {

    /** Identificador da linha. */
    private Long id;
    /** Código do grupo, inclusive A como padrão. */
    private String codigo;
    /** Ordem da categoria para sugerir upgrades. */
    private Integer ordemUpgrade;
    /** Descrição comercial. */
    private String descricao;
    /** Valor da diária do grupo. */
    private BigDecimal tarifaDiaria;
    /** Valor da hora usado em atrasos de até 6 horas. */
    private BigDecimal tarifaHora;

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
     * @return código do grupo, inclusive A como padrão
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * @param codigo código do grupo, inclusive A como padrão
     */
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    /**
     * @return ordem da categoria para sugerir upgrades
     */
    public Integer getOrdemUpgrade() {
        return ordemUpgrade;
    }

    /**
     * @param ordemUpgrade ordem da categoria para sugerir upgrades
     */
    public void setOrdemUpgrade(Integer ordemUpgrade) {
        this.ordemUpgrade = ordemUpgrade;
    }

    /**
     * @return descrição comercial
     */
    public String getDescricao() {
        return descricao;
    }

    /**
     * @param descricao descrição comercial
     */
    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    /**
     * @return valor da diária do grupo
     */
    public BigDecimal getTarifaDiaria() {
        return tarifaDiaria;
    }

    /**
     * @param tarifaDiaria valor da diária do grupo
     */
    public void setTarifaDiaria(BigDecimal tarifaDiaria) {
        this.tarifaDiaria = tarifaDiaria;
    }

    /**
     * @return valor da hora usado em atrasos de até 6 horas
     */
    public BigDecimal getTarifaHora() {
        return tarifaHora;
    }

    /**
     * @param tarifaHora valor da hora usado em atrasos de até 6 horas
     */
    public void setTarifaHora(BigDecimal tarifaHora) {
        this.tarifaHora = tarifaHora;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GrupoCarro outro)) {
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
        return codigo + (descricao != null ? " - " + descricao : "");
    }
}
