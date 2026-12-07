package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.Modelos;
import br.cefet.vocealuga.model.Sessao;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Controlador da visão principal: menu lateral e área de conteúdo.
 * <p>
 * Os itens de menu exclusivos de gerente só aparecem para usuários com esse papel (RNF02).
 */
public class PrincipalController extends ControladorTela {

    /** Models da aplicação. */
    private final Modelos modelos;
    /** Seletor de visões. */
    private final Navegador navegador;

    @FXML
    private Label rotuloUsuario;
    @FXML
    private VBox menuGerente;

    /**
     * @param modelos   Models da aplicação
     * @param navegador seletor de visões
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
        Sessao sessao = modelos.getSessao();
        rotuloUsuario.setText(sessao.getUsuario().getNome() + "\n" + sessao.getUsuario().getPapel().getDescricao());
        mostrar(menuGerente, sessao.isGerente());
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
        navegador.exibir("cliente.fxml");
    }

    /**
     * Abre a visão de reservas.
     */
    @FXML
    private void abrirReservas() {
        navegador.exibir("reserva.fxml");
    }

    /**
     * Abre a visão de locação imediata.
     */
    @FXML
    private void abrirLocacaoImediata() {
        navegador.exibir("locacao-imediata.fxml");
    }

    /**
     * Abre a visão de entrega do carro.
     */
    @FXML
    private void abrirEntrega() {
        navegador.exibir("entrega.fxml");
    }

    /**
     * Abre a visão de devolução do carro.
     */
    @FXML
    private void abrirDevolucao() {
        navegador.exibir("devolucao.fxml");
    }

    /**
     * Abre a visão de atrasos e extensões.
     */
    @FXML
    private void abrirExtensao() {
        navegador.exibir("extensao.fxml");
    }

    /**
     * Abre a visão de manutenção.
     */
    @FXML
    private void abrirManutencao() {
        navegador.exibir("manutencao.fxml");
    }

    /**
     * Abre a visão financeira.
     */
    @FXML
    private void abrirFinanceiro() {
        navegador.exibir("financeiro.fxml");
    }

    /**
     * Abre a visão do programa de fidelidade.
     */
    @FXML
    private void abrirFidelidade() {
        navegador.exibir("fidelidade.fxml");
    }

    /**
     * Abre a visão da lista negra.
     */
    @FXML
    private void abrirListaNegra() {
        navegador.exibir("lista-negra.fxml");
    }

    /**
     * Abre a visão de frota.
     */
    @FXML
    private void abrirFrota() {
        navegador.exibir("frota.fxml");
    }

    /**
     * Abre a visão de rotinas operacionais.
     */
    @FXML
    private void abrirRotinas() {
        navegador.exibir("rotinas.fxml");
    }

    /**
     * Abre a visão de cadastros de apoio.
     */
    @FXML
    private void abrirCadastros() {
        navegador.exibir("cadastros-base.fxml");
    }

    /**
     * Encerra a sessão e volta para o login.
     */
    @FXML
    private void sair() {
        modelos.getAutenticacao().sair();
        navegador.abrirLogin();
    }
}
