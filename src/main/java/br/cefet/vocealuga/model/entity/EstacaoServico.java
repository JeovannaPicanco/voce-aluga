package br.cefet.vocealuga.model.entity;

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
     * @return nome da estação
     */
    public String getNome() {
        return nome;
    }

    /**
     * @param nome nome da estação
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * @return disponibilidade
     */
    public Boolean getAtiva() {
        return ativa;
    }

    /**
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
        return Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nome;
    }
}
