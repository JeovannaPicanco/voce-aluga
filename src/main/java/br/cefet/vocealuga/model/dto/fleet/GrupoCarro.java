package br.cefet.vocealuga.model.dto.fleet;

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
     * Obtém o valor de {@link #codigo}.
     *
     * @return código do grupo, inclusive A como padrão
     */
    public String getCodigo() {
        return this.codigo;
    }

    /**
     * Define o valor de {@link #codigo}.
     *
     * @param codigo código do grupo, inclusive A como padrão
     */
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    /**
     * Obtém o valor de {@link #ordemUpgrade}.
     *
     * @return ordem da categoria para sugerir upgrades
     */
    public Integer getOrdemUpgrade() {
        return this.ordemUpgrade;
    }

    /**
     * Define o valor de {@link #ordemUpgrade}.
     *
     * @param ordemUpgrade ordem da categoria para sugerir upgrades
     */
    public void setOrdemUpgrade(Integer ordemUpgrade) {
        this.ordemUpgrade = ordemUpgrade;
    }

    /**
     * Obtém o valor de {@link #descricao}.
     *
     * @return descrição comercial
     */
    public String getDescricao() {
        return this.descricao;
    }

    /**
     * Define o valor de {@link #descricao}.
     *
     * @param descricao descrição comercial
     */
    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    /**
     * Obtém o valor de {@link #tarifaDiaria}.
     *
     * @return valor da diária do grupo
     */
    public BigDecimal getTarifaDiaria() {
        return this.tarifaDiaria;
    }

    /**
     * Define o valor de {@link #tarifaDiaria}.
     *
     * @param tarifaDiaria valor da diária do grupo
     */
    public void setTarifaDiaria(BigDecimal tarifaDiaria) {
        this.tarifaDiaria = tarifaDiaria;
    }

    /**
     * Obtém o valor de {@link #tarifaHora}.
     *
     * @return valor da hora usado em atrasos de até 6 horas
     */
    public BigDecimal getTarifaHora() {
        return this.tarifaHora;
    }

    /**
     * Define o valor de {@link #tarifaHora}.
     *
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
        return Objects.equals(this.id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public String toString() {
        return this.codigo + (this.descricao != null ? " - " + this.descricao : "");
    }
}
