package br.cefet.vocealuga.model.dto.admin;

import java.util.Objects;

/**
 * Unidade da Você Aluga que atende reservas, retira e recebe veículos e responde pela frota.
 * <p>
 * TransferObject correspondente à tabela {@code filial}.
 */
public class Filial {

    /** Identificador da linha. */
    private Long id;
    /** Identificação da filial. */
    private String nome;
    /** Cidade. */
    private String cidade;
    /** País. */
    private String pais;
    /** Disponibilidade operacional. */
    private Boolean ativa;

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
     * @return identificação da filial
     */
    public String getNome() {
        return this.nome;
    }

    /**
     * Define o valor de {@link #nome}.
     *
     * @param nome identificação da filial
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * Obtém o valor de {@link #cidade}.
     *
     * @return cidade
     */
    public String getCidade() {
        return this.cidade;
    }

    /**
     * Define o valor de {@link #cidade}.
     *
     * @param cidade cidade
     */
    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    /**
     * Obtém o valor de {@link #pais}.
     *
     * @return país
     */
    public String getPais() {
        return this.pais;
    }

    /**
     * Define o valor de {@link #pais}.
     *
     * @param pais país
     */
    public void setPais(String pais) {
        this.pais = pais;
    }

    /**
     * Obtém o valor de {@link #ativa}.
     *
     * @return disponibilidade operacional
     */
    public Boolean getAtiva() {
        return this.ativa;
    }

    /**
     * Define o valor de {@link #ativa}.
     *
     * @param ativa disponibilidade operacional
     */
    public void setAtiva(Boolean ativa) {
        this.ativa = ativa;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Filial outro)) {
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
