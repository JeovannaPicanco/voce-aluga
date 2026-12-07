package br.cefet.vocealuga.model.dto.rental;

import br.cefet.vocealuga.model.dto.enums.TipoAssinatura;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Vínculo assinado de cada motorista autorizado com uma locação, inclusive o principal.
 * <p>
 * TransferObject correspondente à tabela {@code assinatura_autorizacao_locacao}.
 */
public class AssinaturaAutorizacaoLocacao {

    /** Identificador da linha. */
    private Long id;
    /** Locação autorizada. */
    private Long locacaoId;
    /** Motorista autorizado. */
    private Long clienteId;
    /** Data da assinatura. */
    private LocalDateTime assinadoEm;
    /** Papel do motorista. */
    private TipoAssinatura tipo;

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
     * @return locação autorizada
     */
    public Long getLocacaoId() {
        return this.locacaoId;
    }

    /**
     * Define o valor de {@link #locacaoId}.
     *
     * @param locacaoId locação autorizada
     */
    public void setLocacaoId(Long locacaoId) {
        this.locacaoId = locacaoId;
    }

    /**
     * Obtém o valor de {@link #clienteId}.
     *
     * @return motorista autorizado
     */
    public Long getClienteId() {
        return this.clienteId;
    }

    /**
     * Define o valor de {@link #clienteId}.
     *
     * @param clienteId motorista autorizado
     */
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    /**
     * Obtém o valor de {@link #assinadoEm}.
     *
     * @return data da assinatura
     */
    public LocalDateTime getAssinadoEm() {
        return this.assinadoEm;
    }

    /**
     * Define o valor de {@link #assinadoEm}.
     *
     * @param assinadoEm data da assinatura
     */
    public void setAssinadoEm(LocalDateTime assinadoEm) {
        this.assinadoEm = assinadoEm;
    }

    /**
     * Obtém o valor de {@link #tipo}.
     *
     * @return papel do motorista
     */
    public TipoAssinatura getTipo() {
        return this.tipo;
    }

    /**
     * Define o valor de {@link #tipo}.
     *
     * @param tipo papel do motorista
     */
    public void setTipo(TipoAssinatura tipo) {
        this.tipo = tipo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AssinaturaAutorizacaoLocacao outro)) {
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
        return "AssinaturaAutorizacaoLocacao #" + this.id;
    }
}
