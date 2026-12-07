package br.cefet.vocealuga.model.dto.admin;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Registro das operações relevantes realizadas no sistema.
 * <p>
 * TransferObject correspondente à tabela {@code auditoria}.
 */
public class Auditoria {

    /** Identificador da linha. */
    private Long id;
    /** Usuário responsável; nulo para rotinas do sistema. */
    private Long funcionarioId;
    /** Operação realizada. */
    private String operacao;
    /** Tabela afetada. */
    private String entidade;
    /** Linha afetada. */
    private Long entidadeId;
    /** Informações complementares. */
    private String detalhe;
    /** Data e hora da operação. */
    private LocalDateTime realizadaEm;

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
     * Obtém o valor de {@link #funcionarioId}.
     *
     * @return usuário responsável; nulo para rotinas do sistema
     */
    public Long getFuncionarioId() {
        return this.funcionarioId;
    }

    /**
     * Define o valor de {@link #funcionarioId}.
     *
     * @param funcionarioId usuário responsável; nulo para rotinas do sistema
     */
    public void setFuncionarioId(Long funcionarioId) {
        this.funcionarioId = funcionarioId;
    }

    /**
     * Obtém o valor de {@link #operacao}.
     *
     * @return operação realizada
     */
    public String getOperacao() {
        return this.operacao;
    }

    /**
     * Define o valor de {@link #operacao}.
     *
     * @param operacao operação realizada
     */
    public void setOperacao(String operacao) {
        this.operacao = operacao;
    }

    /**
     * Obtém o valor de {@link #entidade}.
     *
     * @return tabela afetada
     */
    public String getEntidade() {
        return this.entidade;
    }

    /**
     * Define o valor de {@link #entidade}.
     *
     * @param entidade tabela afetada
     */
    public void setEntidade(String entidade) {
        this.entidade = entidade;
    }

    /**
     * Obtém o valor de {@link #entidadeId}.
     *
     * @return linha afetada
     */
    public Long getEntidadeId() {
        return this.entidadeId;
    }

    /**
     * Define o valor de {@link #entidadeId}.
     *
     * @param entidadeId linha afetada
     */
    public void setEntidadeId(Long entidadeId) {
        this.entidadeId = entidadeId;
    }

    /**
     * Obtém o valor de {@link #detalhe}.
     *
     * @return informações complementares
     */
    public String getDetalhe() {
        return this.detalhe;
    }

    /**
     * Define o valor de {@link #detalhe}.
     *
     * @param detalhe informações complementares
     */
    public void setDetalhe(String detalhe) {
        this.detalhe = detalhe;
    }

    /**
     * Obtém o valor de {@link #realizadaEm}.
     *
     * @return data e hora da operação
     */
    public LocalDateTime getRealizadaEm() {
        return this.realizadaEm;
    }

    /**
     * Define o valor de {@link #realizadaEm}.
     *
     * @param realizadaEm data e hora da operação
     */
    public void setRealizadaEm(LocalDateTime realizadaEm) {
        this.realizadaEm = realizadaEm;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Auditoria outro)) {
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
        return "Auditoria #" + this.id;
    }
}
