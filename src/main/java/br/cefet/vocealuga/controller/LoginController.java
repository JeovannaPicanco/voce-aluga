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

    @FXML
    private TextField campoLogin;
    @FXML
    private PasswordField campoSenha;

    /**
     * @param modelos   Models da aplicação
     * @param navegador seletor de visões
     */
    public LoginController(Modelos modelos, Navegador navegador) {
        this.modelos = modelos;
        this.navegador = navegador;
    }

    /**
     * Autentica o funcionário e abre a tela principal (RNF01).
     */
    @FXML
    private void entrar() {
        boolean autenticado = executar(() -> modelos.getAutenticacao().entrar(campoLogin.getText(), campoSenha.getText()));
        if (autenticado) {
            navegador.abrirPrincipal();
        } else {
            campoSenha.clear();
        }
    }
}
