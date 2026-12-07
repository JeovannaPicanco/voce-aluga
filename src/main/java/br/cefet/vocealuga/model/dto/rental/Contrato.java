package br.cefet.vocealuga.model.dto.rental;

import br.cefet.vocealuga.model.dto.enums.StatusContrato;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Instrumento da locação, com motorista principal e cartão garantidor.
 * <p>
 * TransferObject correspondente à tabela {@code contrato}.
 */
public class Contrato {

    /** Identificador da linha. */
    private Long id;
    /** Locação coberta pelo contrato. */
    private Long locacaoId;
    /** Motorista principal e signatário. */
    private Long clientePrincipalId;
    /** Cartão de um motorista autorizado. */
    private Long cartaoGarantiaId;
    /** Momento da assinatura. */
    private LocalDateTime assinadoEm;
    /** Custo estimado para a pré-autorização. */
    private BigDecimal valorEstimado;
    /** Estado contratual. */
    private StatusContrato status;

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
     * Obtém o valor de {@link #locacaoId}.
     *
     * @return locação coberta pelo contrato
     */
    public Long getLocacaoId() {
        return this.locacaoId;
    }

    /**
     * Define o valor de {@link #locacaoId}.
     *
     * @param locacaoId locação coberta pelo contrato
     */
    public void setLocacaoId(Long locacaoId) {
        this.locacaoId = locacaoId;
    }

    /**
     * Obtém o valor de {@link #clientePrincipalId}.
     *
     * @return motorista principal e signatário
     */
    public Long getClientePrincipalId() {
        return this.clientePrincipalId;
    }

    /**
     * Define o valor de {@link #clientePrincipalId}.
     *
     * @param clientePrincipalId motorista principal e signatário
     */
    public void setClientePrincipalId(Long clientePrincipalId) {
        this.clientePrincipalId = clientePrincipalId;
    }

    /**
     * Obtém o valor de {@link #cartaoGarantiaId}.
     *
     * @return cartão de um motorista autorizado
     */
    public Long getCartaoGarantiaId() {
        return this.cartaoGarantiaId;
    }

    /**
     * Define o valor de {@link #cartaoGarantiaId}.
     *
     * @param cartaoGarantiaId cartão de um motorista autorizado
     */
    public void setCartaoGarantiaId(Long cartaoGarantiaId) {
        this.cartaoGarantiaId = cartaoGarantiaId;
    }

    /**
     * Obtém o valor de {@link #assinadoEm}.
     *
     * @return momento da assinatura
     */
    public LocalDateTime getAssinadoEm() {
        return this.assinadoEm;
    }

    /**
     * Define o valor de {@link #assinadoEm}.
     *
     * @param assinadoEm momento da assinatura
     */
    public void setAssinadoEm(LocalDateTime assinadoEm) {
        this.assinadoEm = assinadoEm;
    }

    /**
     * Obtém o valor de {@link #valorEstimado}.
     *
     * @return custo estimado para a pré-autorização
     */
    public BigDecimal getValorEstimado() {
        return this.valorEstimado;
    }

    /**
     * Define o valor de {@link #valorEstimado}.
     *
     * @param valorEstimado custo estimado para a pré-autorização
     */
    public void setValorEstimado(BigDecimal valorEstimado) {
        this.valorEstimado = valorEstimado;
    }

    /**
     * Obtém o valor de {@link #status}.
     *
     * @return estado contratual
     */
    public StatusContrato getStatus() {
        return this.status;
    }

    /**
     * Define o valor de {@link #status}.
     *
     * @param status estado contratual
     */
    public void setStatus(StatusContrato status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Contrato outro)) {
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
        return "Contrato #" + this.id;
    }
}
