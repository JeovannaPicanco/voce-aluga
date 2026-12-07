package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.entity.Cliente;
import br.cefet.vocealuga.model.entity.ClienteFidelidade;

/**
 * Participante do programa de fidelidade com o saldo de pontos válidos.
 *
 * @param participacao registro do cliente no programa
 * @param cliente      dados cadastrais do cliente
 * @param saldo        pontos válidos disponíveis para resgate
 */
public record ParticipanteFidelidade(ClienteFidelidade participacao, Cliente cliente, int saldo) {
}
