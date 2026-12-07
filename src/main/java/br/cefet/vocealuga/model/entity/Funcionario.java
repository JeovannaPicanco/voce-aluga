package br.cefet.vocealuga.model.entity;

import br.cefet.vocealuga.model.entity.enums.PapelFuncionario;
import java.util.Objects;

/**
 * Pessoa vinculada a uma filial, com papel de gerente ou agente de locação.
 * <p>
 * TransferObject correspondente à tabela {@code funcionario}.
 */
public class Funcionario {

    /** Identificador da linha. */
    private Long id;
    /** Filial de trabalho. */
    private Long filialId;
    /** Nome do funcionário. */
    private String nome;
    /** Função na operação. */
    private PapelFuncionario papel;
    /** Situação cadastral. */
    private Boolean ativo;
    /** Login de acesso ao sistema. */
    private String login;
    /** Hash da senha com salt. */
    private String senhaHash;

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
     * Obtém o valor de {@link #filialId}.
     *
     * @return filial de trabalho
     */
    public Long getFilialId() {
        return this.filialId;
    }

    /**
     * Define o valor de {@link #filialId}.
     *
     * @param filialId filial de trabalho
     */
    public void setFilialId(Long filialId) {
        this.filialId = filialId;
    }

    /**
     * Obtém o valor de {@link #nome}.
     *
     * @return nome do funcionário
     */
    public String getNome() {
        return this.nome;
    }

    /**
     * Define o valor de {@link #nome}.
     *
     * @param nome nome do funcionário
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * Obtém o valor de {@link #papel}.
     *
     * @return função na operação
     */
    public PapelFuncionario getPapel() {
        return this.papel;
    }

    /**
     * Define o valor de {@link #papel}.
     *
     * @param papel função na operação
     */
    public void setPapel(PapelFuncionario papel) {
        this.papel = papel;
    }

    /**
     * Obtém o valor de {@link #ativo}.
     *
     * @return situação cadastral
     */
    public Boolean getAtivo() {
        return this.ativo;
    }

    /**
     * Define o valor de {@link #ativo}.
     *
     * @param ativo situação cadastral
     */
    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    /**
     * Obtém o valor de {@link #login}.
     *
     * @return login de acesso ao sistema
     */
    public String getLogin() {
        return this.login;
    }

    /**
     * Define o valor de {@link #login}.
     *
     * @param login login de acesso ao sistema
     */
    public void setLogin(String login) {
        this.login = login;
    }

    /**
     * Obtém o valor de {@link #senhaHash}.
     *
     * @return hash da senha com salt
     */
    public String getSenhaHash() {
        return this.senhaHash;
    }

    /**
     * Define o valor de {@link #senhaHash}.
     *
     * @param senhaHash hash da senha com salt
     */
    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Funcionario outro)) {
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
