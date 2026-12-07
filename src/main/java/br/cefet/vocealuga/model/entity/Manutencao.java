package br.cefet.vocealuga.model.entity;

import br.cefet.vocealuga.model.entity.enums.StatusManutencao;
import br.cefet.vocealuga.model.entity.enums.TipoManutencao;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Serviço programado ou realizado em um carro, inclusive revisão periódica.
 * <p>
 * TransferObject correspondente à tabela {@code manutencao}.
 */
public class Manutencao {

    /** Identificador da linha. */
    private Long id;
    /** Carro em manutenção. */
    private Long carroId;
    /** Unidade executora. */
    private Long estacaoServicoId;
    /** Natureza do serviço. */
    private TipoManutencao tipo;
    /** Andamento. */
    private StatusManutencao status;
    /** Data e hora agendadas. */
    private LocalDateTime inicioPrevisto;
    /** Término estimado. */
    private LocalDateTime fimPrevisto;
    /** Início efetivo. */
    private LocalDateTime inicioReal;
    /** Término efetivo. */
    private LocalDateTime fimReal;
    /** Quilometragem alvo da revisão. */
    private Integer kmProgramado;
    /** Leitura ao concluir. */
    private Integer kmExecucao;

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
     * @return carro em manutenção
     */
    public Long getCarroId() {
        return this.carroId;
    }

    /**
     * Define o valor de {@link #carroId}.
     *
     * @param carroId carro em manutenção
     */
    public void setCarroId(Long carroId) {
        this.carroId = carroId;
    }

    /**
     * Obtém o valor de {@link #estacaoServicoId}.
     *
     * @return unidade executora
     */
    public Long getEstacaoServicoId() {
        return this.estacaoServicoId;
    }

    /**
     * Define o valor de {@link #estacaoServicoId}.
     *
     * @param estacaoServicoId unidade executora
     */
    public void setEstacaoServicoId(Long estacaoServicoId) {
        this.estacaoServicoId = estacaoServicoId;
    }

    /**
     * Obtém o valor de {@link #tipo}.
     *
     * @return natureza do serviço
     */
    public TipoManutencao getTipo() {
        return this.tipo;
    }

    /**
     * Define o valor de {@link #tipo}.
     *
     * @param tipo natureza do serviço
     */
    public void setTipo(TipoManutencao tipo) {
        this.tipo = tipo;
    }

    /**
     * Obtém o valor de {@link #status}.
     *
     * @return andamento
     */
    public StatusManutencao getStatus() {
        return this.status;
    }

    /**
     * Define o valor de {@link #status}.
     *
     * @param status andamento
     */
    public void setStatus(StatusManutencao status) {
        this.status = status;
    }

    /**
     * Obtém o valor de {@link #inicioPrevisto}.
     *
     * @return data e hora agendadas
     */
    public LocalDateTime getInicioPrevisto() {
        return this.inicioPrevisto;
    }

    /**
     * Define o valor de {@link #inicioPrevisto}.
     *
     * @param inicioPrevisto data e hora agendadas
     */
    public void setInicioPrevisto(LocalDateTime inicioPrevisto) {
        this.inicioPrevisto = inicioPrevisto;
    }

    /**
     * Obtém o valor de {@link #fimPrevisto}.
     *
     * @return término estimado
     */
    public LocalDateTime getFimPrevisto() {
        return this.fimPrevisto;
    }

    /**
     * Define o valor de {@link #fimPrevisto}.
     *
     * @param fimPrevisto término estimado
     */
    public void setFimPrevisto(LocalDateTime fimPrevisto) {
        this.fimPrevisto = fimPrevisto;
    }

    /**
     * Obtém o valor de {@link #inicioReal}.
     *
     * @return início efetivo
     */
    public LocalDateTime getInicioReal() {
        return this.inicioReal;
    }

    /**
     * Define o valor de {@link #inicioReal}.
     *
     * @param inicioReal início efetivo
     */
    public void setInicioReal(LocalDateTime inicioReal) {
        this.inicioReal = inicioReal;
    }

    /**
     * Obtém o valor de {@link #fimReal}.
     *
     * @return término efetivo
     */
    public LocalDateTime getFimReal() {
        return this.fimReal;
    }

    /**
     * Define o valor de {@link #fimReal}.
     *
     * @param fimReal término efetivo
     */
    public void setFimReal(LocalDateTime fimReal) {
        this.fimReal = fimReal;
    }

    /**
     * Obtém o valor de {@link #kmProgramado}.
     *
     * @return quilometragem alvo da revisão
     */
    public Integer getKmProgramado() {
        return this.kmProgramado;
    }

    /**
     * Define o valor de {@link #kmProgramado}.
     *
     * @param kmProgramado quilometragem alvo da revisão
     */
    public void setKmProgramado(Integer kmProgramado) {
        this.kmProgramado = kmProgramado;
    }

    /**
     * Obtém o valor de {@link #kmExecucao}.
     *
     * @return leitura ao concluir
     */
    public Integer getKmExecucao() {
        return this.kmExecucao;
    }

    /**
     * Define o valor de {@link #kmExecucao}.
     *
     * @param kmExecucao leitura ao concluir
     */
    public void setKmExecucao(Integer kmExecucao) {
        this.kmExecucao = kmExecucao;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Manutencao outro)) {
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
        return "Manutencao #" + this.id;
    }
}
