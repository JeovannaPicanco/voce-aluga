package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.entity.Locacao;
import br.cefet.vocealuga.model.entity.NotaFiscal;
import java.math.BigDecimal;

/**
 * Situação de pagamento da nota fiscal de uma locação.
 *
 * @param nota    nota fiscal da locação
 * @param locacao locação faturada
 * @param cliente nome do motorista principal, responsável pelo pagamento
 * @param total   valor total da nota
 * @param pago    soma dos pagamentos confirmados
 * @param pontos  parte do custo básico paga com pontos de fidelidade
 * @param saldo   valor que ainda falta pagar
 */
public record SituacaoFinanceira(NotaFiscal nota,
                                 Locacao locacao,
                                 String cliente,
                                 BigDecimal total,
                                 BigDecimal pago,
                                 BigDecimal pontos,
                                 BigDecimal saldo) {

    /**
     * Verifica se não há mais nada a pagar.
     *
     * @return {@code true} se não há mais nada a pagar
     */
    public boolean quitada() {
        return this.saldo.signum() <= 0;
    }
}
