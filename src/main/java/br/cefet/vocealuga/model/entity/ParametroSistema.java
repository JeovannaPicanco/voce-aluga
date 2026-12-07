package br.cefet.vocealuga.model.entity;

import java.util.Objects;

/**
 * Valores de regra de negócio configuráveis.
 * <p>
 * TransferObject correspondente à tabela {@code parametro_sistema}.
 */
public class ParametroSistema {

    /** Nome do parâmetro. */
    private String chave;
    /** Valor configurado. */
    private String valor;
    /** Finalidade do parâmetro. */
    private String descricao;

    /**
     * @return nome do parâmetro
     */
    public String getChave() {
        return chave;
    }

    /**
     * @param chave nome do parâmetro
     */
    public void setChave(String chave) {
        this.chave = chave;
    }

    /**
     * @return valor configurado
     */
    public String getValor() {
        return valor;
    }

    /**
     * @param valor valor configurado
     */
    public void setValor(String valor) {
        this.valor = valor;
    }

    /**
     * @return finalidade do parâmetro
     */
    public String getDescricao() {
        return descricao;
    }

    /**
     * @param descricao finalidade do parâmetro
     */
    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ParametroSistema outro)) {
            return false;
        }
        return Objects.equals(chave, outro.chave);
    }

    @Override
    public int hashCode() {
        return Objects.hash(chave);
    }

    @Override
    public String toString() {
        return "ParametroSistema[" + chave + "]";
    }
}
