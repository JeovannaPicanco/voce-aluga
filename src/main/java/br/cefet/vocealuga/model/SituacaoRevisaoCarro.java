package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.entity.Carro;
import java.time.LocalDate;

/**
 * Situação da revisão periódica de um carro, exibida nas consultas operacionais
 * de manutenção (RN29, RNF15).
 *
 * @param carro             carro analisado
 * @param origemReferencia  "Última revisão" ou "Compra", conforme a base do cálculo
 * @param dataReferencia    data da última revisão concluída ou da compra; nula se desconhecida
 * @param kmReferencia      quilometragem na última revisão, ou zero se a base é a compra
 * @param proximaData       data em que a revisão vence pelo tempo; nula se desconhecida
 * @param proximoKm         quilometragem em que a revisão vence
 * @param diasRestantes     dias até o vencimento pelo tempo (negativo se vencida); nulo se desconhecido
 * @param kmRestantes       quilômetros até o vencimento (negativo se vencida)
 * @param descricao         resumo da situação: em dia, vencida, agendada ou em conserto
 */
public record SituacaoRevisaoCarro(Carro carro, String origemReferencia, LocalDate dataReferencia, int kmReferencia,
                                   LocalDate proximaData, int proximoKm, Long diasRestantes, int kmRestantes,
                                   String descricao) {
}
