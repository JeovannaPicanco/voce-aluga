package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.entity.Carro;
import java.time.LocalDate;

/**
 * Resultado da análise de venda de um carro (RN32, diagrama 13).
 *
 * @param carro      carro analisado
 * @param compradoEm data da compra; nula se não houver registro de compra
 * @param mesesUso   meses desde a compra; nulo se a data de compra é desconhecida
 * @param elegivel   {@code true} se o carro atingiu a idade ou a quilometragem de venda
 * @param motivo     explicação do resultado
 */
public record AnaliseVendaCarro(Carro carro, LocalDate compradoEm, Long mesesUso, boolean elegivel, String motivo) {
}
