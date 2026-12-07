package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.Modelos;
import br.cefet.vocealuga.model.shared.Sessao;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Controlador da visão principal: menu lateral e área de conteúdo.
 * <p>
 * Os itens de menu exclusivos de gerente só aparecem para usuários com esse papel.
 */
public class PrincipalController extends ControladorTela {

    /** Models da aplicação. */
    private final Modelos modelos;
    /** Seletor de visões. */
    private final Navegador navegador;

    /** Rótulo com o nome e o papel do usuário autenticado. */
    @FXML
    private Label rotuloUsuario;
    /** Contêiner das opções de menu do gerente. */
    @FXML
    private VBox menuGerente;

    /**
     * Cria o controlador com os Models e o seletor de visões informados.
     *
     * @param modelos   {@link #modelos}
     * @param navegador {@link #navegador}
     */
    public PrincipalController(Modelos modelos, Navegador navegador) {
        this.modelos = modelos;
        this.navegador = navegador;
    }

    /**
     * Exibe o usuário autenticado e mostra o menu de gerência apenas para gerentes.
     */
    @FXML
    private void initialize() {
        Sessao sessao = this.modelos.getSessao();
        this.rotuloUsuario.setText(sessao.getUsuario().getNome() + "\n" + sessao.getUsuario().getPapel().getDescricao());
        mostrar(this.menuGerente, sessao.isGerente());
    }

    /**
     * Mostra ou oculta um elemento sem deixar espaço vazio no layout.
     *
     * @param no      elemento da visão
     * @param visivel {@code true} para exibir
     */
    private static void mostrar(Node no, boolean visivel) {
        no.setVisible(visivel);
        no.setManaged(visivel);
    }

    /**
     * Abre a visão de clientes.
     */
    @FXML
    private void abrirClientes() {
        this.navegador.exibir("cliente.fxml");
    }

    /**
     * Abre a visão de reservas.
     */
    @FXML
    private void abrirReservas() {
        this.navegador.exibir("reserva.fxml");
    }

    /**
     * Abre a visão de locação imediata.
     */
    @FXML
    private void abrirLocacaoImediata() {
        this.navegador.exibir("locacao-imediata.fxml");
    }

    /**
     * Abre a visão de entrega do carro.
     */
    @FXML
    private void abrirEntrega() {
        this.navegador.exibir("entrega.fxml");
    }

    /**
     * Abre a visão de devolução do carro.
     */
    @FXML
    private void abrirDevolucao() {
        this.navegador.exibir("devolucao.fxml");
    }

    /**
     * Abre a visão de atrasos e extensões.
     */
    @FXML
    private void abrirExtensao() {
        this.navegador.exibir("extensao.fxml");
    }

    /**
     * Abre a visão de manutenção.
     */
    @FXML
    private void abrirManutencao() {
        this.navegador.exibir("manutencao.fxml");
    }

    /**
     * Abre a visão financeira.
     */
    @FXML
    private void abrirFinanceiro() {
        this.navegador.exibir("financeiro.fxml");
    }

    /**
     * Abre a visão do programa de fidelidade.
     */
    @FXML
    private void abrirFidelidade() {
        this.navegador.exibir("fidelidade.fxml");
    }

    /**
     * Abre a visão da lista negra.
     */
    @FXML
    private void abrirListaNegra() {
        this.navegador.exibir("lista-negra.fxml");
    }

    /**
     * Abre a visão de frota.
     */
    @FXML
    private void abrirFrota() {
        this.navegador.exibir("frota.fxml");
    }

    /**
     * Abre a visão de rotinas operacionais.
     */
    @FXML
    private void abrirRotinas() {
        this.navegador.exibir("rotinas.fxml");
    }

    /**
     * Abre a visão de cadastros de apoio.
     */
    @FXML
    private void abrirCadastros() {
        this.navegador.exibir("cadastros-base.fxml");
    }

    /**
     * Encerra a sessão e volta para o login.
     */
    @FXML
    private void sair() {
        this.modelos.getAutenticacao().sair();
        this.navegador.abrirLogin();
    }
}
