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
     * @return filial de trabalho
     */
    public Long getFilialId() {
        return filialId;
    }

    /**
     * @param filialId filial de trabalho
     */
    public void setFilialId(Long filialId) {
        this.filialId = filialId;
    }

    /**
     * @return nome do funcionário
     */
    public String getNome() {
        return nome;
    }

    /**
     * @param nome nome do funcionário
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * @return função na operação
     */
    public PapelFuncionario getPapel() {
        return papel;
    }

    /**
     * @param papel função na operação
     */
    public void setPapel(PapelFuncionario papel) {
        this.papel = papel;
    }

    /**
     * @return situação cadastral
     */
    public Boolean getAtivo() {
        return ativo;
    }

    /**
     * @param ativo situação cadastral
     */
    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    /**
     * @return login de acesso ao sistema
     */
    public String getLogin() {
        return login;
    }

    /**
     * @param login login de acesso ao sistema
     */
    public void setLogin(String login) {
        this.login = login;
    }

    /**
     * @return hash da senha com salt
     */
    public String getSenhaHash() {
        return senhaHash;
    }

    /**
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
