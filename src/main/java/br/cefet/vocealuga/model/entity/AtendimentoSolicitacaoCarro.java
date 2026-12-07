package br.cefet.vocealuga.model.entity;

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
     * @return pedido atendido
     */
    public Long getSolicitacaoCarroId() {
        return solicitacaoCarroId;
    }

    /**
     * @param solicitacaoCarroId pedido atendido
     */
    public void setSolicitacaoCarroId(Long solicitacaoCarroId) {
        this.solicitacaoCarroId = solicitacaoCarroId;
    }

    /**
     * @return movimentação correspondente
     */
    public Long getTransferenciaCarroId() {
        return transferenciaCarroId;
    }

    /**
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
        return Objects.equals(solicitacaoCarroId, outro.solicitacaoCarroId) && Objects.equals(transferenciaCarroId, outro.transferenciaCarroId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(solicitacaoCarroId, transferenciaCarroId);
    }

    @Override
    public String toString() {
        return "AtendimentoSolicitacaoCarro[" + solicitacaoCarroId + ", " + transferenciaCarroId + "]";
    }
}
