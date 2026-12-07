package br.cefet.vocealuga.model.entity;

import br.cefet.vocealuga.model.entity.enums.StatusClienteFidelidade;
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
     * @return participante
     */
    public Long getClienteId() {
        return clienteId;
    }

    /**
     * @param clienteId participante
     */
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    /**
     * @return programa aplicável
     */
    public Long getProgramaFidelidadeId() {
        return programaFidelidadeId;
    }

    /**
     * @param programaFidelidadeId programa aplicável
     */
    public void setProgramaFidelidadeId(Long programaFidelidadeId) {
        this.programaFidelidadeId = programaFidelidadeId;
    }

    /**
     * @return data da qualificação
     */
    public LocalDateTime getQualificadoEm() {
        return qualificadoEm;
    }

    /**
     * @param qualificadoEm data da qualificação
     */
    public void setQualificadoEm(LocalDateTime qualificadoEm) {
        this.qualificadoEm = qualificadoEm;
    }

    /**
     * @return situação do participante
     */
    public StatusClienteFidelidade getStatus() {
        return status;
    }

    /**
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
        return Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "ClienteFidelidade #" + id;
    }
}
