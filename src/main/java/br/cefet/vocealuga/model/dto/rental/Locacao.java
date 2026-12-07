package br.cefet.vocealuga.model.dto.rental;

import br.cefet.vocealuga.model.dto.admin.Filial;
import br.cefet.vocealuga.model.dto.enums.StatusLocacao;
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
     * @return reserva de origem; nulo para aluguel imediato
     */
    public Long getReservaId() {
        return this.reservaId;
    }

    /**
     * Define o valor de {@link #reservaId}.
     *
     * @param reservaId reserva de origem; nulo para aluguel imediato
     */
    public void setReservaId(Long reservaId) {
        this.reservaId = reservaId;
    }

    /**
     * Obtém o valor de {@link #carroId}.
     *
     * @return veículo entregue
     */
    public Long getCarroId() {
        return this.carroId;
    }

    /**
     * Define o valor de {@link #carroId}.
     *
     * @param carroId veículo entregue
     */
    public void setCarroId(Long carroId) {
        this.carroId = carroId;
    }

    /**
     * Obtém o valor de {@link #filialRetiradaId}.
     *
     * @return filial da entrega
     */
    public Long getFilialRetiradaId() {
        return this.filialRetiradaId;
    }

    /**
     * Define o valor de {@link #filialRetiradaId}.
     *
     * @param filialRetiradaId filial da entrega
     */
    public void setFilialRetiradaId(Long filialRetiradaId) {
        this.filialRetiradaId = filialRetiradaId;
    }

    /**
     * Obtém o valor de {@link #filialDevolucaoPrevistaId}.
     *
     * @return local combinado de retorno
     */
    public Long getFilialDevolucaoPrevistaId() {
        return this.filialDevolucaoPrevistaId;
    }

    /**
     * Define o valor de {@link #filialDevolucaoPrevistaId}.
     *
     * @param filialDevolucaoPrevistaId local combinado de retorno
     */
    public void setFilialDevolucaoPrevistaId(Long filialDevolucaoPrevistaId) {
        this.filialDevolucaoPrevistaId = filialDevolucaoPrevistaId;
    }

    /**
     * Obtém o valor de {@link #filialDevolucaoRealId}.
     *
     * @return local efetivo de retorno
     */
    public Long getFilialDevolucaoRealId() {
        return this.filialDevolucaoRealId;
    }

    /**
     * Define o valor de {@link #filialDevolucaoRealId}.
     *
     * @param filialDevolucaoRealId local efetivo de retorno
     */
    public void setFilialDevolucaoRealId(Long filialDevolucaoRealId) {
        this.filialDevolucaoRealId = filialDevolucaoRealId;
    }

    /**
     * Obtém o valor de {@link #retiradaPrevista}.
     *
     * @return início previsto
     */
    public LocalDateTime getRetiradaPrevista() {
        return this.retiradaPrevista;
    }

    /**
     * Define o valor de {@link #retiradaPrevista}.
     *
     * @param retiradaPrevista início previsto
     */
    public void setRetiradaPrevista(LocalDateTime retiradaPrevista) {
        this.retiradaPrevista = retiradaPrevista;
    }

    /**
     * Obtém o valor de {@link #retiradaReal}.
     *
     * @return entrega efetiva
     */
    public LocalDateTime getRetiradaReal() {
        return this.retiradaReal;
    }

    /**
     * Define o valor de {@link #retiradaReal}.
     *
     * @param retiradaReal entrega efetiva
     */
    public void setRetiradaReal(LocalDateTime retiradaReal) {
        this.retiradaReal = retiradaReal;
    }

    /**
     * Obtém o valor de {@link #devolucaoPrevista}.
     *
     * @return fim previsto, atualizado após extensão aceita
     */
    public LocalDateTime getDevolucaoPrevista() {
        return this.devolucaoPrevista;
    }

    /**
     * Define o valor de {@link #devolucaoPrevista}.
     *
     * @param devolucaoPrevista fim previsto, atualizado após extensão aceita
     */
    public void setDevolucaoPrevista(LocalDateTime devolucaoPrevista) {
        this.devolucaoPrevista = devolucaoPrevista;
    }

    /**
     * Obtém o valor de {@link #devolucaoReal}.
     *
     * @return retorno efetivo
     */
    public LocalDateTime getDevolucaoReal() {
        return this.devolucaoReal;
    }

    /**
     * Define o valor de {@link #devolucaoReal}.
     *
     * @param devolucaoReal retorno efetivo
     */
    public void setDevolucaoReal(LocalDateTime devolucaoReal) {
        this.devolucaoReal = devolucaoReal;
    }

    /**
     * Obtém o valor de {@link #kmSaida}.
     *
     * @return leitura na entrega
     */
    public Integer getKmSaida() {
        return this.kmSaida;
    }

    /**
     * Define o valor de {@link #kmSaida}.
     *
     * @param kmSaida leitura na entrega
     */
    public void setKmSaida(Integer kmSaida) {
        this.kmSaida = kmSaida;
    }

    /**
     * Obtém o valor de {@link #kmRetorno}.
     *
     * @return leitura na devolução
     */
    public Integer getKmRetorno() {
        return this.kmRetorno;
    }

    /**
     * Define o valor de {@link #kmRetorno}.
     *
     * @param kmRetorno leitura na devolução
     */
    public void setKmRetorno(Integer kmRetorno) {
        this.kmRetorno = kmRetorno;
    }

    /**
     * Obtém o valor de {@link #status}.
     *
     * @return estado operacional
     */
    public StatusLocacao getStatus() {
        return this.status;
    }

    /**
     * Define o valor de {@link #status}.
     *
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
        return Objects.equals(this.id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public String toString() {
        return "Locacao #" + this.id;
    }
}
