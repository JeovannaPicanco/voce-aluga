package br.cefet.vocealuga.model.shared;

import br.cefet.vocealuga.model.dto.admin.Funcionario;
import br.cefet.vocealuga.model.dto.enums.PapelFuncionario;

/**
 * Estado da sessão de uso: o funcionário autenticado.
 */
public class Sessao {

    /** Funcionário autenticado. */
    private Funcionario usuario;

    /**
     * Obtém o valor de {@link #usuario}.
     *
     * @return funcionário autenticado, ou nulo se ninguém entrou no sistema
     */
    public Funcionario getUsuario() {
        return this.usuario;
    }

    /**
     * Define o valor de {@link #usuario}.
     *
     * @param usuario funcionário autenticado; nulo encerra a sessão
     */
    public void setUsuario(Funcionario usuario) {
        this.usuario = usuario;
    }

    /**
     * Verifica se há um funcionário autenticado.
     *
     * @return {@code true} se há um funcionário autenticado
     */
    public boolean isAutenticada() {
        return this.usuario != null;
    }

    /**
     * Verifica se o funcionário autenticado é gerente.
     *
     * @return {@code true} se o funcionário autenticado é gerente
     */
    public boolean isGerente() {
        return this.usuario != null && this.usuario.getPapel() == PapelFuncionario.GERENTE;
    }

    /**
     * Obtém identificador do funcionário autenticado, ou nulo.
     *
     * @return identificador do funcionário autenticado, ou nulo
     */
    public Long getUsuarioId() {
        return this.usuario == null ? null : this.usuario.getId();
    }

    /**
     * Obtém filial do funcionário autenticado, ou nulo.
     *
     * @return filial do funcionário autenticado, ou nulo
     */
    public Long getFilialId() {
        return this.usuario == null ? null : this.usuario.getFilialId();
    }
}
