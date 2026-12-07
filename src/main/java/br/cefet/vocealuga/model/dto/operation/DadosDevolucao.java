package br.cefet.vocealuga.model.dto.operation;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Dados informados pelo agente ao registrar o retorno de um carro.
 */
public class DadosDevolucao {

    /** Locação devolvida. */
    private final Long locacaoId;
    /** Filial onde o carro foi entregue; qualquer filial é aceita. */
    private final Long filialRetornoId;
    /** Momento do retorno; nulo significa agora. */
    private final LocalDateTime dataHoraRetorno;
    /** Leitura do odômetro na devolução. */
    private final Integer kmRetorno;
    /** Resultado da vistoria: desgaste e condições do carro. */
    private final String condicoes;
    /** Indica dano ou desgaste que exige reparo. */
    private final boolean danoComReparo;
    /** Indica que o cliente responde pelo dano. */
    private final boolean clienteResponsavel;
    /** Valor estimado do dano, cobrado se o cliente for responsável. */
    private final BigDecimal valorDano;
    /** Indica que o carro voltou com o tanque cheio. */
    private final boolean tanqueCheio;
    /** Valor a cobrar pelo combustível faltante. */
    private final BigDecimal valorCombustivel;
    /** Relato de acidente informado pelo cliente; vazio se não houve. */
    private final String acidente;

    /**
     * Cria o objeto com os valores informados.
     *
     * @param locacaoId {@link #locacaoId}
     * @param filialRetornoId {@link #filialRetornoId}
     * @param dataHoraRetorno {@link #dataHoraRetorno}
     * @param kmRetorno {@link #kmRetorno}
     * @param condicoes {@link #condicoes}
     * @param danoComReparo {@link #danoComReparo}
     * @param clienteResponsavel {@link #clienteResponsavel}
     * @param valorDano {@link #valorDano}
     * @param tanqueCheio {@link #tanqueCheio}
     * @param valorCombustivel {@link #valorCombustivel}
     * @param acidente {@link #acidente}
     */
    public DadosDevolucao(Long locacaoId,
                          Long filialRetornoId,
                          LocalDateTime dataHoraRetorno,
                          Integer kmRetorno,
                          String condicoes,
                          boolean danoComReparo,
                          boolean clienteResponsavel,
                          BigDecimal valorDano,
                          boolean tanqueCheio,
                          BigDecimal valorCombustivel,
                          String acidente) {
        this.locacaoId = locacaoId;
        this.filialRetornoId = filialRetornoId;
        this.dataHoraRetorno = dataHoraRetorno;
        this.kmRetorno = kmRetorno;
        this.condicoes = condicoes;
        this.danoComReparo = danoComReparo;
        this.clienteResponsavel = clienteResponsavel;
        this.valorDano = valorDano;
        this.tanqueCheio = tanqueCheio;
        this.valorCombustivel = valorCombustivel;
        this.acidente = acidente;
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
     * Obtém o valor de {@link #filialRetornoId}.
     *
     * @return filial onde o carro foi entregue; qualquer filial é aceita
     */
    public Long getFilialRetornoId() {
        return this.filialRetornoId;
    }

    /**
     * Obtém o valor de {@link #dataHoraRetorno}.
     *
     * @return momento do retorno; nulo significa agora
     */
    public LocalDateTime getDataHoraRetorno() {
        return this.dataHoraRetorno;
    }

    /**
     * Obtém o valor de {@link #kmRetorno}.
     *
     * @return leitura do odômetro na devolução
     */
    public Integer getKmRetorno() {
        return this.kmRetorno;
    }

    /**
     * Obtém o valor de {@link #condicoes}.
     *
     * @return resultado da vistoria: desgaste e condições do carro
     */
    public String getCondicoes() {
        return this.condicoes;
    }

    /**
     * Obtém o valor de {@link #danoComReparo}.
     *
     * @return indica dano ou desgaste que exige reparo
     */
    public boolean isDanoComReparo() {
        return this.danoComReparo;
    }

    /**
     * Obtém o valor de {@link #clienteResponsavel}.
     *
     * @return indica que o cliente responde pelo dano
     */
    public boolean isClienteResponsavel() {
        return this.clienteResponsavel;
    }

    /**
     * Obtém o valor de {@link #valorDano}.
     *
     * @return valor estimado do dano, cobrado se o cliente for responsável
     */
    public BigDecimal getValorDano() {
        return this.valorDano;
    }

    /**
     * Obtém o valor de {@link #tanqueCheio}.
     *
     * @return indica que o carro voltou com o tanque cheio
     */
    public boolean isTanqueCheio() {
        return this.tanqueCheio;
    }

    /**
     * Obtém o valor de {@link #valorCombustivel}.
     *
     * @return valor a cobrar pelo combustível faltante
     */
    public BigDecimal getValorCombustivel() {
        return this.valorCombustivel;
    }

    /**
     * Obtém o valor de {@link #acidente}.
     *
     * @return relato de acidente informado pelo cliente; vazio se não houve
     */
    public String getAcidente() {
        return this.acidente;
    }
}
