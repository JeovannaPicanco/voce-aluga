package br.cefet.vocealuga.model.dto.operation;

import java.math.BigDecimal;
import java.util.List;

/**
 * Resultado do cálculo ou do registro de uma devolução, exibido ao agente.
 */
public class ResumoDevolucao {

    /** Locação devolvida. */
    private final Long locacaoId;
    /** Nota fiscal emitida; nulo em uma simulação. */
    private final Long notaFiscalId;
    /** Número da nota fiscal; nulo em uma simulação. */
    private final String numeroNota;
    /** Parcelas da cobrança. */
    private final List<ItemCobranca> itens;
    /** Soma das parcelas. */
    private final BigDecimal total;
    /** Situações relevantes para o agente, como conserto agendado ou cobrança recusada. */
    private final List<String> avisos;

    /**
     * Cria o objeto com os valores informados.
     *
     * @param locacaoId {@link #locacaoId}
     * @param notaFiscalId {@link #notaFiscalId}
     * @param numeroNota {@link #numeroNota}
     * @param itens {@link #itens}
     * @param total {@link #total}
     * @param avisos {@link #avisos}
     */
    public ResumoDevolucao(Long locacaoId,
                           Long notaFiscalId,
                           String numeroNota,
                           List<ItemCobranca> itens,
                           BigDecimal total,
                           List<String> avisos) {
        this.locacaoId = locacaoId;
        this.notaFiscalId = notaFiscalId;
        this.numeroNota = numeroNota;
        this.itens = itens;
        this.total = total;
        this.avisos = avisos;
    }

    /**
     * Obtém o valor de {@link #locacaoId}.
     *
     * @return locação devolvida
     */
    public Long getLocacaoId() {
        return this.locacaoId;
    }

    /**
     * Obtém o valor de {@link #notaFiscalId}.
     *
     * @return nota fiscal emitida; nulo em uma simulação
     */
    public Long getNotaFiscalId() {
        return this.notaFiscalId;
    }

    /**
     * Obtém o valor de {@link #numeroNota}.
     *
     * @return número da nota fiscal; nulo em uma simulação
     */
    public String getNumeroNota() {
        return this.numeroNota;
    }

    /**
     * Obtém o valor de {@link #itens}.
     *
     * @return parcelas da cobrança
     */
    public List<ItemCobranca> getItens() {
        return this.itens;
    }

    /**
     * Obtém o valor de {@link #total}.
     *
     * @return soma das parcelas
     */
    public BigDecimal getTotal() {
        return this.total;
    }

    /**
     * Obtém o valor de {@link #avisos}.
     *
     * @return situações relevantes para o agente, como conserto agendado ou cobrança recusada
     */
    public List<String> getAvisos() {
        return this.avisos;
    }
}
