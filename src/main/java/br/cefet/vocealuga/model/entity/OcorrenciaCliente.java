package br.cefet.vocealuga.model.entity;

import br.cefet.vocealuga.model.entity.enums.TipoOcorrencia;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Histórico de acidentes, problemas financeiros e outros incidentes.
 * <p>
 * TransferObject correspondente à tabela {@code ocorrencia_cliente}.
 */
public class OcorrenciaCliente {

    /** Identificador da linha. */
    private Long id;
    /** Cliente envolvido. */
    private Long clienteId;
    /** Locação associada, quando houver. */
    private Long locacaoId;
    /** Classe da ocorrência. */
    private TipoOcorrencia tipo;
    /** Descrição do fato. */
    private String descricao;
    /** Momento da ocorrência. */
    private LocalDateTime dataHora;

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
     * @return cliente envolvido
     */
    public Long getClienteId() {
        return clienteId;
    }

    /**
     * @param clienteId cliente envolvido
     */
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    /**
     * @return locação associada, quando houver
     */
    public Long getLocacaoId() {
        return locacaoId;
    }

    /**
     * @param locacaoId locação associada, quando houver
     */
    public void setLocacaoId(Long locacaoId) {
        this.locacaoId = locacaoId;
    }

    /**
     * @return classe da ocorrência
     */
    public TipoOcorrencia getTipo() {
        return tipo;
    }

    /**
     * @param tipo classe da ocorrência
     */
    public void setTipo(TipoOcorrencia tipo) {
        this.tipo = tipo;
    }

    /**
     * @return descrição do fato
     */
    public String getDescricao() {
        return descricao;
    }

    /**
     * @param descricao descrição do fato
     */
    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    /**
     * @return momento da ocorrência
     */
    public LocalDateTime getDataHora() {
        return dataHora;
    }

    /**
     * @param dataHora momento da ocorrência
     */
    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OcorrenciaCliente outro)) {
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
        return "OcorrenciaCliente #" + id;
    }
}
