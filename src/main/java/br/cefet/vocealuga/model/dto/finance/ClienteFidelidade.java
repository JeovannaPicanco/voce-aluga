package br.cefet.vocealuga.model.dto.finance;

import br.cefet.vocealuga.model.dto.enums.StatusClienteFidelidade;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Participação de um cliente qualificado no programa.
 * <p>
 * TransferObject correspondente à tabela {@code cliente_fidelidade}.
 */
public class ClienteFidelidade {

    /** Identificador da linha. */
    private Long id;
    /** Participante. */
    private Long clienteId;
    /** Programa aplicável. */
    private Long programaFidelidadeId;
    /** Data da qualificação. */
    private LocalDateTime qualificadoEm;
    /** Situação do participante. */
    private StatusClienteFidelidade status;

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
     * @return participante
     */
    public Long getClienteId() {
        return this.clienteId;
    }

    /**
     * Define o valor de {@link #clienteId}.
     *
     * @param clienteId participante
     */
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    /**
     * Obtém o valor de {@link #programaFidelidadeId}.
     *
     * @return programa aplicável
     */
    public Long getProgramaFidelidadeId() {
        return this.programaFidelidadeId;
    }

    /**
     * Define o valor de {@link #programaFidelidadeId}.
     *
     * @param programaFidelidadeId programa aplicável
     */
    public void setProgramaFidelidadeId(Long programaFidelidadeId) {
        this.programaFidelidadeId = programaFidelidadeId;
    }

    /**
     * Obtém o valor de {@link #qualificadoEm}.
     *
     * @return data da qualificação
     */
    public LocalDateTime getQualificadoEm() {
        return this.qualificadoEm;
    }

    /**
     * Define o valor de {@link #qualificadoEm}.
     *
     * @param qualificadoEm data da qualificação
     */
    public void setQualificadoEm(LocalDateTime qualificadoEm) {
        this.qualificadoEm = qualificadoEm;
    }

    /**
     * Obtém o valor de {@link #status}.
     *
     * @return situação do participante
     */
    public StatusClienteFidelidade getStatus() {
        return this.status;
    }

    /**
     * Define o valor de {@link #status}.
     *
     * @param status situação do participante
     */
    public void setStatus(StatusClienteFidelidade status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ClienteFidelidade outro)) {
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
        return "ClienteFidelidade #" + this.id;
    }
}
