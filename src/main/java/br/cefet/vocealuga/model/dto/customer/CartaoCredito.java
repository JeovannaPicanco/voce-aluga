package br.cefet.vocealuga.model.dto.customer;

import java.util.Objects;

/**
 * Referência segura ao cartão de um cliente.
 * <p>
 * TransferObject correspondente à tabela {@code cartao_credito}.
 */
public class CartaoCredito {

    /** Identificador da linha. */
    private Long id;
    /** Titular do cartão. */
    private Long clienteId;
    /** Token do provedor; nunca o número integral do cartão. */
    private String tokenReferencia;
    /** Quatro dígitos para identificação. */
    private String ultimosQuatro;
    /** Bandeira. */
    private String bandeira;
    /** Mês de vencimento. */
    private Integer validadeMes;
    /** Ano de vencimento. */
    private Integer validadeAno;

    /**
     * Obtém o valor de {@link #id}.
     *
     * @return identificador da linha
     */
    public Long getId() {
        return this.id;
    }

    /**
     * Define o valor de {@link #id}.
     *
     * @param id identificador da linha
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Obtém o valor de {@link #clienteId}.
     *
     * @return titular do cartão
     */
    public Long getClienteId() {
        return this.clienteId;
    }

    /**
     * Define o valor de {@link #clienteId}.
     *
     * @param clienteId titular do cartão
     */
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    /**
     * Obtém o valor de {@link #tokenReferencia}.
     *
     * @return token do provedor; nunca o número integral do cartão
     */
    public String getTokenReferencia() {
        return this.tokenReferencia;
    }

    /**
     * Define o valor de {@link #tokenReferencia}.
     *
     * @param tokenReferencia token do provedor; nunca o número integral do cartão
     */
    public void setTokenReferencia(String tokenReferencia) {
        this.tokenReferencia = tokenReferencia;
    }

    /**
     * Obtém o valor de {@link #ultimosQuatro}.
     *
     * @return quatro dígitos para identificação
     */
    public String getUltimosQuatro() {
        return this.ultimosQuatro;
    }

    /**
     * Define o valor de {@link #ultimosQuatro}.
     *
     * @param ultimosQuatro quatro dígitos para identificação
     */
    public void setUltimosQuatro(String ultimosQuatro) {
        this.ultimosQuatro = ultimosQuatro;
    }

    /**
     * Obtém o valor de {@link #bandeira}.
     *
     * @return bandeira
     */
    public String getBandeira() {
        return this.bandeira;
    }

    /**
     * Define o valor de {@link #bandeira}.
     *
     * @param bandeira bandeira
     */
    public void setBandeira(String bandeira) {
        this.bandeira = bandeira;
    }

    /**
     * Obtém o valor de {@link #validadeMes}.
     *
     * @return mês de vencimento
     */
    public Integer getValidadeMes() {
        return this.validadeMes;
    }

    /**
     * Define o valor de {@link #validadeMes}.
     *
     * @param validadeMes mês de vencimento
     */
    public void setValidadeMes(Integer validadeMes) {
        this.validadeMes = validadeMes;
    }

    /**
     * Obtém o valor de {@link #validadeAno}.
     *
     * @return ano de vencimento
     */
    public Integer getValidadeAno() {
        return this.validadeAno;
    }

    /**
     * Define o valor de {@link #validadeAno}.
     *
     * @param validadeAno ano de vencimento
     */
    public void setValidadeAno(Integer validadeAno) {
        this.validadeAno = validadeAno;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CartaoCredito outro)) {
            return false;
        }
        return Objects.equals(this.id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public String toString() {
        return (this.bandeira != null ? this.bandeira + " " : "") + "final " + this.ultimosQuatro;
    }
}
