package br.cefet.vocealuga.model.dto.operation;

import br.cefet.vocealuga.model.dto.finance.NotaFiscal;
import br.cefet.vocealuga.model.dto.rental.Locacao;
import java.math.BigDecimal;

/**
 * Situação de pagamento da nota fiscal de uma locação.
 */
public class SituacaoFinanceira {

    /** Nota fiscal da locação. */
    private final NotaFiscal nota;
    /** Locação faturada. */
    private final Locacao locacao;
    /** Nome do motorista principal, responsável pelo pagamento. */
    private final String cliente;
    /** Valor total da nota. */
    private final BigDecimal total;
    /** Soma dos pagamentos confirmados. */
    private final BigDecimal pago;
    /** Parte do custo básico paga com pontos de fidelidade. */
    private final BigDecimal pontos;
    /** Valor que ainda falta pagar. */
    private final BigDecimal saldo;

    /**
     * Cria o objeto com os valores informados.
     *
     * @param nota {@link #nota}
     * @param locacao {@link #locacao}
     * @param cliente {@link #cliente}
     * @param total {@link #total}
     * @param pago {@link #pago}
     * @param pontos {@link #pontos}
     * @param saldo {@link #saldo}
     */
    public SituacaoFinanceira(NotaFiscal nota,
                              Locacao locacao,
                              String cliente,
                              BigDecimal total,
                              BigDecimal pago,
                              BigDecimal pontos,
                              BigDecimal saldo) {
        this.nota = nota;
        this.locacao = locacao;
        this.cliente = cliente;
        this.total = total;
        this.pago = pago;
        this.pontos = pontos;
        this.saldo = saldo;
    }

    /**
     * Obtém o valor de {@link #nota}.
     *
     * @return nota fiscal da locação
     */
    public NotaFiscal getNota() {
        return this.nota;
    }

    /**
     * Obtém o valor de {@link #locacao}.
     *
     * @return locação faturada
     */
    public Locacao getLocacao() {
        return this.locacao;
    }

    /**
     * Obtém o valor de {@link #cliente}.
     *
     * @return nome do motorista principal, responsável pelo pagamento
     */
    public String getCliente() {
        return this.cliente;
    }

    /**
     * Obtém o valor de {@link #total}.
     *
     * @return valor total da nota
     */
    public BigDecimal getTotal() {
        return this.total;
    }

    /**
     * Obtém o valor de {@link #pago}.
     *
     * @return soma dos pagamentos confirmados
     */
    public BigDecimal getPago() {
        return this.pago;
    }

    /**
     * Obtém o valor de {@link #pontos}.
     *
     * @return parte do custo básico paga com pontos de fidelidade
     */
    public BigDecimal getPontos() {
        return this.pontos;
    }

    /**
     * Obtém o valor de {@link #saldo}.
     *
     * @return valor que ainda falta pagar
     */
    public BigDecimal getSaldo() {
        return this.saldo;
    }

    /**
     * Verifica se não há mais nada a pagar.
     *
     * @return {@code true} se não há mais nada a pagar
     */
    public boolean quitada() {
        return this.saldo.signum() <= 0;
    }
}
