package br.cefet.vocealuga.model.dto.rental;

import br.cefet.vocealuga.model.dto.enums.StatusExtensao;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Pedido de ampliação do prazo da locação e sua decisão.
 * <p>
 * TransferObject correspondente à tabela {@code solicitacao_extensao_locacao}.
 */
public class SolicitacaoExtensaoLocacao {

    /** Identificador da linha. */
    private Long id;
    /** Locação afetada. */
    private Long locacaoId;
    /** Prazo vigente antes da decisão. */
    private LocalDateTime devolucaoAnterior;
    /** Novo prazo pedido. */
    private LocalDateTime devolucaoSolicitada;
    /** Hora do contato. */
    private LocalDateTime solicitadaEm;
    /** Hora da decisão. */
    private LocalDateTime decididaEm;
    /** Resultado. */
    private StatusExtensao status;
    /** Justificativa se recusada. */
    private String motivoRecusa;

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
     * Obtém o valor de {@link #locacaoId}.
     *
     * @return locação afetada
     */
    public Long getLocacaoId() {
        return this.locacaoId;
    }

    /**
     * Define o valor de {@link #locacaoId}.
     *
     * @param locacaoId locação afetada
     */
    public void setLocacaoId(Long locacaoId) {
        this.locacaoId = locacaoId;
    }

    /**
     * Obtém o valor de {@link #devolucaoAnterior}.
     *
     * @return prazo vigente antes da decisão
     */
    public LocalDateTime getDevolucaoAnterior() {
        return this.devolucaoAnterior;
    }

    /**
     * Define o valor de {@link #devolucaoAnterior}.
     *
     * @param devolucaoAnterior prazo vigente antes da decisão
     */
    public void setDevolucaoAnterior(LocalDateTime devolucaoAnterior) {
        this.devolucaoAnterior = devolucaoAnterior;
    }

    /**
     * Obtém o valor de {@link #devolucaoSolicitada}.
     *
     * @return novo prazo pedido
     */
    public LocalDateTime getDevolucaoSolicitada() {
        return this.devolucaoSolicitada;
    }

    /**
     * Define o valor de {@link #devolucaoSolicitada}.
     *
     * @param devolucaoSolicitada novo prazo pedido
     */
    public void setDevolucaoSolicitada(LocalDateTime devolucaoSolicitada) {
        this.devolucaoSolicitada = devolucaoSolicitada;
    }

    /**
     * Obtém o valor de {@link #solicitadaEm}.
     *
     * @return hora do contato
     */
    public LocalDateTime getSolicitadaEm() {
        return this.solicitadaEm;
    }

    /**
     * Define o valor de {@link #solicitadaEm}.
     *
     * @param solicitadaEm hora do contato
     */
    public void setSolicitadaEm(LocalDateTime solicitadaEm) {
        this.solicitadaEm = solicitadaEm;
    }

    /**
     * Obtém o valor de {@link #decididaEm}.
     *
     * @return hora da decisão
     */
    public LocalDateTime getDecididaEm() {
        return this.decididaEm;
    }

    /**
     * Define o valor de {@link #decididaEm}.
     *
     * @param decididaEm hora da decisão
     */
    public void setDecididaEm(LocalDateTime decididaEm) {
        this.decididaEm = decididaEm;
    }

    /**
     * Obtém o valor de {@link #status}.
     *
     * @return resultado
     */
    public StatusExtensao getStatus() {
        return this.status;
    }

    /**
     * Define o valor de {@link #status}.
     *
     * @param status resultado
     */
    public void setStatus(StatusExtensao status) {
        this.status = status;
    }

    /**
     * Obtém o valor de {@link #motivoRecusa}.
     *
     * @return justificativa se recusada
     */
    public String getMotivoRecusa() {
        return this.motivoRecusa;
    }

    /**
     * Define o valor de {@link #motivoRecusa}.
     *
     * @param motivoRecusa justificativa se recusada
     */
    public void setMotivoRecusa(String motivoRecusa) {
        this.motivoRecusa = motivoRecusa;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SolicitacaoExtensaoLocacao outro)) {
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
        return "SolicitacaoExtensaoLocacao #" + this.id;
    }
}
