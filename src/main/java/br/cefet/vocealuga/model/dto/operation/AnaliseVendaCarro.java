package br.cefet.vocealuga.model.dto.operation;

import br.cefet.vocealuga.model.dto.fleet.Carro;
import java.time.LocalDate;

/**
 * Resultado da análise de venda de um carro.
 */
public class AnaliseVendaCarro {

    /** Carro analisado. */
    private final Carro carro;
    /** Data da compra; nula se não houver registro de compra. */
    private final LocalDate compradoEm;
    /** Meses desde a compra; nulo se a data de compra é desconhecida. */
    private final Long mesesUso;
    /** {@code true} se o carro atingiu a idade ou a quilometragem de venda. */
    private final boolean elegivel;
    /** Explicação do resultado. */
    private final String motivo;

    /**
     * Cria o objeto com os valores informados.
     *
     * @param carro {@link #carro}
     * @param compradoEm {@link #compradoEm}
     * @param mesesUso {@link #mesesUso}
     * @param elegivel {@link #elegivel}
     * @param motivo {@link #motivo}
     */
    public AnaliseVendaCarro(Carro carro, LocalDate compradoEm, Long mesesUso, boolean elegivel, String motivo) {
        this.carro = carro;
        this.compradoEm = compradoEm;
        this.mesesUso = mesesUso;
        this.elegivel = elegivel;
        this.motivo = motivo;
    }

    /**
     * Obtém o valor de {@link #carro}.
     *
     * @return carro analisado
     */
    public Carro getCarro() {
        return this.carro;
    }

    /**
     * Obtém o valor de {@link #compradoEm}.
     *
     * @return data da compra; nula se não houver registro de compra
     */
    public LocalDate getCompradoEm() {
        return this.compradoEm;
    }

    /**
     * Obtém o valor de {@link #mesesUso}.
     *
     * @return meses desde a compra; nulo se a data de compra é desconhecida
     */
    public Long getMesesUso() {
        return this.mesesUso;
    }

    /**
     * Obtém o valor de {@link #elegivel}.
     *
     * @return {@code true} se o carro atingiu a idade ou a quilometragem de venda
     */
    public boolean isElegivel() {
        return this.elegivel;
    }

    /**
     * Obtém o valor de {@link #motivo}.
     *
     * @return explicação do resultado
     */
    public String getMotivo() {
        return this.motivo;
    }
}
