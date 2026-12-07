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
     * @return carro em manutenção
     */
    public Long getCarroId() {
        return carroId;
    }

    /**
     * @param carroId carro em manutenção
     */
    public void setCarroId(Long carroId) {
        this.carroId = carroId;
    }

    /**
     * @return unidade executora
     */
    public Long getEstacaoServicoId() {
        return estacaoServicoId;
    }

    /**
     * @param estacaoServicoId unidade executora
     */
    public void setEstacaoServicoId(Long estacaoServicoId) {
        this.estacaoServicoId = estacaoServicoId;
    }

    /**
     * @return natureza do serviço
     */
    public TipoManutencao getTipo() {
        return tipo;
    }

    /**
     * @param tipo natureza do serviço
     */
    public void setTipo(TipoManutencao tipo) {
        this.tipo = tipo;
    }

    /**
     * @return andamento
     */
    public StatusManutencao getStatus() {
        return status;
    }

    /**
     * @param status andamento
     */
    public void setStatus(StatusManutencao status) {
        this.status = status;
    }

    /**
     * @return data e hora agendadas
     */
    public LocalDateTime getInicioPrevisto() {
        return inicioPrevisto;
    }

    /**
     * @param inicioPrevisto data e hora agendadas
     */
    public void setInicioPrevisto(LocalDateTime inicioPrevisto) {
        this.inicioPrevisto = inicioPrevisto;
    }

    /**
     * @return término estimado
     */
    public LocalDateTime getFimPrevisto() {
        return fimPrevisto;
    }

    /**
     * @param fimPrevisto término estimado
     */
    public void setFimPrevisto(LocalDateTime fimPrevisto) {
        this.fimPrevisto = fimPrevisto;
    }

    /**
     * @return início efetivo
     */
    public LocalDateTime getInicioReal() {
        return inicioReal;
    }

    /**
     * @param inicioReal início efetivo
     */
    public void setInicioReal(LocalDateTime inicioReal) {
        this.inicioReal = inicioReal;
    }

    /**
     * @return término efetivo
     */
    public LocalDateTime getFimReal() {
        return fimReal;
    }

    /**
     * @param fimReal término efetivo
     */
    public void setFimReal(LocalDateTime fimReal) {
        this.fimReal = fimReal;
    }

    /**
     * @return quilometragem alvo da revisão
     */
    public Integer getKmProgramado() {
        return kmProgramado;
    }

    /**
     * @param kmProgramado quilometragem alvo da revisão
     */
    public void setKmProgramado(Integer kmProgramado) {
        this.kmProgramado = kmProgramado;
    }

    /**
     * @return leitura ao concluir
     */
    public Integer getKmExecucao() {
        return kmExecucao;
    }

    /**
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
        return Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Manutencao #" + id;
    }
}
