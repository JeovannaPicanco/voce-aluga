package br.cefet.vocealuga.model.entity;

import br.cefet.vocealuga.model.entity.enums.OrigemCarro;
import br.cefet.vocealuga.model.entity.enums.StatusCarro;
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
     * @return modelo e, por consequência, grupo
     */
    public Long getModeloCarroId() {
        return modeloCarroId;
    }

    /**
     * @param modeloCarroId modelo e, por consequência, grupo
     */
    public void setModeloCarroId(Long modeloCarroId) {
        this.modeloCarroId = modeloCarroId;
    }

    /**
     * @return identificação do veículo
     */
    public String getPlaca() {
        return placa;
    }

    /**
     * @param placa identificação do veículo
     */
    public void setPlaca(String placa) {
        this.placa = placa;
    }

    /**
     * @return identificação de fabricação
     */
    public String getChassi() {
        return chassi;
    }

    /**
     * @param chassi identificação de fabricação
     */
    public void setChassi(String chassi) {
        this.chassi = chassi;
    }

    /**
     * @return classificação do veículo
     */
    public OrigemCarro getOrigem() {
        return origem;
    }

    /**
     * @param origem classificação do veículo
     */
    public void setOrigem(OrigemCarro origem) {
        this.origem = origem;
    }

    /**
     * @return filial proprietária, quando o veículo é próprio
     */
    public Long getFilialProprietariaId() {
        return filialProprietariaId;
    }

    /**
     * @param filialProprietariaId filial proprietária, quando o veículo é próprio
     */
    public void setFilialProprietariaId(Long filialProprietariaId) {
        this.filialProprietariaId = filialProprietariaId;
    }

    /**
     * @return filial onde está fisicamente presente; nulo em trânsito ou locação
     */
    public Long getFilialPresencaId() {
        return filialPresencaId;
    }

    /**
     * @param filialPresencaId filial onde está fisicamente presente; nulo em trânsito ou locação
     */
    public void setFilialPresencaId(Long filialPresencaId) {
        this.filialPresencaId = filialPresencaId;
    }

    /**
     * @return última leitura consolidada
     */
    public Integer getQuilometragemAtual() {
        return quilometragemAtual;
    }

    /**
     * @param quilometragemAtual última leitura consolidada
     */
    public void setQuilometragemAtual(Integer quilometragemAtual) {
        this.quilometragemAtual = quilometragemAtual;
    }

    /**
     * @return situação operacional atual
     */
    public StatusCarro getStatus() {
        return status;
    }

    /**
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
        return Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return (placa != null ? placa : "Carro #" + id);
    }
}
