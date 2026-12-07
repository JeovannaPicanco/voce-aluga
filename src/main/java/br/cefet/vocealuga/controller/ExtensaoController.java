package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.AtrasoExtensaoModel;
import br.cefet.vocealuga.model.DevolucaoModel;
import br.cefet.vocealuga.model.LocacaoEmCurso;
import br.cefet.vocealuga.model.Modelos;
import br.cefet.vocealuga.model.entity.SolicitacaoExtensaoLocacao;
import br.cefet.vocealuga.model.entity.enums.StatusExtensao;
import br.cefet.vocealuga.model.observer.Observador;
import br.cefet.vocealuga.model.observer.Observavel;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/**
 * Controlador da visão de extensão e atraso (diagrama 08): pedidos de extensão
 * por telefone, contatos com o cliente e acionamento de seguradora e polícia.
 */
public class ExtensaoController extends ControladorTela implements Observador {

    /** Model de atrasos e extensões, observado por esta visão. */
    private final AtrasoExtensaoModel model;
    /** Model de devolução, observado para retirar locações devolvidas da lista. */
    private final DevolucaoModel devolucao;
    /** Indica se o usuário autenticado é gerente. */
    private final boolean gerente;

    @FXML private CheckBox campoSomenteAtrasadas;
    @FXML private TableView<LocacaoEmCurso> tabelaLocacoes;
    @FXML private TableColumn<LocacaoEmCurso, String> colunaLocacao;
    @FXML private TableColumn<LocacaoEmCurso, String> colunaCliente;
    @FXML private TableColumn<LocacaoEmCurso, String> colunaCarro;
    @FXML private TableColumn<LocacaoEmCurso, String> colunaPrevista;
    @FXML private TableColumn<LocacaoEmCurso, String> colunaAtraso;

    @FXML private Label rotuloSelecionada;
    @FXML private DatePicker campoNovaData;
    @FXML private TextField campoNovaHora;
    @FXML private TextArea campoContato;
    @FXML private Button botaoAcionamento;
    @FXML private TableView<SolicitacaoExtensaoLocacao> tabelaSolicitacoes;
    @FXML private TableColumn<SolicitacaoExtensaoLocacao, String> colunaSolData;
    @FXML private TableColumn<SolicitacaoExtensaoLocacao, String> colunaSolAnterior;
    @FXML private TableColumn<SolicitacaoExtensaoLocacao, String> colunaSolPedida;
    @FXML private TableColumn<SolicitacaoExtensaoLocacao, String> colunaSolStatus;
    @FXML private TableColumn<SolicitacaoExtensaoLocacao, String> colunaSolMotivo;

    /** Locação escolhida na lista; nula quando nenhuma está selecionada. */
    private LocacaoEmCurso selecionada;

    /**
     * @param modelos   Models da aplicação
     * @param navegador seletor de visões
     */
    public ExtensaoController(Modelos modelos, Navegador navegador) {
        this.model = modelos.getAtrasoExtensao();
        this.devolucao = modelos.getDevolucao();
        this.gerente = modelos.getSessao().isGerente();
    }

    /**
     * Configura tabelas e campos e passa a observar os Models de atraso e devolução.
     */
    @FXML
    private void initialize() {
        coluna(colunaLocacao, l -> String.valueOf(l.locacao().getId()));
        coluna(colunaCliente, LocacaoEmCurso::cliente);
        coluna(colunaCarro, LocacaoEmCurso::carro);
        coluna(colunaPrevista, l -> formatar(l.locacao().getDevolucaoPrevista()));
        coluna(colunaAtraso, l -> l.atrasada() ? l.diasAtraso() + " d " + l.horasAtraso() % 24 + " h" : "No prazo");
        coluna(colunaSolData, s -> formatar(s.getSolicitadaEm()));
        coluna(colunaSolAnterior, s -> formatar(s.getDevolucaoAnterior()));
        coluna(colunaSolPedida, s -> formatar(s.getDevolucaoSolicitada()));
        coluna(colunaSolStatus, s -> s.getStatus().toString());
        coluna(colunaSolMotivo, s -> s.getMotivoRecusa() == null ? "" : s.getMotivoRecusa());
        botaoAcionamento.setVisible(gerente);
        botaoAcionamento.setManaged(gerente);
        tabelaLocacoes.getSelectionModel().selectedItemProperty().addListener((obs, antes, locacao) -> selecionar(locacao));
        model.adicionarObservador(this);
        devolucao.adicionarObservador(this);
        carregar();
        selecionar(null);
    }

