package br.cefet.vocealuga.model.dto.customer;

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
     * @return cliente impedido
     */
    public Long getClienteId() {
        return this.clienteId;
    }

    /**
     * Define o valor de {@link #clienteId}.
     *
     * @param clienteId cliente impedido
     */
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    /**
     * Obtém o valor de {@link #motivo}.
     *
     * @return justificativa do impedimento
     */
    public String getMotivo() {
        return this.motivo;
    }

    /**
     * Define o valor de {@link #motivo}.
     *
     * @param motivo justificativa do impedimento
     */
    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    /**
     * Obtém o valor de {@link #dataInclusao}.
     *
     * @return início da restrição
     */
    public LocalDateTime getDataInclusao() {
        return this.dataInclusao;
    }

    /**
     * Define o valor de {@link #dataInclusao}.
     *
     * @param dataInclusao início da restrição
     */
    public void setDataInclusao(LocalDateTime dataInclusao) {
        this.dataInclusao = dataInclusao;
    }

    /**
     * Obtém o valor de {@link #dataRemocao}.
     *
     * @return término, quando removida
     */
    public LocalDateTime getDataRemocao() {
        return this.dataRemocao;
    }

    /**
     * Define o valor de {@link #dataRemocao}.
     *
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
        return Objects.equals(this.id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public String toString() {
        return "ListaNegra #" + this.id;
    }
}
