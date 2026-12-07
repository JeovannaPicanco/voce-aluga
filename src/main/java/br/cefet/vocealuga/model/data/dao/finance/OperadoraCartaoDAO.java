package br.cefet.vocealuga.model.data.dao.finance;

import br.cefet.vocealuga.model.data.dao.RespostaOperadora;
import br.cefet.vocealuga.model.dto.customer.CartaoCredito;
import java.math.BigDecimal;

/**
 * Comunicação com a operadora de cartão de crédito.
 * <p>
 * A Você Aluga não processa pagamentos por cartão; apenas solicita à
 * operadora a reserva de crédito, a captura e as cobranças, e registra o resultado.
 */
public interface OperadoraCartaoDAO {

    /**
     * Solicita a reserva de um valor no limite do cartão.
     *
     * @param cartao cartão garantidor
     * @param valor  valor a reservar
     * @return resposta da operadora
     */
    RespostaOperadora solicitarPreAutorizacao(CartaoCredito cartao, BigDecimal valor);

    /**
     * Libera uma reserva de crédito feita anteriormente.
     *
     * @param codigoReferencia identificação da pré-autorização na operadora
     * @return {@code true} se a operadora confirmou o cancelamento
     */
    boolean cancelarPreAutorizacao(String codigoReferencia);

    /**
     * Efetiva a cobrança de um valor sobre uma pré-autorização existente.
     *
     * @param codigoReferencia identificação da pré-autorização na operadora
     * @param valor            valor a capturar
     * @return {@code true} se a captura foi aceita
     */
    boolean capturar(String codigoReferencia, BigDecimal valor);

    /**
     * Lança uma cobrança direta no cartão.
     *
     * @param cartao    cartão a cobrar
     * @param valor     valor da cobrança
     * @param descricao motivo exibido na fatura
     * @return resposta da operadora
     */
    RespostaOperadora cobrar(CartaoCredito cartao, BigDecimal valor, String descricao);
}
