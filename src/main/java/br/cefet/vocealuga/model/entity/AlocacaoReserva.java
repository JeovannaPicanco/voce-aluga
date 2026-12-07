package br.cefet.vocealuga.model.entity;

import br.cefet.vocealuga.model.entity.enums.StatusAlocacao;
import br.cefet.vocealuga.model.entity.enums.TipoAlocacao;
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
     * @return pedido atendido
     */
    public Long getReservaId() {
        return reservaId;
    }

    /**
     * @param reservaId pedido atendido
     */
    public void setReservaId(Long reservaId) {
        this.reservaId = reservaId;
    }

    /**
     * @return carro selecionado
     */
    public Long getCarroId() {
        return carroId;
    }

    /**
     * @param carroId carro selecionado
     */
    public void setCarroId(Long carroId) {
        this.carroId = carroId;
    }

    /**
     * @return responsável pela decisão
     */
    public Long getFuncionarioId() {
        return funcionarioId;
    }

    /**
     * @param funcionarioId responsável pela decisão
     */
    public void setFuncionarioId(Long funcionarioId) {
        this.funcionarioId = funcionarioId;
    }

    /**
     * @return forma de atendimento
     */
    public TipoAlocacao getTipo() {
        return tipo;
    }

    /**
     * @param tipo forma de atendimento
     */
    public void setTipo(TipoAlocacao tipo) {
        this.tipo = tipo;
    }

    /**
     * @return estado da escolha
     */
    public StatusAlocacao getStatus() {
        return status;
    }

    /**
     * @param status estado da escolha
     */
    public void setStatus(StatusAlocacao status) {
        this.status = status;
    }

    /**
     * @return momento da decisão
     */
    public LocalDateTime getAlocadaEm() {
        return alocadaEm;
    }

    /**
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
        return Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "AlocacaoReserva #" + id;
    }
}
