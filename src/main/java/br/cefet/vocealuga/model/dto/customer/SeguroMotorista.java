package br.cefet.vocealuga.model.dto.customer;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Apólice de seguro do motorista autorizado.
 * <p>
 * TransferObject correspondente à tabela {@code seguro_motorista}.
 */
public class SeguroMotorista {

    /** Identificador da linha. */
    private Long id;
    /** Motorista segurado. */
    private Long clienteId;
    /** Companhia de seguros. */
    private String seguradora;
    /** Número da apólice. */
    private String numeroApolice;
    /** Países cobertos, separados por vírgula. */
    private String paisesCobertos;
    /** Fim da vigência. */
    private LocalDate dataValidade;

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
     * @return motorista segurado
     */
    public Long getClienteId() {
        return this.clienteId;
    }

    /**
     * Define o valor de {@link #clienteId}.
     *
     * @param clienteId motorista segurado
     */
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    /**
     * Obtém o valor de {@link #seguradora}.
     *
     * @return companhia de seguros
     */
    public String getSeguradora() {
        return this.seguradora;
    }

    /**
     * Define o valor de {@link #seguradora}.
     *
     * @param seguradora companhia de seguros
     */
    public void setSeguradora(String seguradora) {
        this.seguradora = seguradora;
    }

    /**
     * Obtém o valor de {@link #numeroApolice}.
     *
     * @return número da apólice
     */
    public String getNumeroApolice() {
        return this.numeroApolice;
    }

    /**
     * Define o valor de {@link #numeroApolice}.
     *
     * @param numeroApolice número da apólice
     */
    public void setNumeroApolice(String numeroApolice) {
        this.numeroApolice = numeroApolice;
    }

    /**
     * Obtém o valor de {@link #paisesCobertos}.
     *
     * @return países cobertos, separados por vírgula
     */
    public String getPaisesCobertos() {
        return this.paisesCobertos;
    }

    /**
     * Define o valor de {@link #paisesCobertos}.
     *
     * @param paisesCobertos países cobertos, separados por vírgula
     */
    public void setPaisesCobertos(String paisesCobertos) {
        this.paisesCobertos = paisesCobertos;
    }

    /**
     * Obtém o valor de {@link #dataValidade}.
     *
     * @return fim da vigência
     */
    public LocalDate getDataValidade() {
        return this.dataValidade;
    }

    /**
     * Define o valor de {@link #dataValidade}.
     *
     * @param dataValidade fim da vigência
     */
    public void setDataValidade(LocalDate dataValidade) {
        this.dataValidade = dataValidade;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SeguroMotorista outro)) {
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
        return "SeguroMotorista #" + this.id;
    }
}
