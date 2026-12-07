package br.cefet.vocealuga.model.entity;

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
     * @return identificação da filial
     */
    public String getNome() {
        return nome;
    }

    /**
     * @param nome identificação da filial
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * @return cidade
     */
    public String getCidade() {
        return cidade;
    }

    /**
     * @param cidade cidade
     */
    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    /**
     * @return país
     */
    public String getPais() {
        return pais;
    }

    /**
     * @param pais país
     */
    public void setPais(String pais) {
        this.pais = pais;
    }

    /**
     * @return disponibilidade operacional
     */
    public Boolean getAtiva() {
        return ativa;
    }

    /**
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
