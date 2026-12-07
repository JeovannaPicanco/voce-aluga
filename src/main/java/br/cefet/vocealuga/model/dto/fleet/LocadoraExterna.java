package br.cefet.vocealuga.model.dto.fleet;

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
     * @return razão ou nome comercial
     */
    public String getNome() {
        return this.nome;
    }

    /**
     * Define o valor de {@link #nome}.
     *
     * @param nome razão ou nome comercial
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * Obtém o valor de {@link #cnpj}.
     *
     * @return documento, quando aplicável
     */
    public String getCnpj() {
        return this.cnpj;
    }

    /**
     * Define o valor de {@link #cnpj}.
     *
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
