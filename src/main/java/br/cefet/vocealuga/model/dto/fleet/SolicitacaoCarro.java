package br.cefet.vocealuga.model.dto.fleet;

import br.cefet.vocealuga.model.dto.enums.StatusSolicitacaoCarro;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Demanda de uma filial por carros de um grupo.
 * <p>
 * TransferObject correspondente à tabela {@code solicitacao_carro}.
 */
public class SolicitacaoCarro {

    /** Identificador da linha. */
    private Long id;
    /** Unidade que necessita dos carros. */
    private Long filialSolicitanteId;
    /** Grupo solicitado. */
    private Long grupoCarroId;
    /** Gerente responsável. */
    private Long gerenteId;
    /** Número solicitado. */
    private Integer quantidade;
    /** Momento do pedido. */
    private LocalDateTime solicitadaEm;
    /** Andamento. */
    private StatusSolicitacaoCarro status;
    /** Motivo da necessidade. */
    private String justificativa;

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
     * Obtém o valor de {@link #filialSolicitanteId}.
     *
     * @return unidade que necessita dos carros
     */
    public Long getFilialSolicitanteId() {
        return this.filialSolicitanteId;
    }

    /**
     * Define o valor de {@link #filialSolicitanteId}.
     *
     * @param filialSolicitanteId unidade que necessita dos carros
     */
    public void setFilialSolicitanteId(Long filialSolicitanteId) {
        this.filialSolicitanteId = filialSolicitanteId;
    }

    /**
     * Obtém o valor de {@link #grupoCarroId}.
     *
     * @return grupo solicitado
     */
    public Long getGrupoCarroId() {
        return this.grupoCarroId;
    }

    /**
     * Define o valor de {@link #grupoCarroId}.
     *
     * @param grupoCarroId grupo solicitado
     */
    public void setGrupoCarroId(Long grupoCarroId) {
        this.grupoCarroId = grupoCarroId;
    }

    /**
     * Obtém o valor de {@link #gerenteId}.
     *
     * @return gerente responsável
     */
    public Long getGerenteId() {
        return this.gerenteId;
    }

    /**
     * Define o valor de {@link #gerenteId}.
     *
     * @param gerenteId gerente responsável
     */
    public void setGerenteId(Long gerenteId) {
        this.gerenteId = gerenteId;
    }

    /**
     * Obtém o valor de {@link #quantidade}.
     *
     * @return número solicitado
     */
    public Integer getQuantidade() {
        return this.quantidade;
    }

    /**
     * Define o valor de {@link #quantidade}.
     *
     * @param quantidade número solicitado
     */
    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    /**
     * Obtém o valor de {@link #solicitadaEm}.
     *
     * @return momento do pedido
     */
    public LocalDateTime getSolicitadaEm() {
        return this.solicitadaEm;
    }

    /**
     * Define o valor de {@link #solicitadaEm}.
     *
     * @param solicitadaEm momento do pedido
     */
    public void setSolicitadaEm(LocalDateTime solicitadaEm) {
        this.solicitadaEm = solicitadaEm;
    }

    /**
     * Obtém o valor de {@link #status}.
     *
     * @return andamento
     */
    public StatusSolicitacaoCarro getStatus() {
        return this.status;
    }

    /**
     * Define o valor de {@link #status}.
     *
     * @param status andamento
     */
    public void setStatus(StatusSolicitacaoCarro status) {
        this.status = status;
    }

    /**
     * Obtém o valor de {@link #justificativa}.
     *
     * @return motivo da necessidade
     */
    public String getJustificativa() {
        return this.justificativa;
    }

    /**
     * Define o valor de {@link #justificativa}.
     *
     * @param justificativa motivo da necessidade
     */
    public void setJustificativa(String justificativa) {
        this.justificativa = justificativa;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SolicitacaoCarro outro)) {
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
        return "SolicitacaoCarro #" + this.id;
    }
}
