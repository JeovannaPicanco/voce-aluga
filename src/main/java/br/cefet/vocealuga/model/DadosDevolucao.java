package br.cefet.vocealuga.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Dados informados pelo agente ao registrar o retorno de um carro.
 *
 * @param locacaoId           locação devolvida
 * @param filialRetornoId     filial onde o carro foi entregue; qualquer filial é aceita
 * @param dataHoraRetorno     momento do retorno; nulo significa agora
 * @param kmRetorno           leitura do odômetro na devolução
 * @param condicoes           resultado da vistoria: desgaste e condições do carro
 * @param danoComReparo       indica dano ou desgaste que exige reparo
 * @param clienteResponsavel  indica que o cliente responde pelo dano
 * @param valorDano           valor estimado do dano, cobrado se o cliente for responsável
 * @param tanqueCheio         indica que o carro voltou com o tanque cheio
 * @param valorCombustivel    valor a cobrar pelo combustível faltante
 * @param acidente            relato de acidente informado pelo cliente; vazio se não houve
 */
public record DadosDevolucao(Long locacaoId,
                             Long filialRetornoId,
                             LocalDateTime dataHoraRetorno,
                             Integer kmRetorno,
                             String condicoes,
                             boolean danoComReparo,
                             boolean clienteResponsavel,
                             BigDecimal valorDano,
                             boolean tanqueCheio,
                             BigDecimal valorCombustivel,
                             String acidente) {
}
