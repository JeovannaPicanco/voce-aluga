package br.cefet.vocealuga.model.dto.fleet;

import br.cefet.vocealuga.model.dto.admin.Filial;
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
     * Obtém o valor de {@link #estacaoServicoId}.
     *
     * @return estação prestadora
     */
    public Long getEstacaoServicoId() {
        return this.estacaoServicoId;
    }

    /**
     * Define o valor de {@link #estacaoServicoId}.
     *
     * @param estacaoServicoId estação prestadora
     */
    public void setEstacaoServicoId(Long estacaoServicoId) {
        this.estacaoServicoId = estacaoServicoId;
    }

    /**
     * Obtém o valor de {@link #filialId}.
     *
     * @return filial atendida
     */
    public Long getFilialId() {
        return this.filialId;
    }

    /**
     * Define o valor de {@link #filialId}.
     *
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
        return Objects.equals(this.estacaoServicoId, outro.estacaoServicoId) && Objects.equals(this.filialId, outro.filialId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.estacaoServicoId, this.filialId);
    }

    @Override
    public String toString() {
        return "EstacaoServicoFilial[" + this.estacaoServicoId + ", " + this.filialId + "]";
    }
}
