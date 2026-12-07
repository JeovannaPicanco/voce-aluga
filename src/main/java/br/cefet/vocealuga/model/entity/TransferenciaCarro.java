package br.cefet.vocealuga.model.entity;

import br.cefet.vocealuga.model.entity.enums.TipoTransferencia;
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
     * @return veículo movimentado
     */
    public Long getCarroId() {
        return carroId;
    }

    /**
     * @param carroId veículo movimentado
     */
    public void setCarroId(Long carroId) {
        this.carroId = carroId;
    }

    /**
     * @return origem; nula em compra
     */
    public Long getFilialOrigemId() {
        return filialOrigemId;
    }

    /**
     * @param filialOrigemId origem; nula em compra
     */
    public void setFilialOrigemId(Long filialOrigemId) {
        this.filialOrigemId = filialOrigemId;
    }

    /**
     * @return filial proprietária após o evento
     */
    public Long getFilialDestinoId() {
        return filialDestinoId;
    }

    /**
     * @param filialDestinoId filial proprietária após o evento
     */
    public void setFilialDestinoId(Long filialDestinoId) {
        this.filialDestinoId = filialDestinoId;
    }

    /**
     * @return razão da mudança de propriedade
     */
    public TipoTransferencia getTipo() {
        return tipo;
    }

    /**
     * @param tipo razão da mudança de propriedade
     */
    public void setTipo(TipoTransferencia tipo) {
        this.tipo = tipo;
    }

    /**
     * @return instante de transferência de propriedade
     */
    public LocalDateTime getOcorridaEm() {
        return ocorridaEm;
    }

    /**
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
        return Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "TransferenciaCarro #" + id;
    }
}
