package br.cefet.vocealuga.model.dto.fleet;

import br.cefet.vocealuga.model.dto.admin.Filial;
import br.cefet.vocealuga.model.dto.enums.OrigemCarro;
import br.cefet.vocealuga.model.dto.enums.StatusCarro;
import java.util.Objects;

/**
 * Veículo conhecido pelo sistema, próprio ou obtido de concorrente.
 * <p>
 * TransferObject correspondente à tabela {@code carro}.
 */
public class Carro {

    /** Identificador da linha. */
    private Long id;
    /** Modelo e, por consequência, grupo. */
    private Long modeloCarroId;
    /** Identificação do veículo. */
    private String placa;
    /** Identificação de fabricação. */
    private String chassi;
    /** Classificação do veículo. */
    private OrigemCarro origem;
    /** Filial proprietária, quando o veículo é próprio. */
    private Long filialProprietariaId;
    /** Filial onde está fisicamente presente; nulo em trânsito ou locação. */
    private Long filialPresencaId;
    /** Última leitura consolidada. */
    private Integer quilometragemAtual;
    /** Situação operacional atual. */
    private StatusCarro status;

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
     * Obtém o valor de {@link #modeloCarroId}.
     *
     * @return modelo e, por consequência, grupo
     */
    public Long getModeloCarroId() {
        return this.modeloCarroId;
    }

    /**
     * Define o valor de {@link #modeloCarroId}.
     *
     * @param modeloCarroId modelo e, por consequência, grupo
     */
    public void setModeloCarroId(Long modeloCarroId) {
        this.modeloCarroId = modeloCarroId;
    }

    /**
     * Obtém o valor de {@link #placa}.
     *
     * @return identificação do veículo
     */
    public String getPlaca() {
        return this.placa;
    }

    /**
     * Define o valor de {@link #placa}.
     *
     * @param placa identificação do veículo
     */
    public void setPlaca(String placa) {
        this.placa = placa;
    }

    /**
     * Obtém o valor de {@link #chassi}.
     *
     * @return identificação de fabricação
     */
    public String getChassi() {
        return this.chassi;
    }

    /**
     * Define o valor de {@link #chassi}.
     *
     * @param chassi identificação de fabricação
     */
    public void setChassi(String chassi) {
        this.chassi = chassi;
    }

    /**
     * Obtém o valor de {@link #origem}.
     *
     * @return classificação do veículo
     */
    public OrigemCarro getOrigem() {
        return this.origem;
    }

    /**
     * Define o valor de {@link #origem}.
     *
     * @param origem classificação do veículo
     */
    public void setOrigem(OrigemCarro origem) {
        this.origem = origem;
    }

    /**
     * Obtém o valor de {@link #filialProprietariaId}.
     *
     * @return filial proprietária, quando o veículo é próprio
     */
    public Long getFilialProprietariaId() {
        return this.filialProprietariaId;
    }

    /**
     * Define o valor de {@link #filialProprietariaId}.
     *
     * @param filialProprietariaId filial proprietária, quando o veículo é próprio
     */
    public void setFilialProprietariaId(Long filialProprietariaId) {
        this.filialProprietariaId = filialProprietariaId;
    }

    /**
     * Obtém o valor de {@link #filialPresencaId}.
     *
     * @return filial onde está fisicamente presente; nulo em trânsito ou locação
     */
    public Long getFilialPresencaId() {
        return this.filialPresencaId;
    }

    /**
     * Define o valor de {@link #filialPresencaId}.
     *
     * @param filialPresencaId filial onde está fisicamente presente; nulo em trânsito ou locação
     */
    public void setFilialPresencaId(Long filialPresencaId) {
        this.filialPresencaId = filialPresencaId;
    }

    /**
     * Obtém o valor de {@link #quilometragemAtual}.
     *
     * @return última leitura consolidada
     */
    public Integer getQuilometragemAtual() {
        return this.quilometragemAtual;
    }

    /**
     * Define o valor de {@link #quilometragemAtual}.
     *
     * @param quilometragemAtual última leitura consolidada
     */
    public void setQuilometragemAtual(Integer quilometragemAtual) {
        this.quilometragemAtual = quilometragemAtual;
    }

    /**
     * Obtém o valor de {@link #status}.
     *
     * @return situação operacional atual
     */
    public StatusCarro getStatus() {
        return this.status;
    }

    /**
     * Define o valor de {@link #status}.
     *
     * @param status situação operacional atual
     */
    public void setStatus(StatusCarro status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Carro outro)) {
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
        return (this.placa != null ? this.placa : "Carro #" + this.id);
    }
}
