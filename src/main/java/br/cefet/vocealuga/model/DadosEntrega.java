package br.cefet.vocealuga.model;

import java.util.List;

/**
 * Dados reunidos pelo agente no balcão para entregar o carro (diagrama 05).
 * <p>
 * Informe a reserva alocada ou a locação programada que está sendo entregue.
 *
 * @param reservaId              reserva alocada, quando a entrega parte de uma reserva
 * @param locacaoId              locação programada, quando já existe (imediata ou de concorrente)
 * @param motoristasAdicionaisIds clientes cadastrados que também poderão dirigir (RF31)
 * @param motoristaResponsavelId motorista que está retirando o carro
 * @param cartaoGarantidorId     cartão de um motorista autorizado para a pré-autorização (RN25)
 * @param motoristaApto          confirmação do agente de que o responsável não aparenta estar
 *                               alcoolizado, drogado ou incapaz de dirigir (RN26)
 * @param vistoria               itens conferidos na vistoria pré-entrega (RF44)
 * @param observacoes            observações da vistoria, se houver
 */
public record DadosEntrega(Long reservaId, Long locacaoId, List<Long> motoristasAdicionaisIds,
                           Long motoristaResponsavelId, Long cartaoGarantidorId, boolean motoristaApto,
                           ChecklistVistoria vistoria, String observacoes) {
}
