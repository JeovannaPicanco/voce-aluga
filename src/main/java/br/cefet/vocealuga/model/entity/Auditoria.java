package br.cefet.vocealuga.model.entity;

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
     * @return usuário responsável; nulo para rotinas do sistema
     */
    public Long getFuncionarioId() {
        return funcionarioId;
    }

    /**
     * @param funcionarioId usuário responsável; nulo para rotinas do sistema
     */
    public void setFuncionarioId(Long funcionarioId) {
        this.funcionarioId = funcionarioId;
    }

    /**
     * @return operação realizada
     */
    public String getOperacao() {
        return operacao;
    }

    /**
     * @param operacao operação realizada
     */
    public void setOperacao(String operacao) {
        this.operacao = operacao;
    }

    /**
     * @return tabela afetada
     */
    public String getEntidade() {
        return entidade;
    }

    /**
     * @param entidade tabela afetada
     */
    public void setEntidade(String entidade) {
        this.entidade = entidade;
    }

    /**
     * @return linha afetada
     */
    public Long getEntidadeId() {
        return entidadeId;
    }

    /**
     * @param entidadeId linha afetada
     */
    public void setEntidadeId(Long entidadeId) {
        this.entidadeId = entidadeId;
    }

    /**
     * @return informações complementares
     */
    public String getDetalhe() {
        return detalhe;
    }

    /**
     * @param detalhe informações complementares
     */
    public void setDetalhe(String detalhe) {
        this.detalhe = detalhe;
    }

    /**
     * @return data e hora da operação
     */
    public LocalDateTime getRealizadaEm() {
        return realizadaEm;
    }

    /**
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
        return Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Auditoria #" + id;
    }
}
