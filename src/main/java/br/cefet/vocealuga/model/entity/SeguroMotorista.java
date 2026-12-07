package br.cefet.vocealuga.model.entity;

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
     * @return motorista segurado
     */
    public Long getClienteId() {
        return clienteId;
    }

    /**
     * @param clienteId motorista segurado
     */
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    /**
     * @return companhia de seguros
     */
    public String getSeguradora() {
        return seguradora;
    }

    /**
     * @param seguradora companhia de seguros
     */
    public void setSeguradora(String seguradora) {
        this.seguradora = seguradora;
    }

    /**
     * @return número da apólice
     */
    public String getNumeroApolice() {
        return numeroApolice;
    }

    /**
     * @param numeroApolice número da apólice
     */
    public void setNumeroApolice(String numeroApolice) {
        this.numeroApolice = numeroApolice;
    }

    /**
     * @return países cobertos, separados por vírgula
     */
    public String getPaisesCobertos() {
        return paisesCobertos;
    }

    /**
     * @param paisesCobertos países cobertos, separados por vírgula
     */
    public void setPaisesCobertos(String paisesCobertos) {
        this.paisesCobertos = paisesCobertos;
    }

    /**
     * @return fim da vigência
     */
    public LocalDate getDataValidade() {
        return dataValidade;
    }

    /**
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
        return Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "SeguroMotorista #" + id;
    }
}
