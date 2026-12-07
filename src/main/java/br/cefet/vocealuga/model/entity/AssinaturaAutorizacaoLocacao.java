package br.cefet.vocealuga.model.entity;

import br.cefet.vocealuga.model.entity.enums.TipoAssinatura;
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
     * @return locação autorizada
     */
    public Long getLocacaoId() {
        return locacaoId;
    }

    /**
     * @param locacaoId locação autorizada
     */
    public void setLocacaoId(Long locacaoId) {
        this.locacaoId = locacaoId;
    }

    /**
     * @return motorista autorizado
     */
    public Long getClienteId() {
        return clienteId;
    }

    /**
     * @param clienteId motorista autorizado
     */
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    /**
     * @return data da assinatura
     */
    public LocalDateTime getAssinadoEm() {
        return assinadoEm;
    }

    /**
     * @param assinadoEm data da assinatura
     */
    public void setAssinadoEm(LocalDateTime assinadoEm) {
        this.assinadoEm = assinadoEm;
    }

    /**
     * @return papel do motorista
     */
    public TipoAssinatura getTipo() {
        return tipo;
    }

    /**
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
        return Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "AssinaturaAutorizacaoLocacao #" + id;
    }
}
