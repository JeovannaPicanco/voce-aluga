package br.cefet.vocealuga.model.dto.admin;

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
     * Obtém o valor de {@link #chave}.
     *
     * @return nome do parâmetro
     */
    public String getChave() {
        return this.chave;
    }

    /**
     * Define o valor de {@link #chave}.
     *
     * @param chave nome do parâmetro
     */
    public void setChave(String chave) {
        this.chave = chave;
    }

    /**
     * Obtém o valor de {@link #valor}.
     *
     * @return valor configurado
     */
    public String getValor() {
        return this.valor;
    }

    /**
     * Define o valor de {@link #valor}.
     *
     * @param valor valor configurado
     */
    public void setValor(String valor) {
        this.valor = valor;
    }

    /**
     * Obtém o valor de {@link #descricao}.
     *
     * @return finalidade do parâmetro
     */
    public String getDescricao() {
        return this.descricao;
    }

    /**
     * Define o valor de {@link #descricao}.
     *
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
        return Objects.equals(this.chave, outro.chave);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.chave);
    }

    @Override
    public String toString() {
        return "ParametroSistema[" + this.chave + "]";
    }
}
