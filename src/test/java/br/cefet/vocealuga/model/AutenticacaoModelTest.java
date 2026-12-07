package br.cefet.vocealuga.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import br.cefet.vocealuga.model.dto.admin.Funcionario;
import br.cefet.vocealuga.model.dto.enums.PapelFuncionario;
import br.cefet.vocealuga.model.shared.RegraNegocioException;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Testes de {@link AutenticacaoModel}: acesso ao sistema (RNF01) e perfis (RNF02).
 */
class AutenticacaoModelTest {

    /** Ambiente com DAOs simulados. */
    private Cenario cenario;
    /** Model em teste. */
    private AutenticacaoModel model;

    /**
     * Monta o cenário com uma sessão vazia antes de cada teste.
     */
    @BeforeEach
    void preparar() {
    /** Ambiente com DAOs simulados. */
        cenario = new Cenario();
        cenario.sessao.setUsuario(null);
    /** Model em teste. */
        model = new AutenticacaoModel(cenario.daos, cenario.relogio, cenario.sessao);
    }

    /**
     * @param ativo situação cadastral do funcionário
     * @return gerente com login "gerente" e senha "123456"
     */
    private Funcionario funcionario(boolean ativo) {
        Funcionario funcionario = new Funcionario();
        funcionario.setId(1L);
        funcionario.setNome("Gerente");
        funcionario.setPapel(PapelFuncionario.GERENTE);
        funcionario.setAtivo(ativo);
        funcionario.setLogin("gerente");
        funcionario.setSenhaHash(AutenticacaoModel.gerarHash("123456"));
        return funcionario;
    }

    /**
     * Login e senha corretos autenticam e registram o gerente na sessão.
     */
    @Test
    @DisplayName("CT-AUT-01: login e senha corretos autenticam e registram o gerente na sessão")
    void autenticaComSenhaCorreta() {
        when(cenario.funcionarioDAO.buscarPorLogin("gerente")).thenReturn(Optional.of(funcionario(true)));

        model.entrar("gerente", "123456");

        assertTrue(cenario.sessao.isAutenticada());
        assertTrue(cenario.sessao.isGerente());
    }

    /**
     * Senha incorreta é recusada sem revelar qual dado está errado.
     */
    @Test
    @DisplayName("CT-AUT-02: senha incorreta é recusada sem revelar qual dado está errado")
    void recusaSenhaIncorreta() {
        when(cenario.funcionarioDAO.buscarPorLogin("gerente")).thenReturn(Optional.of(funcionario(true)));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.entrar("gerente", "000000"));

        assertEquals("Login ou senha inválidos.", erro.getMessage());
        assertFalse(cenario.sessao.isAutenticada());
    }

    /**
     * Login inexistente é recusado com a mesma mensagem.
     */
    @Test
    @DisplayName("CT-AUT-03: login inexistente é recusado com a mesma mensagem")
    void recusaLoginInexistente() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.entrar("ninguem", "123456"));

        assertEquals("Login ou senha inválidos.", erro.getMessage());
    }

    /**
     * Funcionário inativo não acessa o sistema.
     */
    @Test
    @DisplayName("CT-AUT-04: funcionário inativo não acessa o sistema")
    void recusaFuncionarioInativo() {
        when(cenario.funcionarioDAO.buscarPorLogin("gerente")).thenReturn(Optional.of(funcionario(false)));

        assertThrows(RegraNegocioException.class, () -> model.entrar("gerente", "123456"));
        assertFalse(cenario.sessao.isAutenticada());
    }

    /**
     * Sair encerra a sessão.
     */
    @Test
    @DisplayName("CT-AUT-05: sair encerra a sessão")
    void sairEncerraSessao() {
        when(cenario.funcionarioDAO.buscarPorLogin("gerente")).thenReturn(Optional.of(funcionario(true)));
        model.entrar("gerente", "123456");

        model.sair();

        assertNull(cenario.sessao.getUsuario());
    }

    /**
     * O hash usa salt aleatório e não guarda a senha em texto.
     */
    @Test
    @DisplayName("CT-AUT-06: o hash usa salt aleatório e não guarda a senha em texto")
    void hashComSalt() {
        String primeiro = AutenticacaoModel.gerarHash("123456");
        String segundo = AutenticacaoModel.gerarHash("123456");

        assertNotEquals(primeiro, segundo);
        assertFalse(primeiro.contains("123456"));
        assertTrue(AutenticacaoModel.conferirSenha("123456", primeiro));
        assertFalse(AutenticacaoModel.conferirSenha("123456", "valor-sem-salt"));
    }
}
