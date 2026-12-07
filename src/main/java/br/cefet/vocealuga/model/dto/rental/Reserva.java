package br.cefet.vocealuga.model.dto.rental;

import br.cefet.vocealuga.model.dto.admin.Filial;
import br.cefet.vocealuga.model.dto.customer.Cliente;
import br.cefet.vocealuga.model.dto.enums.StatusReserva;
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
     * @return cliente solicitante
     */
    public Long getClienteId() {
        return this.clienteId;
    }

    /**
     * Define o valor de {@link #clienteId}.
     *
     * @param clienteId cliente solicitante
     */
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    /**
     * Obtém o valor de {@link #filialRetiradaId}.
     *
     * @return filial prevista para retirada
     */
    public Long getFilialRetiradaId() {
        return this.filialRetiradaId;
    }

    /**
     * Define o valor de {@link #filialRetiradaId}.
     *
     * @param filialRetiradaId filial prevista para retirada
     */
    public void setFilialRetiradaId(Long filialRetiradaId) {
        this.filialRetiradaId = filialRetiradaId;
    }

    /**
     * Obtém o valor de {@link #filialDevolucaoPrevistaId}.
     *
     * @return filial prevista para devolução
     */
    public Long getFilialDevolucaoPrevistaId() {
        return this.filialDevolucaoPrevistaId;
    }

    /**
     * Define o valor de {@link #filialDevolucaoPrevistaId}.
     *
     * @param filialDevolucaoPrevistaId filial prevista para devolução
     */
    public void setFilialDevolucaoPrevistaId(Long filialDevolucaoPrevistaId) {
        this.filialDevolucaoPrevistaId = filialDevolucaoPrevistaId;
    }

    /**
     * Obtém o valor de {@link #grupoCarroId}.
     *
     * @return grupo solicitado; A quando omitido
     */
    public Long getGrupoCarroId() {
        return this.grupoCarroId;
    }

    /**
     * Define o valor de {@link #grupoCarroId}.
     *
     * @param grupoCarroId grupo solicitado; A quando omitido
     */
    public void setGrupoCarroId(Long grupoCarroId) {
        this.grupoCarroId = grupoCarroId;
    }

    /**
     * Obtém o valor de {@link #modeloCarroId}.
     *
     * @return preferência opcional de modelo
     */
    public Long getModeloCarroId() {
        return this.modeloCarroId;
    }

    /**
     * Define o valor de {@link #modeloCarroId}.
     *
     * @param modeloCarroId preferência opcional de modelo
     */
    public void setModeloCarroId(Long modeloCarroId) {
        this.modeloCarroId = modeloCarroId;
    }

    /**
     * Obtém o valor de {@link #retiradaPrevista}.
     *
     * @return horário combinado de coleta
     */
    public LocalDateTime getRetiradaPrevista() {
        return this.retiradaPrevista;
    }

    /**
     * Define o valor de {@link #retiradaPrevista}.
     *
     * @param retiradaPrevista horário combinado de coleta
     */
    public void setRetiradaPrevista(LocalDateTime retiradaPrevista) {
        this.retiradaPrevista = retiradaPrevista;
    }

    /**
     * Obtém o valor de {@link #devolucaoPrevista}.
     *
     * @return horário previsto de retorno
     */
    public LocalDateTime getDevolucaoPrevista() {
        return this.devolucaoPrevista;
    }

    /**
     * Define o valor de {@link #devolucaoPrevista}.
     *
     * @param devolucaoPrevista horário previsto de retorno
     */
    public void setDevolucaoPrevista(LocalDateTime devolucaoPrevista) {
        this.devolucaoPrevista = devolucaoPrevista;
    }

    /**
     * Obtém o valor de {@link #garantidaCartao}.
     *
     * @return indica reserva garantida por cartão
     */
    public Boolean getGarantidaCartao() {
        return this.garantidaCartao;
    }

    /**
     * Define o valor de {@link #garantidaCartao}.
     *
     * @param garantidaCartao indica reserva garantida por cartão
     */
    public void setGarantidaCartao(Boolean garantidaCartao) {
        this.garantidaCartao = garantidaCartao;
    }

    /**
     * Obtém o valor de {@link #status}.
     *
     * @return estado da reserva
     */
    public StatusReserva getStatus() {
        return this.status;
    }

    /**
     * Define o valor de {@link #status}.
     *
     * @param status estado da reserva
     */
    public void setStatus(StatusReserva status) {
        this.status = status;
    }

    /**
     * Obtém o valor de {@link #criadaEm}.
     *
     * @return registro do pedido
     */
    public LocalDateTime getCriadaEm() {
        return this.criadaEm;
    }

    /**
     * Define o valor de {@link #criadaEm}.
     *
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
        return Objects.equals(this.id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public String toString() {
        return "Reserva #" + this.id;
    }
}
