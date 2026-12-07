package br.cefet.vocealuga.model.dto.fleet;

import java.util.Objects;

/**
 * Modelo de veículo pertencente a exatamente um grupo.
 * <p>
 * TransferObject correspondente à tabela {@code modelo_carro}.
 */
public class ModeloCarro {

    /** Identificador da linha. */
    private Long id;
    /** Grupo do modelo. */
    private Long grupoCarroId;
    /** Marca e modelo. */
    private String nome;
    /** Indica se o modelo consta da lista autorizada para compra. */
    private Boolean compraAutorizada;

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
     * Obtém o valor de {@link #grupoCarroId}.
     *
     * @return grupo do modelo
     */
    public Long getGrupoCarroId() {
        return this.grupoCarroId;
    }

    /**
     * Define o valor de {@link #grupoCarroId}.
     *
     * @param grupoCarroId grupo do modelo
     */
    public void setGrupoCarroId(Long grupoCarroId) {
        this.grupoCarroId = grupoCarroId;
    }

    /**
     * Obtém o valor de {@link #nome}.
     *
     * @return marca e modelo
     */
    public String getNome() {
        return this.nome;
    }

    /**
     * Define o valor de {@link #nome}.
     *
     * @param nome marca e modelo
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * Obtém o valor de {@link #compraAutorizada}.
     *
     * @return indica se o modelo consta da lista autorizada para compra
     */
    public Boolean getCompraAutorizada() {
        return this.compraAutorizada;
    }

    /**
     * Define o valor de {@link #compraAutorizada}.
     *
     * @param compraAutorizada indica se o modelo consta da lista autorizada para compra
     */
    public void setCompraAutorizada(Boolean compraAutorizada) {
        this.compraAutorizada = compraAutorizada;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ModeloCarro outro)) {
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
