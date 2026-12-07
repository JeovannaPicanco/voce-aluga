package br.cefet.vocealuga.model.entity;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Documento de direção de um cliente.
 * <p>
 * TransferObject correspondente à tabela {@code habilitacao}.
 */
public class Habilitacao {

    /** Identificador da linha. */
    private Long id;
    /** Titular da habilitação. */
    private Long clienteId;
    /** Número do documento. */
    private String numero;
    /** Categoria de habilitação. */
    private String categoria;
    /** Data para aferir um ano de licença. */
    private LocalDate dataPrimeiraHabilitacao;
    /** Fim da validade. */
    private LocalDate dataValidade;
    /** País emissor. */
    private String paisEmissor;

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
     * @return titular da habilitação
     */
    public Long getClienteId() {
        return clienteId;
    }

    /**
     * @param clienteId titular da habilitação
     */
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    /**
     * @return número do documento
     */
    public String getNumero() {
        return numero;
    }

    /**
     * @param numero número do documento
     */
    public void setNumero(String numero) {
        this.numero = numero;
    }

    /**
     * @return categoria de habilitação
     */
    public String getCategoria() {
        return categoria;
    }

    /**
     * @param categoria categoria de habilitação
     */
    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    /**
     * @return data para aferir um ano de licença
     */
    public LocalDate getDataPrimeiraHabilitacao() {
        return dataPrimeiraHabilitacao;
    }

    /**
     * @param dataPrimeiraHabilitacao data para aferir um ano de licença
     */
    public void setDataPrimeiraHabilitacao(LocalDate dataPrimeiraHabilitacao) {
        this.dataPrimeiraHabilitacao = dataPrimeiraHabilitacao;
    }

    /**
     * @return fim da validade
     */
    public LocalDate getDataValidade() {
        return dataValidade;
    }

    /**
     * @param dataValidade fim da validade
     */
    public void setDataValidade(LocalDate dataValidade) {
        this.dataValidade = dataValidade;
    }

    /**
     * @return país emissor
     */
    public String getPaisEmissor() {
        return paisEmissor;
    }

    /**
     * @param paisEmissor país emissor
     */
    public void setPaisEmissor(String paisEmissor) {
        this.paisEmissor = paisEmissor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Habilitacao outro)) {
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
        return "Habilitacao #" + id;
    }
}