    /**
     * Deixa de observar os Models ao sair da visão.
     */
    @Override
    public void aoSair() {
        model.removerObservador(this);
        devolucao.removerObservador(this);
    }

    /**
     * Recarrega a lista mantendo a seleção quando possível.
     *
     * @param origem Model que mudou
     */
    @Override
    public void atualizar(Observavel origem) {
        Long locacaoId = selecionada == null ? null : selecionada.locacao().getId();
        carregar();
        if (locacaoId != null) {
            tabelaLocacoes.getItems().stream()
                    .filter(l -> l.locacao().getId().equals(locacaoId))
                    .findFirst()
                    .ifPresent(l -> tabelaLocacoes.getSelectionModel().select(l));
        }
    }

    /**
     * Alterna entre todas as locações em andamento e somente as atrasadas.
     */
    @FXML
    private void filtrar() {
        carregar();
    }

    /**
     * Registra o pedido de extensão feito por telefone e informa a decisão (RF48).
     */
    @FXML
    private void solicitarExtensao() {
        if (!exigirSelecao()) {
            return;
        }
        executar(() -> {
            SolicitacaoExtensaoLocacao solicitacao = model.solicitarExtensao(selecionada.locacao().getId(),
                    lerDataHora(campoNovaData, campoNovaHora, "nova devolução"));
            if (solicitacao.getStatus() == StatusExtensao.APROVADA) {
                informar("Extensão aprovada. Nova devolução prevista: " + formatar(solicitacao.getDevolucaoSolicitada()) + ".");
            } else {
                avisar("Extensão recusada: " + solicitacao.getMotivoRecusa() + "\nA data prevista de devolução foi mantida.");
            }
        });
    }

    /**
     * Registra o contato feito com o cliente (RF49).
     */
    @FXML
    private void registrarContato() {
        if (!exigirSelecao()) {
            return;
        }
        if (executar(() -> model.registrarContatoCliente(selecionada.locacao().getId(), campoContato.getText()))) {
            campoContato.clear();
            informar("Contato registrado no histórico do cliente.");
        }
    }

    /**
     * Registra o acionamento de seguradora e polícia feito pelo gerente (RF50).
     */
    @FXML
    private void registrarAcionamento() {
        if (!exigirSelecao()) {
            return;
        }
        if (!confirmar("Confirmar que a seguradora e a polícia foram acionadas para a locação "
                + selecionada.locacao().getId() + "?")) {
            return;
        }
        if (executar(() -> model.registrarAcionamento(selecionada.locacao().getId()))) {
            informar("Acionamento registrado.");
        }
    }

    /**
     * Recarrega a lista de locações conforme o filtro.
     */
    private void carregar() {
        executar(() -> tabelaLocacoes.setItems(FXCollections.observableArrayList(campoSomenteAtrasadas.isSelected()
                ? model.listarLocacoesEmAtraso() : model.listarLocacoesEmAndamento())));
    }

    /**
     * Exibe a locação escolhida e o histórico de pedidos de extensão.
     *
     * @param locacao locação escolhida, ou nula
     */
    private void selecionar(LocacaoEmCurso locacao) {
        selecionada = locacao;
        if (locacao == null) {
            rotuloSelecionada.setText("Selecione uma locação");
            tabelaSolicitacoes.getItems().clear();
            campoNovaData.setValue(null);
            campoNovaHora.clear();
            return;
        }
        rotuloSelecionada.setText("Locação " + locacao.locacao().getId() + " - " + locacao.cliente()
                + " - devolução prevista " + formatar(locacao.locacao().getDevolucaoPrevista()));
        campoNovaData.setValue(locacao.locacao().getDevolucaoPrevista().toLocalDate().plusDays(1));
        campoNovaHora.setText(locacao.locacao().getDevolucaoPrevista().format(FORMATO_HORA));
        executar(() -> tabelaSolicitacoes.setItems(FXCollections.observableArrayList(
                model.listarSolicitacoes(locacao.locacao().getId()))));
    }

    /**
     * @return {@code true} se há locação selecionada; caso contrário avisa o usuário
     */
    private boolean exigirSelecao() {
        if (selecionada == null) {
            avisar("Selecione uma locação na lista.");
            return false;
        }
        return true;
    }
}
