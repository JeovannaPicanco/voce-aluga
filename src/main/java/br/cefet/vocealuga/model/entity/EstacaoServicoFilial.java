package br.cefet.vocealuga.model.entity;

import java.util.Objects;

/**
 * Associação entre estação e filiais que ela atende.
 * <p>
 * TransferObject correspondente à tabela {@code estacao_servico_filial}.
 */
public class EstacaoServicoFilial {

    /** Estação prestadora. */
    private Long estacaoServicoId;
    /** Filial atendida. */
    private Long filialId;

    /**
     * @return estação prestadora
     */
    public Long getEstacaoServicoId() {
        return estacaoServicoId;
    }

    /**
     * @param estacaoServicoId estação prestadora
     */
    public void setEstacaoServicoId(Long estacaoServicoId) {
        this.estacaoServicoId = estacaoServicoId;
    }

    /**
     * @return filial atendida
     */
    public Long getFilialId() {
        return filialId;
    }

    /**
     * @param filialId filial atendida
     */
    public void setFilialId(Long filialId) {
        this.filialId = filialId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof EstacaoServicoFilial outro)) {
            return false;
        }
        return Objects.equals(estacaoServicoId, outro.estacaoServicoId) && Objects.equals(filialId, outro.filialId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(estacaoServicoId, filialId);
    }

    @Override
    public String toString() {
        return "EstacaoServicoFilial[" + estacaoServicoId + ", " + filialId + "]";
    }
}
