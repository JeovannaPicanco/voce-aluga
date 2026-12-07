package br.cefet.vocealuga.model.dto.operation;

import java.util.List;

/**
 * Dados reunidos pelo agente no balcão para entregar o carro.
 * <p>
 * Informe a reserva alocada ou a locação programada que está sendo entregue.
 */
public class DadosEntrega {

    /** Reserva alocada, quando a entrega parte de uma reserva. */
    private final Long reservaId;
    /** Locação programada, quando já existe (imediata ou de concorrente). */
    private final Long locacaoId;
    /** Clientes cadastrados que também poderão dirigir. */
    private final List<Long> motoristasAdicionaisIds;
    /** Motorista que está retirando o carro. */
    private final Long motoristaResponsavelId;
    /** Cartão de um motorista autorizado para a pré-autorização. */
    private final Long cartaoGarantidorId;
    /** Confirmação do agente de que o responsável não aparenta estar alcoolizado, drogado ou incapaz de dirigir. */
    private final boolean motoristaApto;
    /** Itens conferidos na vistoria pré-entrega. */
    private final ChecklistVistoria vistoria;
    /** Observações da vistoria, se houver. */
    private final String observacoes;

    /**
     * Cria o objeto com os valores informados.
     *
     * @param reservaId {@link #reservaId}
     * @param locacaoId {@link #locacaoId}
     * @param motoristasAdicionaisIds {@link #motoristasAdicionaisIds}
     * @param motoristaResponsavelId {@link #motoristaResponsavelId}
     * @param cartaoGarantidorId {@link #cartaoGarantidorId}
     * @param motoristaApto {@link #motoristaApto}
     * @param vistoria {@link #vistoria}
     * @param observacoes {@link #observacoes}
     */
    public DadosEntrega(Long reservaId,
                        Long locacaoId,
                        List<Long> motoristasAdicionaisIds,
                        Long motoristaResponsavelId,
                        Long cartaoGarantidorId,
                        boolean motoristaApto,
                        ChecklistVistoria vistoria,
                        String observacoes) {
        this.reservaId = reservaId;
        this.locacaoId = locacaoId;
        this.motoristasAdicionaisIds = motoristasAdicionaisIds;
        this.motoristaResponsavelId = motoristaResponsavelId;
        this.cartaoGarantidorId = cartaoGarantidorId;
        this.motoristaApto = motoristaApto;
        this.vistoria = vistoria;
        this.observacoes = observacoes;
    }

    /**
     * Obtém o valor de {@link #reservaId}.
     *
     * @return reserva alocada, quando a entrega parte de uma reserva
     */
    public Long getReservaId() {
        return this.reservaId;
    }

    /**
     * Obtém o valor de {@link #locacaoId}.
     *
     * @return locação programada, quando já existe (imediata ou de concorrente)
     */
    public Long getLocacaoId() {
        return this.locacaoId;
    }

    /**
     * Obtém o valor de {@link #motoristasAdicionaisIds}.
     *
     * @return clientes cadastrados que também poderão dirigir
     */
    public List<Long> getMotoristasAdicionaisIds() {
        return this.motoristasAdicionaisIds;
    }

    /**
     * Obtém o valor de {@link #motoristaResponsavelId}.
     *
     * @return motorista que está retirando o carro
     */
    public Long getMotoristaResponsavelId() {
        return this.motoristaResponsavelId;
    }

    /**
     * Obtém o valor de {@link #cartaoGarantidorId}.
     *
     * @return cartão de um motorista autorizado para a pré-autorização
     */
    public Long getCartaoGarantidorId() {
        return this.cartaoGarantidorId;
    }

    /**
     * Obtém o valor de {@link #motoristaApto}.
     *
     * @return confirmação do agente de que o responsável não aparenta estar alcoolizado, drogado ou incapaz de dirigir
     */
    public boolean isMotoristaApto() {
        return this.motoristaApto;
    }

    /**
     * Obtém o valor de {@link #vistoria}.
     *
     * @return itens conferidos na vistoria pré-entrega
     */
    public ChecklistVistoria getVistoria() {
        return this.vistoria;
    }

    /**
     * Obtém o valor de {@link #observacoes}.
     *
     * @return observações da vistoria, se houver
     */
    public String getObservacoes() {
        return this.observacoes;
    }
}
