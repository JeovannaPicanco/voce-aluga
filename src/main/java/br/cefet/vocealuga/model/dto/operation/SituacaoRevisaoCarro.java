package br.cefet.vocealuga.model.dto.operation;

import br.cefet.vocealuga.model.dto.fleet.Carro;
import java.time.LocalDate;

/**
 * Situação da revisão periódica de um carro, exibida nas consultas operacionais
 * de manutenção.
 */
public class SituacaoRevisaoCarro {

    /** Carro analisado. */
    private final Carro carro;
    /** "Última revisão" ou "Compra", conforme a base do cálculo. */
    private final String origemReferencia;
    /** Data da última revisão concluída ou da compra; nula se desconhecida. */
    private final LocalDate dataReferencia;
    /** Quilometragem na última revisão, ou zero se a base é a compra. */
    private final int kmReferencia;
    /** Data em que a revisão vence pelo tempo; nula se desconhecida. */
    private final LocalDate proximaData;
    /** Quilometragem em que a revisão vence. */
    private final int proximoKm;
    /** Dias até o vencimento pelo tempo (negativo se vencida); nulo se desconhecido. */
    private final Long diasRestantes;
    /** Quilômetros até o vencimento (negativo se vencida). */
    private final int kmRestantes;
    /** Resumo da situação: em dia, vencida, agendada ou em conserto. */
    private final String descricao;

    /**
     * Cria o objeto com os valores informados.
     *
     * @param carro {@link #carro}
     * @param origemReferencia {@link #origemReferencia}
     * @param dataReferencia {@link #dataReferencia}
     * @param kmReferencia {@link #kmReferencia}
     * @param proximaData {@link #proximaData}
     * @param proximoKm {@link #proximoKm}
     * @param diasRestantes {@link #diasRestantes}
     * @param kmRestantes {@link #kmRestantes}
     * @param descricao {@link #descricao}
     */
    public SituacaoRevisaoCarro(Carro carro,
                                String origemReferencia,
                                LocalDate dataReferencia,
                                int kmReferencia,
                                LocalDate proximaData,
                                int proximoKm,
                                Long diasRestantes,
                                int kmRestantes,
                                String descricao) {
        this.carro = carro;
        this.origemReferencia = origemReferencia;
        this.dataReferencia = dataReferencia;
        this.kmReferencia = kmReferencia;
        this.proximaData = proximaData;
        this.proximoKm = proximoKm;
        this.diasRestantes = diasRestantes;
        this.kmRestantes = kmRestantes;
        this.descricao = descricao;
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
     * Obtém o valor de {@link #origemReferencia}.
     *
     * @return "Última revisão" ou "Compra", conforme a base do cálculo
     */
    public String getOrigemReferencia() {
        return this.origemReferencia;
    }

    /**
     * Obtém o valor de {@link #dataReferencia}.
     *
     * @return data da última revisão concluída ou da compra; nula se desconhecida
     */
    public LocalDate getDataReferencia() {
        return this.dataReferencia;
    }

    /**
     * Obtém o valor de {@link #kmReferencia}.
     *
     * @return quilometragem na última revisão, ou zero se a base é a compra
     */
    public int getKmReferencia() {
        return this.kmReferencia;
    }

    /**
     * Obtém o valor de {@link #proximaData}.
     *
     * @return data em que a revisão vence pelo tempo; nula se desconhecida
     */
    public LocalDate getProximaData() {
        return this.proximaData;
    }

    /**
     * Obtém o valor de {@link #proximoKm}.
     *
     * @return quilometragem em que a revisão vence
     */
    public int getProximoKm() {
        return this.proximoKm;
    }

    /**
     * Obtém o valor de {@link #diasRestantes}.
     *
     * @return dias até o vencimento pelo tempo (negativo se vencida); nulo se desconhecido
     */
    public Long getDiasRestantes() {
        return this.diasRestantes;
    }

    /**
     * Obtém o valor de {@link #kmRestantes}.
     *
     * @return quilômetros até o vencimento (negativo se vencida)
     */
    public int getKmRestantes() {
        return this.kmRestantes;
    }

    /**
     * Obtém o valor de {@link #descricao}.
     *
     * @return resumo da situação: em dia, vencida, agendada ou em conserto
     */
    public String getDescricao() {
        return this.descricao;
    }
}
