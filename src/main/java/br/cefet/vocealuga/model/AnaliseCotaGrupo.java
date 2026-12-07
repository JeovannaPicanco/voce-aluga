package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.entity.GrupoCarro;

/**
 * Comparação entre o estoque e a cota de um grupo em uma filial (RN33, diagrama 14).
 *
 * @param grupo        grupo analisado
 * @param cota         quantidade alvo definida para o grupo na filial
 * @param estoque      carros próprios não vendidos de propriedade da filial
 * @param ajuste       carros a acrescentar (positivo) ou retirar (negativo) para voltar à margem
 * @param recomendacao ação sugerida ao gerente
 */
public record AnaliseCotaGrupo(GrupoCarro grupo, int cota, int estoque, int ajuste, String recomendacao) {
}
