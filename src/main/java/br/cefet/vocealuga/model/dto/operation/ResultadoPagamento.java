package br.cefet.vocealuga.model.dto.operation;

import br.cefet.vocealuga.model.dto.finance.Pagamento;
import java.math.BigDecimal;

/**
 * Resultado de um pagamento aceito.
 */
public class ResultadoPagamento {

    /** Pagamento confirmado. */
    private final Pagamento pagamento;
    /** Valor que ainda falta pagar. */
    private final BigDecimal saldoRestante;
    /** Indica que o pagamento quitou a nota e encerrou a locação. */
    private final boolean locacaoEncerrada;

    /**
     * Cria o objeto com os valores informados.
     *
     * @param pagamento {@link #pagamento}
     * @param saldoRestante {@link #saldoRestante}
     * @param locacaoEncerrada {@link #locacaoEncerrada}
     */
    public ResultadoPagamento(Pagamento pagamento, BigDecimal saldoRestante, boolean locacaoEncerrada) {
        this.pagamento = pagamento;
        this.saldoRestante = saldoRestante;
        this.locacaoEncerrada = locacaoEncerrada;
    }

    /**
     * Obtém o valor de {@link #pagamento}.
     *
     * @return pagamento confirmado
     */
    public Pagamento getPagamento() {
        return this.pagamento;
    }

    /**
     * Obtém o valor de {@link #saldoRestante}.
     *
     * @return valor que ainda falta pagar
     */
    public BigDecimal getSaldoRestante() {
        return this.saldoRestante;
    }

    /**
     * Obtém o valor de {@link #locacaoEncerrada}.
     *
     * @return indica que o pagamento quitou a nota e encerrou a locação
     */
    public boolean isLocacaoEncerrada() {
        return this.locacaoEncerrada;
    }
}
