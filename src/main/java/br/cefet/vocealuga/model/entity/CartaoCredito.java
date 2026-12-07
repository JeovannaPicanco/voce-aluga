package br.cefet.vocealuga.model.entity;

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
     * @return identificador da linha
     */
    public Long getId() {
        return id;
    }

    /**
     * @param id identificador da linha
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * @return titular do cartão
     */
    public Long getClienteId() {
        return clienteId;
    }

    /**
     * @param clienteId titular do cartão
     */
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    /**
     * @return token do provedor; nunca o número integral do cartão
     */
    public String getTokenReferencia() {
        return tokenReferencia;
    }

    /**
     * @param tokenReferencia token do provedor; nunca o número integral do cartão
     */
    public void setTokenReferencia(String tokenReferencia) {
        this.tokenReferencia = tokenReferencia;
    }

    /**
     * @return quatro dígitos para identificação
     */
    public String getUltimosQuatro() {
        return ultimosQuatro;
    }

    /**
     * @param ultimosQuatro quatro dígitos para identificação
     */
    public void setUltimosQuatro(String ultimosQuatro) {
        this.ultimosQuatro = ultimosQuatro;
    }

    /**
     * @return bandeira
     */
    public String getBandeira() {
        return bandeira;
    }

    /**
     * @param bandeira bandeira
     */
    public void setBandeira(String bandeira) {
        this.bandeira = bandeira;
    }

    /**
     * @return mês de vencimento
     */
    public Integer getValidadeMes() {
        return validadeMes;
    }

    /**
     * @param validadeMes mês de vencimento
     */
    public void setValidadeMes(Integer validadeMes) {
        this.validadeMes = validadeMes;
    }

    /**
     * @return ano de vencimento
     */
    public Integer getValidadeAno() {
        return validadeAno;
    }

    /**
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
        return Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return (bandeira != null ? bandeira + " " : "") + "final " + ultimosQuatro;
    }
}
