package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.entity.Funcionario;
import br.cefet.vocealuga.model.entity.enums.PapelFuncionario;

/**
 * Estado da sessão de uso: o funcionário autenticado.
 */
public class Sessao {

    /** Funcionário autenticado. */
    private Funcionario usuario;

    /**
     * @return funcionário autenticado, ou nulo se ninguém entrou no sistema
     */
    public Funcionario getUsuario() {
        return usuario;
    }

    /**
     * @param usuario funcionário autenticado; nulo encerra a sessão
     */
    public void setUsuario(Funcionario usuario) {
        this.usuario = usuario;
    }

    /**
     * @return {@code true} se há um funcionário autenticado
     */
    public boolean isAutenticada() {
        return usuario != null;
    }

    /**
     * @return {@code true} se o funcionário autenticado é gerente
     */
    public boolean isGerente() {
        return usuario != null && usuario.getPapel() == PapelFuncionario.GERENTE;
    }

    /**
     * @return identificador do funcionário autenticado, ou nulo
     */
    public Long getUsuarioId() {
        return usuario == null ? null : usuario.getId();
    }

    /**
     * @return filial do funcionário autenticado, ou nulo
     */
    public Long getFilialId() {
        return usuario == null ? null : usuario.getFilialId();
    }
}
