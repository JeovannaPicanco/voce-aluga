package br.cefet.vocealuga.model.dto.customer;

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
     * Obtém o valor de {@link #clienteId}.
     *
     * @return titular da habilitação
     */
    public Long getClienteId() {
        return this.clienteId;
    }

    /**
     * Define o valor de {@link #clienteId}.
     *
     * @param clienteId titular da habilitação
     */
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    /**
     * Obtém o valor de {@link #numero}.
     *
     * @return número do documento
     */
    public String getNumero() {
        return this.numero;
    }

    /**
     * Define o valor de {@link #numero}.
     *
     * @param numero número do documento
     */
    public void setNumero(String numero) {
        this.numero = numero;
    }

    /**
     * Obtém o valor de {@link #categoria}.
     *
     * @return categoria de habilitação
     */
    public String getCategoria() {
        return this.categoria;
    }

    /**
     * Define o valor de {@link #categoria}.
     *
     * @param categoria categoria de habilitação
     */
    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    /**
     * Obtém o valor de {@link #dataPrimeiraHabilitacao}.
     *
     * @return data para aferir um ano de licença
     */
    public LocalDate getDataPrimeiraHabilitacao() {
        return this.dataPrimeiraHabilitacao;
    }

    /**
     * Define o valor de {@link #dataPrimeiraHabilitacao}.
     *
     * @param dataPrimeiraHabilitacao data para aferir um ano de licença
     */
    public void setDataPrimeiraHabilitacao(LocalDate dataPrimeiraHabilitacao) {
        this.dataPrimeiraHabilitacao = dataPrimeiraHabilitacao;
    }

    /**
     * Obtém o valor de {@link #dataValidade}.
     *
     * @return fim da validade
     */
    public LocalDate getDataValidade() {
        return this.dataValidade;
    }

    /**
     * Define o valor de {@link #dataValidade}.
     *
     * @param dataValidade fim da validade
     */
    public void setDataValidade(LocalDate dataValidade) {
        this.dataValidade = dataValidade;
    }

    /**
     * Obtém o valor de {@link #paisEmissor}.
     *
     * @return país emissor
     */
    public String getPaisEmissor() {
        return this.paisEmissor;
    }

    /**
     * Define o valor de {@link #paisEmissor}.
     *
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
        return Objects.equals(this.id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public String toString() {
        return "Habilitacao #" + this.id;
    }
}
