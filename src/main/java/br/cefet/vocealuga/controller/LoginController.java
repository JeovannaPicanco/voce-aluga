package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.Modelos;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Controlador da visão de login.
 */
public class LoginController extends ControladorTela {

    /** Models da aplicação. */
    private final Modelos modelos;
    /** Seletor de visões. */
    private final Navegador navegador;

    /** Campo de texto "Login". */
    @FXML
    private TextField campoLogin;
    /** Campo de senha "Senha". */
    @FXML
    private PasswordField campoSenha;

    /**
     * Cria o controlador com os Models e o seletor de visões informados.
     *
     * @param modelos   {@link #modelos}
     * @param navegador {@link #navegador}
     */
    public LoginController(Modelos modelos, Navegador navegador) {
        this.modelos = modelos;
        this.navegador = navegador;
    }

    /**
     * Autentica o funcionário e abre a tela principal.
     */
    @FXML
    private void entrar() {
        boolean autenticado = this.executar(() -> this.modelos.getAutenticacao().entrar(this.campoLogin.getText(), this.campoSenha.getText()));
        if (autenticado) {
            this.navegador.abrirPrincipal();
        } else {
            this.campoSenha.clear();
        }
    }
}
