package br.cefet.vocealuga.model.entity;

import br.cefet.vocealuga.model.entity.enums.TipoMovimentoPontos;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Livro razão de pontos ganhos, usados, expirados ou ajustados.
 * <p>
 * TransferObject correspondente à tabela {@code movimento_pontos}.
 */
public class MovimentoPontos {

    /** Identificador da linha. */
    private Long id;
    /** Conta de pontos. */
    private Long clienteFidelidadeId;
    /** Locação de origem ou de resgate. */
    private Long locacaoId;
    /** Reserva da locação grátis, quando houver. */
    private Long reservaId;
    /** Natureza da movimentação. */
    private TipoMovimentoPontos tipo;
    /** Crédito positivo ou débito negativo. */
    private Integer pontos;
    /** Hora do evento. */
    private LocalDateTime ocorridoEm;
    /** Validade de um lote ganho. */
    private LocalDateTime validadeEm;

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
     * @return conta de pontos
     */
    public Long getClienteFidelidadeId() {
        return clienteFidelidadeId;
    }

    /**
     * @param clienteFidelidadeId conta de pontos
     */
    public void setClienteFidelidadeId(Long clienteFidelidadeId) {
        this.clienteFidelidadeId = clienteFidelidadeId;
    }

    /**
     * @return locação de origem ou de resgate
     */
    public Long getLocacaoId() {
        return locacaoId;
    }

    /**
     * @param locacaoId locação de origem ou de resgate
     */
    public void setLocacaoId(Long locacaoId) {
        this.locacaoId = locacaoId;
    }

    /**
     * @return reserva da locação grátis, quando houver
     */
    public Long getReservaId() {
        return reservaId;
    }

    /**
     * @param reservaId reserva da locação grátis, quando houver
     */
    public void setReservaId(Long reservaId) {
        this.reservaId = reservaId;
    }

    /**
     * @return natureza da movimentação
     */
    public TipoMovimentoPontos getTipo() {
        return tipo;
    }

    /**
     * @param tipo natureza da movimentação
     */
    public void setTipo(TipoMovimentoPontos tipo) {
        this.tipo = tipo;
    }

    /**
     * @return crédito positivo ou débito negativo
     */
    public Integer getPontos() {
        return pontos;
    }

    /**
     * @param pontos crédito positivo ou débito negativo
     */
    public void setPontos(Integer pontos) {
        this.pontos = pontos;
    }

    /**
     * @return hora do evento
     */
    public LocalDateTime getOcorridoEm() {
        return ocorridoEm;
    }

    /**
     * @param ocorridoEm hora do evento
     */
    public void setOcorridoEm(LocalDateTime ocorridoEm) {
        this.ocorridoEm = ocorridoEm;
    }

    /**
     * @return validade de um lote ganho
     */
    public LocalDateTime getValidadeEm() {
        return validadeEm;
    }

    /**
     * @param validadeEm validade de um lote ganho
     */
    public void setValidadeEm(LocalDateTime validadeEm) {
        this.validadeEm = validadeEm;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MovimentoPontos outro)) {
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
        return "MovimentoPontos #" + id;
    }
}
