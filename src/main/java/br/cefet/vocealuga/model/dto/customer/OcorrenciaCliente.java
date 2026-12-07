package br.cefet.vocealuga.model.dto.customer;

import br.cefet.vocealuga.model.dto.enums.TipoOcorrencia;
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
     * Obtém o valor de {@link #clienteId}.
     *
     * @return cliente envolvido
     */
    public Long getClienteId() {
        return this.clienteId;
    }

    /**
     * Define o valor de {@link #clienteId}.
     *
     * @param clienteId cliente envolvido
     */
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    /**
     * Obtém o valor de {@link #locacaoId}.
     *
     * @return locação associada, quando houver
     */
    public Long getLocacaoId() {
        return this.locacaoId;
    }

    /**
     * Define o valor de {@link #locacaoId}.
     *
     * @param locacaoId locação associada, quando houver
     */
    public void setLocacaoId(Long locacaoId) {
        this.locacaoId = locacaoId;
    }

    /**
     * Obtém o valor de {@link #tipo}.
     *
     * @return classe da ocorrência
     */
    public TipoOcorrencia getTipo() {
        return this.tipo;
    }

    /**
     * Define o valor de {@link #tipo}.
     *
     * @param tipo classe da ocorrência
     */
    public void setTipo(TipoOcorrencia tipo) {
        this.tipo = tipo;
    }

    /**
     * Obtém o valor de {@link #descricao}.
     *
     * @return descrição do fato
     */
    public String getDescricao() {
        return this.descricao;
    }

    /**
     * Define o valor de {@link #descricao}.
     *
     * @param descricao descrição do fato
     */
    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    /**
     * Obtém o valor de {@link #dataHora}.
     *
     * @return momento da ocorrência
     */
    public LocalDateTime getDataHora() {
        return this.dataHora;
    }

    /**
     * Define o valor de {@link #dataHora}.
     *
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
        return Objects.equals(this.id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public String toString() {
        return "OcorrenciaCliente #" + this.id;
    }
}
