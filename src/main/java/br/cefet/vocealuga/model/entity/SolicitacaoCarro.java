package br.cefet.vocealuga.model.entity;

import br.cefet.vocealuga.model.entity.enums.StatusSolicitacaoCarro;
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
     * @return unidade que necessita dos carros
     */
    public Long getFilialSolicitanteId() {
        return filialSolicitanteId;
    }

    /**
     * @param filialSolicitanteId unidade que necessita dos carros
     */
    public void setFilialSolicitanteId(Long filialSolicitanteId) {
        this.filialSolicitanteId = filialSolicitanteId;
    }

    /**
     * @return grupo solicitado
     */
    public Long getGrupoCarroId() {
        return grupoCarroId;
    }

    /**
     * @param grupoCarroId grupo solicitado
     */
    public void setGrupoCarroId(Long grupoCarroId) {
        this.grupoCarroId = grupoCarroId;
    }

    /**
     * @return gerente responsável
     */
    public Long getGerenteId() {
        return gerenteId;
    }

    /**
     * @param gerenteId gerente responsável
     */
    public void setGerenteId(Long gerenteId) {
        this.gerenteId = gerenteId;
    }

    /**
     * @return número solicitado
     */
    public Integer getQuantidade() {
        return quantidade;
    }

    /**
     * @param quantidade número solicitado
     */
    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    /**
     * @return momento do pedido
     */
    public LocalDateTime getSolicitadaEm() {
        return solicitadaEm;
    }

    /**
     * @param solicitadaEm momento do pedido
     */
    public void setSolicitadaEm(LocalDateTime solicitadaEm) {
        this.solicitadaEm = solicitadaEm;
    }

    /**
     * @return andamento
     */
    public StatusSolicitacaoCarro getStatus() {
        return status;
    }

    /**
     * @param status andamento
     */
    public void setStatus(StatusSolicitacaoCarro status) {
        this.status = status;
    }

    /**
     * @return motivo da necessidade
     */
    public String getJustificativa() {
        return justificativa;
    }

    /**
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
        return Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "SolicitacaoCarro #" + id;
    }
}
