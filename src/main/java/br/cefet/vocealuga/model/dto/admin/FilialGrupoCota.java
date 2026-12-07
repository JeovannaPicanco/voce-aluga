package br.cefet.vocealuga.model.dto.admin;

import java.util.Objects;

/**
 * Cota definida para um grupo em uma filial.
 * <p>
 * TransferObject correspondente à tabela {@code filial_grupo_cota}.
 */
public class FilialGrupoCota {

    /** Filial da cota. */
    private Long filialId;
    /** Grupo da cota. */
    private Long grupoCarroId;
    /** Quantidade alvo definida pela empresa. */
    private Integer cota;

    /**
     * Obtém o valor de {@link #filialId}.
     *
     * @return filial da cota
     */
    public Long getFilialId() {
        return this.filialId;
    }

    /**
     * Define o valor de {@link #filialId}.
     *
     * @param filialId filial da cota
     */
    public void setFilialId(Long filialId) {
        this.filialId = filialId;
    }

    /**
     * Obtém o valor de {@link #grupoCarroId}.
     *
     * @return grupo da cota
     */
    public Long getGrupoCarroId() {
        return this.grupoCarroId;
    }

    /**
     * Define o valor de {@link #grupoCarroId}.
     *
     * @param grupoCarroId grupo da cota
     */
    public void setGrupoCarroId(Long grupoCarroId) {
        this.grupoCarroId = grupoCarroId;
    }

    /**
     * Obtém o valor de {@link #cota}.
     *
     * @return quantidade alvo definida pela empresa
     */
    public Integer getCota() {
        return this.cota;
    }

    /**
     * Define o valor de {@link #cota}.
     *
     * @param cota quantidade alvo definida pela empresa
     */
    public void setCota(Integer cota) {
        this.cota = cota;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof FilialGrupoCota outro)) {
            return false;
        }
        return Objects.equals(this.filialId, outro.filialId) && Objects.equals(this.grupoCarroId, outro.grupoCarroId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.filialId, this.grupoCarroId);
    }

    @Override
    public String toString() {
        return "FilialGrupoCota[" + this.filialId + ", " + this.grupoCarroId + "]";
    }
}
