package br.cefet.vocealuga.model.dto.fleet;

import br.cefet.vocealuga.model.dto.admin.Filial;
import br.cefet.vocealuga.model.dto.enums.TipoTransferencia;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Evento de entrada ou mudança de propriedade entre filiais.
 * <p>
 * TransferObject correspondente à tabela {@code transferencia_carro}.
 */
public class TransferenciaCarro {

    /** Identificador da linha. */
    private Long id;
    /** Veículo movimentado. */
    private Long carroId;
    /** Origem; nula em compra. */
    private Long filialOrigemId;
    /** Filial proprietária após o evento. */
    private Long filialDestinoId;
    /** Razão da mudança de propriedade. */
    private TipoTransferencia tipo;
    /** Instante de transferência de propriedade. */
    private LocalDateTime ocorridaEm;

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
     * Obtém o valor de {@link #carroId}.
     *
     * @return veículo movimentado
     */
    public Long getCarroId() {
        return this.carroId;
    }

    /**
     * Define o valor de {@link #carroId}.
     *
     * @param carroId veículo movimentado
     */
    public void setCarroId(Long carroId) {
        this.carroId = carroId;
    }

    /**
     * Obtém o valor de {@link #filialOrigemId}.
     *
     * @return origem; nula em compra
     */
    public Long getFilialOrigemId() {
        return this.filialOrigemId;
    }

    /**
     * Define o valor de {@link #filialOrigemId}.
     *
     * @param filialOrigemId origem; nula em compra
     */
    public void setFilialOrigemId(Long filialOrigemId) {
        this.filialOrigemId = filialOrigemId;
    }

    /**
     * Obtém o valor de {@link #filialDestinoId}.
     *
     * @return filial proprietária após o evento
     */
    public Long getFilialDestinoId() {
        return this.filialDestinoId;
    }

    /**
     * Define o valor de {@link #filialDestinoId}.
     *
     * @param filialDestinoId filial proprietária após o evento
     */
    public void setFilialDestinoId(Long filialDestinoId) {
        this.filialDestinoId = filialDestinoId;
    }

    /**
     * Obtém o valor de {@link #tipo}.
     *
     * @return razão da mudança de propriedade
     */
    public TipoTransferencia getTipo() {
        return this.tipo;
    }

    /**
     * Define o valor de {@link #tipo}.
     *
     * @param tipo razão da mudança de propriedade
     */
    public void setTipo(TipoTransferencia tipo) {
        this.tipo = tipo;
    }

    /**
     * Obtém o valor de {@link #ocorridaEm}.
     *
     * @return instante de transferência de propriedade
     */
    public LocalDateTime getOcorridaEm() {
        return this.ocorridaEm;
    }

    /**
     * Define o valor de {@link #ocorridaEm}.
     *
     * @param ocorridaEm instante de transferência de propriedade
     */
    public void setOcorridaEm(LocalDateTime ocorridaEm) {
        this.ocorridaEm = ocorridaEm;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TransferenciaCarro outro)) {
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
        return "TransferenciaCarro #" + this.id;
    }
}
