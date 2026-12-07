package br.cefet.vocealuga.model.entity;

import br.cefet.vocealuga.model.entity.enums.StatusLocacao;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Uso efetivo de um carro, com ou sem reserva prévia.
 * <p>
 * TransferObject correspondente à tabela {@code locacao}.
 */
public class Locacao {

    /** Identificador da linha. */
    private Long id;
    /** Reserva de origem; nulo para aluguel imediato. */
    private Long reservaId;
    /** Veículo entregue. */
    private Long carroId;
    /** Filial da entrega. */
    private Long filialRetiradaId;
    /** Local combinado de retorno. */
    private Long filialDevolucaoPrevistaId;
    /** Local efetivo de retorno. */
    private Long filialDevolucaoRealId;
    /** Início previsto. */
    private LocalDateTime retiradaPrevista;
    /** Entrega efetiva. */
    private LocalDateTime retiradaReal;
    /** Fim previsto, atualizado após extensão aceita. */
    private LocalDateTime devolucaoPrevista;
    /** Retorno efetivo. */
    private LocalDateTime devolucaoReal;
    /** Leitura na entrega. */
    private Integer kmSaida;
    /** Leitura na devolução. */
    private Integer kmRetorno;
    /** Estado operacional. */
    private StatusLocacao status;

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
     * @return reserva de origem; nulo para aluguel imediato
     */
    public Long getReservaId() {
        return reservaId;
    }

    /**
     * @param reservaId reserva de origem; nulo para aluguel imediato
     */
    public void setReservaId(Long reservaId) {
        this.reservaId = reservaId;
    }

    /**
     * @return veículo entregue
     */
    public Long getCarroId() {
        return carroId;
    }

    /**
     * @param carroId veículo entregue
     */
    public void setCarroId(Long carroId) {
        this.carroId = carroId;
    }

    /**
     * @return filial da entrega
     */
    public Long getFilialRetiradaId() {
        return filialRetiradaId;
    }

    /**
     * @param filialRetiradaId filial da entrega
     */
    public void setFilialRetiradaId(Long filialRetiradaId) {
        this.filialRetiradaId = filialRetiradaId;
    }

    /**
     * @return local combinado de retorno
     */
    public Long getFilialDevolucaoPrevistaId() {
        return filialDevolucaoPrevistaId;
    }

    /**
     * @param filialDevolucaoPrevistaId local combinado de retorno
     */
    public void setFilialDevolucaoPrevistaId(Long filialDevolucaoPrevistaId) {
        this.filialDevolucaoPrevistaId = filialDevolucaoPrevistaId;
    }

    /**
     * @return local efetivo de retorno
     */
    public Long getFilialDevolucaoRealId() {
        return filialDevolucaoRealId;
    }

    /**
     * @param filialDevolucaoRealId local efetivo de retorno
     */
    public void setFilialDevolucaoRealId(Long filialDevolucaoRealId) {
        this.filialDevolucaoRealId = filialDevolucaoRealId;
    }

    /**
     * @return início previsto
     */
    public LocalDateTime getRetiradaPrevista() {
        return retiradaPrevista;
    }

    /**
     * @param retiradaPrevista início previsto
     */
    public void setRetiradaPrevista(LocalDateTime retiradaPrevista) {
        this.retiradaPrevista = retiradaPrevista;
    }

    /**
     * @return entrega efetiva
     */
    public LocalDateTime getRetiradaReal() {
        return retiradaReal;
    }

    /**
     * @param retiradaReal entrega efetiva
     */
    public void setRetiradaReal(LocalDateTime retiradaReal) {
        this.retiradaReal = retiradaReal;
    }

    /**
     * @return fim previsto, atualizado após extensão aceita
     */
    public LocalDateTime getDevolucaoPrevista() {
        return devolucaoPrevista;
    }

    /**
     * @param devolucaoPrevista fim previsto, atualizado após extensão aceita
     */
    public void setDevolucaoPrevista(LocalDateTime devolucaoPrevista) {
        this.devolucaoPrevista = devolucaoPrevista;
    }

    /**
     * @return retorno efetivo
     */
    public LocalDateTime getDevolucaoReal() {
        return devolucaoReal;
    }

    /**
     * @param devolucaoReal retorno efetivo
     */
    public void setDevolucaoReal(LocalDateTime devolucaoReal) {
        this.devolucaoReal = devolucaoReal;
    }

    /**
     * @return leitura na entrega
     */
    public Integer getKmSaida() {
        return kmSaida;
    }

    /**
     * @param kmSaida leitura na entrega
     */
    public void setKmSaida(Integer kmSaida) {
        this.kmSaida = kmSaida;
    }

    /**
     * @return leitura na devolução
     */
    public Integer getKmRetorno() {
        return kmRetorno;
    }

    /**
     * @param kmRetorno leitura na devolução
     */
    public void setKmRetorno(Integer kmRetorno) {
        this.kmRetorno = kmRetorno;
    }

    /**
     * @return estado operacional
     */
    public StatusLocacao getStatus() {
        return status;
    }

    /**
     * @param status estado operacional
     */
    public void setStatus(StatusLocacao status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Locacao outro)) {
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
        return "Locacao #" + id;
    }
}
