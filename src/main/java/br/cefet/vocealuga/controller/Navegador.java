package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.Modelos;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Constructor;
import java.net.URL;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

/**
 * Seleciona e exibe as visões da aplicação.
 * <p>
 * Carrega cada FXML criando o controlador correspondente com acesso aos
 * {@link Modelos} e ao próprio navegador. Ao trocar de visão, avisa o controlador
 * anterior para que ele deixe de observar o Model.
 */
public class Navegador {

    /** Pasta dos arquivos FXML e da folha de estilo. */
    private static final String PASTA_VIEW = "/br/cefet/vocealuga/view/";

    /** Janela principal. */
    private final Stage palco;
    /** Models entregues aos controladores. */
    private final Modelos modelos;
    /** Layout da tela principal, cuja área central recebe as visões. */
    private BorderPane areaPrincipal;
    /** Controlador da visão exibida no momento. */
    private Object controladorAtual;

    /**
     * Cria o seletor de visões sobre a janela principal informada.
     *
     * @param palco   {@link #palco}
     * @param modelos {@link #modelos}
     */
    public Navegador(Stage palco, Modelos modelos) {
        this.palco = palco;
        this.modelos = modelos;
    }

    /**
     * Exibe a tela de login, ocupando a janela inteira.
     */
    public void abrirLogin() {
        this.encerrarControladorAtual();
        this.areaPrincipal = null;
        Parent raiz = this.carregar("login.fxml");
        this.trocarCena(raiz, 420, 360);
    }

    /**
     * Exibe a tela principal, com o menu lateral, e abre a visão inicial.
     */
    public void abrirPrincipal() {
        this.encerrarControladorAtual();
        Parent raiz = this.carregar("principal.fxml");
        this.areaPrincipal = (BorderPane) raiz;
        this.controladorAtual = null;
        this.trocarCena(raiz, 1280, 800);
        this.palco.setMaximized(true);
    }

    /**
     * Exibe uma visão na área central da tela principal.
     *
     * @param fxml nome do arquivo da visão, como {@code "cliente.fxml"}
     */
    public void exibir(String fxml) {
        this.encerrarControladorAtual();
        FXMLLoader carregador = this.criarCarregador(fxml);
        try {
            Parent conteudo = carregador.load();
            this.controladorAtual = carregador.getController();
            this.areaPrincipal.setCenter(conteudo);
        } catch (IOException e) {
            throw new UncheckedIOException("Unable to load view " + fxml, e);
        }
    }

    /**
     * Obtém o valor de {@link #modelos}.
     *
     * @return Models da aplicação
     */
    public Modelos getModelos() {
        return this.modelos;
    }

    /**
     * Obtém o valor de {@link #palco}.
     *
     * @return janela principal
     */
    public Stage getPalco() {
        return this.palco;
    }

    /**
     * Carrega uma visão completa e guarda seu controlador.
     *
     * @param fxml nome do arquivo da visão
     * @return raiz da visão carregada
     */
    private Parent carregar(String fxml) {
        FXMLLoader carregador = this.criarCarregador(fxml);
        try {
            Parent raiz = carregador.load();
            this.controladorAtual = carregador.getController();
            return raiz;
        } catch (IOException e) {
            throw new UncheckedIOException("Unable to load view " + fxml, e);
        }
    }

    /**
     * Prepara o carregador de FXML com a fábrica de controladores.
     *
     * @param fxml nome do arquivo da visão
     * @return carregador configurado
     */
    private FXMLLoader criarCarregador(String fxml) {
        URL local = Navegador.class.getResource(PASTA_VIEW + fxml);
        if (local == null) {
            throw new IllegalArgumentException("View not found: " + fxml);
        }
        FXMLLoader carregador = new FXMLLoader(local);
        carregador.setControllerFactory(this::criarControlador);
        return carregador;
    }

    /**
     * Cria o controlador de uma visão, entregando os Models e o navegador quando o construtor os recebe.
     *
     * @param tipo classe do controlador declarada no FXML
     * @return controlador criado
     */
    private Object criarControlador(Class<?> tipo) {
        try {
            for (Constructor<?> construtor : tipo.getConstructors()) {
                Class<?>[] parametros = construtor.getParameterTypes();
                if (parametros.length == 2 && parametros[0] == Modelos.class && parametros[1] == Navegador.class) {
                    return construtor.newInstance(this.modelos, this);
                }
            }
            return tipo.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to create controller " + tipo.getName(), e);
        }
    }

    /**
     * Avisa o controlador da visão atual de que ela será substituída.
     */
    private void encerrarControladorAtual() {
        if (this.controladorAtual instanceof ControladorTela tela) {
            tela.aoSair();
        }
        this.controladorAtual = null;
    }

    /**
     * Coloca a visão como conteúdo da janela, aplicando a folha de estilo.
     *
     * @param raiz    raiz da visão
     * @param largura largura inicial da janela
     * @param altura  altura inicial da janela
     */
    private void trocarCena(Parent raiz, double largura, double altura) {
        Scene cena = new Scene(raiz, largura, altura);
        cena.getStylesheets().add(Navegador.class.getResource(PASTA_VIEW + "estilo.css").toExternalForm());
        this.palco.setScene(cena);
        this.palco.centerOnScreen();
    }
}
