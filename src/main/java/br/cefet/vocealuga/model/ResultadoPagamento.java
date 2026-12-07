package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.entity.Pagamento;
import java.math.BigDecimal;

/**
 * Resultado de um pagamento aceito.
 *
 * @param pagamento        pagamento confirmado
 * @param saldoRestante    valor que ainda falta pagar
 * @param locacaoEncerrada indica que o pagamento quitou a nota e encerrou a locação
 */
public record ResultadoPagamento(Pagamento pagamento, BigDecimal saldoRestante, boolean locacaoEncerrada) {
}
