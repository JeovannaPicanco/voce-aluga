package br.cefet.vocealuga.model.dto.finance;

import br.cefet.vocealuga.model.dto.enums.TipoMovimentoPontos;
import br.cefet.vocealuga.model.dto.rental.Reserva;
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
     * Obtém o valor de {@link #clienteFidelidadeId}.
     *
     * @return conta de pontos
     */
    public Long getClienteFidelidadeId() {
        return this.clienteFidelidadeId;
    }

    /**
     * Define o valor de {@link #clienteFidelidadeId}.
     *
     * @param clienteFidelidadeId conta de pontos
     */
    public void setClienteFidelidadeId(Long clienteFidelidadeId) {
        this.clienteFidelidadeId = clienteFidelidadeId;
    }

    /**
     * Obtém o valor de {@link #locacaoId}.
     *
     * @return locação de origem ou de resgate
     */
    public Long getLocacaoId() {
        return this.locacaoId;
    }

    /**
     * Define o valor de {@link #locacaoId}.
     *
     * @param locacaoId locação de origem ou de resgate
     */
    public void setLocacaoId(Long locacaoId) {
        this.locacaoId = locacaoId;
    }

    /**
     * Obtém o valor de {@link #reservaId}.
     *
     * @return reserva da locação grátis, quando houver
     */
    public Long getReservaId() {
        return this.reservaId;
    }

    /**
     * Define o valor de {@link #reservaId}.
     *
     * @param reservaId reserva da locação grátis, quando houver
     */
    public void setReservaId(Long reservaId) {
        this.reservaId = reservaId;
    }

    /**
     * Obtém o valor de {@link #tipo}.
     *
     * @return natureza da movimentação
     */
    public TipoMovimentoPontos getTipo() {
        return this.tipo;
    }

    /**
     * Define o valor de {@link #tipo}.
     *
     * @param tipo natureza da movimentação
     */
    public void setTipo(TipoMovimentoPontos tipo) {
        this.tipo = tipo;
    }

    /**
     * Obtém o valor de {@link #pontos}.
     *
     * @return crédito positivo ou débito negativo
     */
    public Integer getPontos() {
        return this.pontos;
    }

    /**
     * Define o valor de {@link #pontos}.
     *
     * @param pontos crédito positivo ou débito negativo
     */
    public void setPontos(Integer pontos) {
        this.pontos = pontos;
    }

    /**
     * Obtém o valor de {@link #ocorridoEm}.
     *
     * @return hora do evento
     */
    public LocalDateTime getOcorridoEm() {
        return this.ocorridoEm;
    }

    /**
     * Define o valor de {@link #ocorridoEm}.
     *
     * @param ocorridoEm hora do evento
     */
    public void setOcorridoEm(LocalDateTime ocorridoEm) {
        this.ocorridoEm = ocorridoEm;
    }

    /**
     * Obtém o valor de {@link #validadeEm}.
     *
     * @return validade de um lote ganho
     */
    public LocalDateTime getValidadeEm() {
        return this.validadeEm;
    }

    /**
     * Define o valor de {@link #validadeEm}.
     *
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
        return Objects.equals(this.id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public String toString() {
        return "MovimentoPontos #" + this.id;
    }
}
