package br.cefet.vocealuga.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * Resultado do cálculo ou do registro de uma devolução, exibido ao agente.
 *
 * @param locacaoId    locação devolvida
 * @param notaFiscalId nota fiscal emitida; nulo em uma simulação
 * @param numeroNota   número da nota fiscal; nulo em uma simulação
 * @param itens        parcelas da cobrança
 * @param total        soma das parcelas
 * @param avisos       situações relevantes para o agente, como conserto agendado ou cobrança recusada
 */
public record ResumoDevolucao(Long locacaoId,
                              Long notaFiscalId,
                              String numeroNota,
                              List<ItemCobranca> itens,
                              BigDecimal total,
                              List<String> avisos) {
}
