package br.cefet.vocealuga.model.dto.operation;

import br.cefet.vocealuga.model.dto.enums.TipoItemNotaFiscal;
import java.math.BigDecimal;

/**
 * Parcela calculada da cobrança de uma locação, antes ou depois de gravada na nota fiscal.
 */
public class ItemCobranca {

    /** Classificação da parcela. */
    private final TipoItemNotaFiscal tipo;
    /** Texto exibido ao cliente. */
    private final String descricao;
    /** Valor da parcela. */
    private final BigDecimal valor;
    /** Indica se a parcela pode ser paga com pontos; só o custo básico pode. */
    private final boolean elegivelPontos;

    /**
     * Cria o objeto com os valores informados.
     *
     * @param tipo {@link #tipo}
     * @param descricao {@link #descricao}
     * @param valor {@link #valor}
     * @param elegivelPontos {@link #elegivelPontos}
     */
    public ItemCobranca(TipoItemNotaFiscal tipo, String descricao, BigDecimal valor, boolean elegivelPontos) {
        this.tipo = tipo;
        this.descricao = descricao;
        this.valor = valor;
        this.elegivelPontos = elegivelPontos;
    }

    /**
     * Obtém o valor de {@link #tipo}.
     *
     * @return classificação da parcela
     */
    public TipoItemNotaFiscal getTipo() {
        return this.tipo;
    }

    /**
     * Obtém o valor de {@link #descricao}.
     *
     * @return texto exibido ao cliente
     */
    public String getDescricao() {
        return this.descricao;
    }

    /**
     * Obtém o valor de {@link #valor}.
     *
     * @return valor da parcela
     */
    public BigDecimal getValor() {
        return this.valor;
    }

    /**
     * Obtém o valor de {@link #elegivelPontos}.
     *
     * @return indica se a parcela pode ser paga com pontos; só o custo básico pode
     */
    public boolean isElegivelPontos() {
        return this.elegivelPontos;
    }
}
