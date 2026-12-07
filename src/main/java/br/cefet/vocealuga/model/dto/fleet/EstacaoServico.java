package br.cefet.vocealuga.model.dto.fleet;

import java.util.Objects;

/**
 * Local que executa revisão ou reparo de veículos.
 * <p>
 * TransferObject correspondente à tabela {@code estacao_servico}.
 */
public class EstacaoServico {

    /** Identificador da linha. */
    private Long id;
    /** Nome da estação. */
    private String nome;
    /** Disponibilidade. */
    private Boolean ativa;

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
     * Obtém o valor de {@link #nome}.
     *
     * @return nome da estação
     */
    public String getNome() {
        return this.nome;
    }

    /**
     * Define o valor de {@link #nome}.
     *
     * @param nome nome da estação
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * Obtém o valor de {@link #ativa}.
     *
     * @return disponibilidade
     */
    public Boolean getAtiva() {
        return this.ativa;
    }

    /**
     * Define o valor de {@link #ativa}.
     *
     * @param ativa disponibilidade
     */
    public void setAtiva(Boolean ativa) {
        this.ativa = ativa;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof EstacaoServico outro)) {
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
        return this.nome;
    }
}
