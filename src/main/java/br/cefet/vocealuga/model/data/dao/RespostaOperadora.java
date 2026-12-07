package br.cefet.vocealuga.model.data.dao;

/**
 * Resposta da operadora de cartão a uma solicitação de crédito.
 *
 * @param aprovada          indica se a operadora aceitou a operação
 * @param codigoReferencia  identificação da operação na operadora; nulo quando negada
 * @param mensagem          texto devolvido pela operadora
 */
public record RespostaOperadora(boolean aprovada, String codigoReferencia, String mensagem) {
}
