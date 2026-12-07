package br.cefet.vocealuga.model.entity;

import br.cefet.vocealuga.model.entity.enums.StatusContrato;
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
     * @return locação coberta pelo contrato
     */
    public Long getLocacaoId() {
        return locacaoId;
    }

    /**
     * @param locacaoId locação coberta pelo contrato
     */
    public void setLocacaoId(Long locacaoId) {
        this.locacaoId = locacaoId;
    }

    /**
     * @return motorista principal e signatário
     */
    public Long getClientePrincipalId() {
        return clientePrincipalId;
    }

    /**
     * @param clientePrincipalId motorista principal e signatário
     */
    public void setClientePrincipalId(Long clientePrincipalId) {
        this.clientePrincipalId = clientePrincipalId;
    }

    /**
     * @return cartão de um motorista autorizado
     */
    public Long getCartaoGarantiaId() {
        return cartaoGarantiaId;
    }

    /**
     * @param cartaoGarantiaId cartão de um motorista autorizado
     */
    public void setCartaoGarantiaId(Long cartaoGarantiaId) {
        this.cartaoGarantiaId = cartaoGarantiaId;
    }

    /**
     * @return momento da assinatura
     */
    public LocalDateTime getAssinadoEm() {
        return assinadoEm;
    }

    /**
     * @param assinadoEm momento da assinatura
     */
    public void setAssinadoEm(LocalDateTime assinadoEm) {
        this.assinadoEm = assinadoEm;
    }

    /**
     * @return custo estimado para a pré-autorização
     */
    public BigDecimal getValorEstimado() {
        return valorEstimado;
    }

    /**
     * @param valorEstimado custo estimado para a pré-autorização
     */
    public void setValorEstimado(BigDecimal valorEstimado) {
        this.valorEstimado = valorEstimado;
    }

    /**
     * @return estado contratual
     */
    public StatusContrato getStatus() {
        return status;
    }

    /**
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
        return Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Contrato #" + id;
    }
}
