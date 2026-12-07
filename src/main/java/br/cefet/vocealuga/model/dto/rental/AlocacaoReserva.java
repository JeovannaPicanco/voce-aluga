package br.cefet.vocealuga.model.dto.rental;

import br.cefet.vocealuga.model.dto.enums.StatusAlocacao;
import br.cefet.vocealuga.model.dto.enums.TipoAlocacao;
import br.cefet.vocealuga.model.dto.fleet.Carro;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Histórico da escolha de um carro para atender uma reserva.
 * <p>
 * TransferObject correspondente à tabela {@code alocacao_reserva}.
 */
public class AlocacaoReserva {

    /** Identificador da linha. */
    private Long id;
    /** Pedido atendido. */
    private Long reservaId;
    /** Carro selecionado. */
    private Long carroId;
    /** Responsável pela decisão. */
    private Long funcionarioId;
    /** Forma de atendimento. */
    private TipoAlocacao tipo;
    /** Estado da escolha. */
    private StatusAlocacao status;
    /** Momento da decisão. */
    private LocalDateTime alocadaEm;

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
     * Obtém o valor de {@link #reservaId}.
     *
     * @return pedido atendido
     */
    public Long getReservaId() {
        return this.reservaId;
    }

    /**
     * Define o valor de {@link #reservaId}.
     *
     * @param reservaId pedido atendido
     */
    public void setReservaId(Long reservaId) {
        this.reservaId = reservaId;
    }

    /**
     * Obtém o valor de {@link #carroId}.
     *
     * @return carro selecionado
     */
    public Long getCarroId() {
        return this.carroId;
    }

    /**
     * Define o valor de {@link #carroId}.
     *
     * @param carroId carro selecionado
     */
    public void setCarroId(Long carroId) {
        this.carroId = carroId;
    }

    /**
     * Obtém o valor de {@link #funcionarioId}.
     *
     * @return responsável pela decisão
     */
    public Long getFuncionarioId() {
        return this.funcionarioId;
    }

    /**
     * Define o valor de {@link #funcionarioId}.
     *
     * @param funcionarioId responsável pela decisão
     */
    public void setFuncionarioId(Long funcionarioId) {
        this.funcionarioId = funcionarioId;
    }

    /**
     * Obtém o valor de {@link #tipo}.
     *
     * @return forma de atendimento
     */
    public TipoAlocacao getTipo() {
        return this.tipo;
    }

    /**
     * Define o valor de {@link #tipo}.
     *
     * @param tipo forma de atendimento
     */
    public void setTipo(TipoAlocacao tipo) {
        this.tipo = tipo;
    }

    /**
     * Obtém o valor de {@link #status}.
     *
     * @return estado da escolha
     */
    public StatusAlocacao getStatus() {
        return this.status;
    }

    /**
     * Define o valor de {@link #status}.
     *
     * @param status estado da escolha
     */
    public void setStatus(StatusAlocacao status) {
        this.status = status;
    }

    /**
     * Obtém o valor de {@link #alocadaEm}.
     *
     * @return momento da decisão
     */
    public LocalDateTime getAlocadaEm() {
        return this.alocadaEm;
    }

    /**
     * Define o valor de {@link #alocadaEm}.
     *
     * @param alocadaEm momento da decisão
     */
    public void setAlocadaEm(LocalDateTime alocadaEm) {
        this.alocadaEm = alocadaEm;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AlocacaoReserva outro)) {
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
        return "AlocacaoReserva #" + this.id;
    }
}
