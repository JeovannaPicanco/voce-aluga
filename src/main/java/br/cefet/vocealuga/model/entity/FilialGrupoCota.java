package br.cefet.vocealuga.model.entity;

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
     * @return filial da cota
     */
    public Long getFilialId() {
        return filialId;
    }

    /**
     * @param filialId filial da cota
     */
    public void setFilialId(Long filialId) {
        this.filialId = filialId;
    }

    /**
     * @return grupo da cota
     */
    public Long getGrupoCarroId() {
        return grupoCarroId;
    }

    /**
     * @param grupoCarroId grupo da cota
     */
    public void setGrupoCarroId(Long grupoCarroId) {
        this.grupoCarroId = grupoCarroId;
    }

    /**
     * @return quantidade alvo definida pela empresa
     */
    public Integer getCota() {
        return cota;
    }

    /**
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
        return Objects.equals(filialId, outro.filialId) && Objects.equals(grupoCarroId, outro.grupoCarroId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(filialId, grupoCarroId);
    }

    @Override
    public String toString() {
        return "FilialGrupoCota[" + filialId + ", " + grupoCarroId + "]";
    }
}
