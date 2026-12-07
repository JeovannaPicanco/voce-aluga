package br.cefet.vocealuga.model.entity;

import br.cefet.vocealuga.model.entity.enums.StatusReserva;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Pedido antecipado por grupo e modelo opcional, sem carro fixo.
 * <p>
 * TransferObject correspondente à tabela {@code reserva}.
 */
public class Reserva {

    /** Identificador da linha. */
    private Long id;
    /** Cliente solicitante. */
    private Long clienteId;
    /** Filial prevista para retirada. */
    private Long filialRetiradaId;
    /** Filial prevista para devolução. */
    private Long filialDevolucaoPrevistaId;
    /** Grupo solicitado; A quando omitido. */
    private Long grupoCarroId;
    /** Preferência opcional de modelo. */
    private Long modeloCarroId;
    /** Horário combinado de coleta. */
    private LocalDateTime retiradaPrevista;
    /** Horário previsto de retorno. */
    private LocalDateTime devolucaoPrevista;
    /** Indica reserva garantida por cartão. */
    private Boolean garantidaCartao;
    /** Estado da reserva. */
    private StatusReserva status;
    /** Registro do pedido. */
    private LocalDateTime criadaEm;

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
     * @return cliente solicitante
     */
    public Long getClienteId() {
        return clienteId;
    }

    /**
     * @param clienteId cliente solicitante
     */
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    /**
     * @return filial prevista para retirada
     */
    public Long getFilialRetiradaId() {
        return filialRetiradaId;
    }

    /**
     * @param filialRetiradaId filial prevista para retirada
     */
    public void setFilialRetiradaId(Long filialRetiradaId) {
        this.filialRetiradaId = filialRetiradaId;
    }

    /**
     * @return filial prevista para devolução
     */
    public Long getFilialDevolucaoPrevistaId() {
        return filialDevolucaoPrevistaId;
    }

    /**
     * @param filialDevolucaoPrevistaId filial prevista para devolução
     */
    public void setFilialDevolucaoPrevistaId(Long filialDevolucaoPrevistaId) {
        this.filialDevolucaoPrevistaId = filialDevolucaoPrevistaId;
    }

    /**
     * @return grupo solicitado; A quando omitido
     */
    public Long getGrupoCarroId() {
        return grupoCarroId;
    }

    /**
     * @param grupoCarroId grupo solicitado; A quando omitido
     */
    public void setGrupoCarroId(Long grupoCarroId) {
        this.grupoCarroId = grupoCarroId;
    }

    /**
     * @return preferência opcional de modelo
     */
    public Long getModeloCarroId() {
        return modeloCarroId;
    }

    /**
     * @param modeloCarroId preferência opcional de modelo
     */
    public void setModeloCarroId(Long modeloCarroId) {
        this.modeloCarroId = modeloCarroId;
    }

    /**
     * @return horário combinado de coleta
     */
    public LocalDateTime getRetiradaPrevista() {
        return retiradaPrevista;
    }

    /**
     * @param retiradaPrevista horário combinado de coleta
     */
    public void setRetiradaPrevista(LocalDateTime retiradaPrevista) {
        this.retiradaPrevista = retiradaPrevista;
    }

    /**
     * @return horário previsto de retorno
     */
    public LocalDateTime getDevolucaoPrevista() {
        return devolucaoPrevista;
    }

    /**
     * @param devolucaoPrevista horário previsto de retorno
     */
    public void setDevolucaoPrevista(LocalDateTime devolucaoPrevista) {
        this.devolucaoPrevista = devolucaoPrevista;
    }

    /**
     * @return indica reserva garantida por cartão
     */
    public Boolean getGarantidaCartao() {
        return garantidaCartao;
    }

    /**
     * @param garantidaCartao indica reserva garantida por cartão
     */
    public void setGarantidaCartao(Boolean garantidaCartao) {
        this.garantidaCartao = garantidaCartao;
    }

    /**
     * @return estado da reserva
     */
    public StatusReserva getStatus() {
        return status;
    }

    /**
     * @param status estado da reserva
     */
    public void setStatus(StatusReserva status) {
        this.status = status;
    }

    /**
     * @return registro do pedido
     */
    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }

    /**
     * @param criadaEm registro do pedido
     */
    public void setCriadaEm(LocalDateTime criadaEm) {
        this.criadaEm = criadaEm;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Reserva outro)) {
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
        return "Reserva #" + id;
    }
}
