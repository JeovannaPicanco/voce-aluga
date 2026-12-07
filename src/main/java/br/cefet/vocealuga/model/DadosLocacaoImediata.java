package br.cefet.vocealuga.model;

import java.time.LocalDateTime;

/**
 * Dados informados pelo agente para registrar uma locação imediata, sem reserva (RF02).
 * <p>
 * A retirada é sempre o momento do registro.
 *
 * @param clienteId          cliente que será o motorista principal
 * @param filialRetiradaId   filial da retirada; nulo usa a filial do agente
 * @param filialDevolucaoId  filial combinada para a devolução; nula usa a filial da retirada
 * @param grupoCarroId       grupo requisitado
 * @param devolucaoPrevista  data e hora previstas para a devolução
 * @param cartaoGarantidorId cartão do cliente que garante a locação
 */
public record DadosLocacaoImediata(Long clienteId, Long filialRetiradaId, Long filialDevolucaoId,
                                   Long grupoCarroId, LocalDateTime devolucaoPrevista, Long cartaoGarantidorId) {
}
