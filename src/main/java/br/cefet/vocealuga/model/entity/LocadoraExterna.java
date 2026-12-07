package br.cefet.vocealuga.model.entity;

import java.util.Objects;

/**
 * Empresa concorrente da qual se pode obter um veículo excepcionalmente.
 * <p>
 * TransferObject correspondente à tabela {@code locadora_externa}.
 */
public class LocadoraExterna {

    /** Identificador da linha. */
    private Long id;
    /** Razão ou nome comercial. */
    private String nome;
    /** Documento, quando aplicável. */
    private String cnpj;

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
     * @return razão ou nome comercial
     */
    public String getNome() {
        return nome;
    }

    /**
     * @param nome razão ou nome comercial
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * @return documento, quando aplicável
     */
    public String getCnpj() {
        return cnpj;
    }

    /**
     * @param cnpj documento, quando aplicável
     */
    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LocadoraExterna outro)) {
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
