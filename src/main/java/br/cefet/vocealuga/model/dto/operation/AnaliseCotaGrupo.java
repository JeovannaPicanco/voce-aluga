package br.cefet.vocealuga.model.dto.operation;

import br.cefet.vocealuga.model.dto.fleet.GrupoCarro;

/**
 * Comparação entre o estoque e a cota de um grupo em uma filial.
 */
public class AnaliseCotaGrupo {

    /** Grupo analisado. */
    private final GrupoCarro grupo;
    /** Quantidade alvo definida para o grupo na filial. */
    private final int cota;
    /** Carros próprios não vendidos de propriedade da filial. */
    private final int estoque;
    /** Carros a acrescentar (positivo) ou retirar (negativo) para voltar à margem. */
    private final int ajuste;
    /** Ação sugerida ao gerente. */
    private final String recomendacao;

    /**
     * Cria o objeto com os valores informados.
     *
     * @param grupo {@link #grupo}
     * @param cota {@link #cota}
     * @param estoque {@link #estoque}
     * @param ajuste {@link #ajuste}
     * @param recomendacao {@link #recomendacao}
     */
    public AnaliseCotaGrupo(GrupoCarro grupo, int cota, int estoque, int ajuste, String recomendacao) {
        this.grupo = grupo;
        this.cota = cota;
        this.estoque = estoque;
        this.ajuste = ajuste;
        this.recomendacao = recomendacao;
    }

    /**
     * Obtém o valor de {@link #grupo}.
     *
     * @return grupo analisado
     */
    public GrupoCarro getGrupo() {
        return this.grupo;
    }

    /**
     * Obtém o valor de {@link #cota}.
     *
     * @return quantidade alvo definida para o grupo na filial
     */
    public int getCota() {
        return this.cota;
    }

    /**
     * Obtém o valor de {@link #estoque}.
     *
     * @return carros próprios não vendidos de propriedade da filial
     */
    public int getEstoque() {
        return this.estoque;
    }

    /**
     * Obtém o valor de {@link #ajuste}.
     *
     * @return carros a acrescentar (positivo) ou retirar (negativo) para voltar à margem
     */
    public int getAjuste() {
        return this.ajuste;
    }

    /**
     * Obtém o valor de {@link #recomendacao}.
     *
     * @return ação sugerida ao gerente
     */
    public String getRecomendacao() {
        return this.recomendacao;
    }
}
