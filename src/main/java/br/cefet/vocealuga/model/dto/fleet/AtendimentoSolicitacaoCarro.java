package br.cefet.vocealuga.model.dto.fleet;

import java.util.Objects;

/**
 * Associação opcional entre uma solicitação e a transferência que a atendeu.
 * <p>
 * TransferObject correspondente à tabela {@code atendimento_solicitacao_carro}.
 */
public class AtendimentoSolicitacaoCarro {

    /** Pedido atendido. */
    private Long solicitacaoCarroId;
    /** Movimentação correspondente. */
    private Long transferenciaCarroId;

    /**
     * Obtém o valor de {@link #solicitacaoCarroId}.
     *
     * @return pedido atendido
     */
    public Long getSolicitacaoCarroId() {
        return this.solicitacaoCarroId;
    }

    /**
     * Define o valor de {@link #solicitacaoCarroId}.
     *
     * @param solicitacaoCarroId pedido atendido
     */
    public void setSolicitacaoCarroId(Long solicitacaoCarroId) {
        this.solicitacaoCarroId = solicitacaoCarroId;
    }

    /**
     * Obtém o valor de {@link #transferenciaCarroId}.
     *
     * @return movimentação correspondente
     */
    public Long getTransferenciaCarroId() {
        return this.transferenciaCarroId;
    }

    /**
     * Define o valor de {@link #transferenciaCarroId}.
     *
     * @param transferenciaCarroId movimentação correspondente
     */
    public void setTransferenciaCarroId(Long transferenciaCarroId) {
        this.transferenciaCarroId = transferenciaCarroId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AtendimentoSolicitacaoCarro outro)) {
            return false;
        }
        return Objects.equals(this.solicitacaoCarroId, outro.solicitacaoCarroId) && Objects.equals(this.transferenciaCarroId, outro.transferenciaCarroId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.solicitacaoCarroId, this.transferenciaCarroId);
    }

    @Override
    public String toString() {
        return "AtendimentoSolicitacaoCarro[" + this.solicitacaoCarroId + ", " + this.transferenciaCarroId + "]";
    }
}
