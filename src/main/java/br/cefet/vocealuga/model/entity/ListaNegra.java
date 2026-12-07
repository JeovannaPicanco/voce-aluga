package br.cefet.vocealuga.model.entity;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Registro histórico de impedimento de um cliente.
 * <p>
 * TransferObject correspondente à tabela {@code lista_negra}.
 */
public class ListaNegra {

    /** Identificador da linha. */
    private Long id;
    /** Cliente impedido. */
    private Long clienteId;
    /** Justificativa do impedimento. */
    private String motivo;
    /** Início da restrição. */
    private LocalDateTime dataInclusao;
    /** Término, quando removida. */
    private LocalDateTime dataRemocao;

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
     * @return cliente impedido
     */
    public Long getClienteId() {
        return clienteId;
    }

    /**
     * @param clienteId cliente impedido
     */
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    /**
     * @return justificativa do impedimento
     */
    public String getMotivo() {
        return motivo;
    }

    /**
     * @param motivo justificativa do impedimento
     */
    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    /**
     * @return início da restrição
     */
    public LocalDateTime getDataInclusao() {
        return dataInclusao;
    }

    /**
     * @param dataInclusao início da restrição
     */
    public void setDataInclusao(LocalDateTime dataInclusao) {
        this.dataInclusao = dataInclusao;
    }

    /**
     * @return término, quando removida
     */
    public LocalDateTime getDataRemocao() {
        return dataRemocao;
    }

    /**
     * @param dataRemocao término, quando removida
     */
    public void setDataRemocao(LocalDateTime dataRemocao) {
        this.dataRemocao = dataRemocao;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ListaNegra outro)) {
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
        return "ListaNegra #" + id;
    }
}
