package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.AtrasoExtensaoModel;
import br.cefet.vocealuga.model.DevolucaoModel;
import br.cefet.vocealuga.model.Modelos;
import br.cefet.vocealuga.model.dto.enums.StatusExtensao;
import br.cefet.vocealuga.model.dto.operation.LocacaoEmCurso;
import br.cefet.vocealuga.model.dto.rental.SolicitacaoExtensaoLocacao;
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
 * Controlador da visão de extensão e atraso: pedidos de extensão
 * por telefone, contatos com o cliente e acionamento de seguradora e polícia.
 */
public class ExtensaoController extends ControladorTela implements Observador {

    /** Model de atrasos e extensões, observado por esta visão. */
    private final AtrasoExtensaoModel model;
    /** Model de devolução, observado para retirar locações devolvidas da lista. */
    private final DevolucaoModel devolucao;
    /** Indica se o usuário autenticado é gerente. */
    private final boolean gerente;

    /** Caixa de seleção "Somente atrasadas". */
    @FXML private CheckBox campoSomenteAtrasadas;
    /** Tabela de locações em andamento. */
    @FXML private TableView<LocacaoEmCurso> tabelaLocacoes;
    /** Coluna "Nº" de {@link #tabelaLocacoes}. */
    @FXML private TableColumn<LocacaoEmCurso, String> colunaLocacao;
    /** Coluna "Cliente" de {@link #tabelaLocacoes}. */
    @FXML private TableColumn<LocacaoEmCurso, String> colunaCliente;
    /** Coluna "Carro" de {@link #tabelaLocacoes}. */
    @FXML private TableColumn<LocacaoEmCurso, String> colunaCarro;
    /** Coluna "Devolução prevista" de {@link #tabelaLocacoes}. */
    @FXML private TableColumn<LocacaoEmCurso, String> colunaPrevista;
    /** Coluna "Atraso" de {@link #tabelaLocacoes}. */
    @FXML private TableColumn<LocacaoEmCurso, String> colunaAtraso;

    /** Rótulo com a locação selecionada. */
    @FXML private Label rotuloSelecionada;
    /** Seletor de data "Nova devolução". */
    @FXML private DatePicker campoNovaData;
    /** Campo de texto da hora (HH:mm). */
    @FXML private TextField campoNovaHora;
    /** Área de texto "Resumo do contato". */
    @FXML private TextArea campoContato;
    /** Botão "Registrar acionamento de seguradora e polícia". */
    @FXML private Button botaoAcionamento;
    /** Tabela de pedidos de extensão da locação. */
    @FXML private TableView<SolicitacaoExtensaoLocacao> tabelaSolicitacoes;
    /** Coluna "Pedido em" de {@link #tabelaSolicitacoes}. */
    @FXML private TableColumn<SolicitacaoExtensaoLocacao, String> colunaSolData;
    /** Coluna "Prazo anterior" de {@link #tabelaSolicitacoes}. */
    @FXML private TableColumn<SolicitacaoExtensaoLocacao, String> colunaSolAnterior;
    /** Coluna "Prazo pedido" de {@link #tabelaSolicitacoes}. */
    @FXML private TableColumn<SolicitacaoExtensaoLocacao, String> colunaSolPedida;
    /** Coluna "Situação" de {@link #tabelaSolicitacoes}. */
    @FXML private TableColumn<SolicitacaoExtensaoLocacao, String> colunaSolStatus;
    /** Coluna "Motivo da recusa" de {@link #tabelaSolicitacoes}. */
    @FXML private TableColumn<SolicitacaoExtensaoLocacao, String> colunaSolMotivo;

    /** Locação escolhida na lista; nula quando nenhuma está selecionada. */
    private LocacaoEmCurso selecionada;

    /**
     * Cria o controlador com os Models e o seletor de visões informados.
     *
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
        coluna(this.colunaLocacao, l -> String.valueOf(l.getLocacao().getId()));
        coluna(this.colunaCliente, LocacaoEmCurso::getCliente);
        coluna(this.colunaCarro, LocacaoEmCurso::getCarro);
        coluna(this.colunaPrevista, l -> formatar(l.getLocacao().getDevolucaoPrevista()));
        coluna(this.colunaAtraso, l -> l.atrasada() ? l.diasAtraso() + " d " + l.getHorasAtraso() % 24 + " h" : "No prazo");
        coluna(this.colunaSolData, s -> formatar(s.getSolicitadaEm()));
        coluna(this.colunaSolAnterior, s -> formatar(s.getDevolucaoAnterior()));
        coluna(this.colunaSolPedida, s -> formatar(s.getDevolucaoSolicitada()));
        coluna(this.colunaSolStatus, s -> s.getStatus().toString());
        coluna(this.colunaSolMotivo, s -> s.getMotivoRecusa() == null ? "" : s.getMotivoRecusa());
        this.botaoAcionamento.setVisible(this.gerente);
        this.botaoAcionamento.setManaged(this.gerente);
        this.tabelaLocacoes.getSelectionModel().selectedItemProperty().addListener((obs, antes, locacao) -> this.selecionar(locacao));
        this.model.adicionarObservador(this);
        this.devolucao.adicionarObservador(this);
        this.carregar();
        this.selecionar(null);
    }

    /**
     * Deixa de observar os Models ao sair da visão.
     */
    @Override
    public void aoSair() {
        this.model.removerObservador(this);
        this.devolucao.removerObservador(this);
    }

    /**
     * Recarrega a lista mantendo a seleção quando possível.
     *
     * @param origem Model que mudou
     */
    @Override
    public void atualizar(Observavel origem) {
        Long locacaoId = this.selecionada == null ? null : this.selecionada.getLocacao().getId();
        this.carregar();
        if (locacaoId != null) {
            this.tabelaLocacoes.getItems().stream()
                    .filter(l -> l.getLocacao().getId().equals(locacaoId))
                    .findFirst()
                    .ifPresent(l -> this.tabelaLocacoes.getSelectionModel().select(l));
        }
    }

    /**
     * Alterna entre todas as locações em andamento e somente as atrasadas.
     */
    @FXML
    private void filtrar() {
        this.carregar();
    }

    /**
     * Registra o pedido de extensão feito por telefone e informa a decisão.
     */
    @FXML
    private void solicitarExtensao() {
        if (!this.exigirSelecao()) {
            return;
        }
        this.executar(() -> {
            SolicitacaoExtensaoLocacao solicitacao = this.model.solicitarExtensao(this.selecionada.getLocacao().getId(),
                    this.lerDataHora(this.campoNovaData, this.campoNovaHora, "nova devolução"));
            if (solicitacao.getStatus() == StatusExtensao.APROVADA) {
                this.informar("Extensão aprovada. Nova devolução prevista: " + formatar(solicitacao.getDevolucaoSolicitada()) + ".");
            } else {
                this.avisar("Extensão recusada: " + solicitacao.getMotivoRecusa() + "\nA data prevista de devolução foi mantida.");
            }
        });
    }

    /**
     * Registra o contato feito com o cliente.
     */
    @FXML
    private void registrarContato() {
        if (!this.exigirSelecao()) {
            return;
        }
        if (this.executar(() -> this.model.registrarContatoCliente(this.selecionada.getLocacao().getId(), this.campoContato.getText()))) {
            this.campoContato.clear();
            this.informar("Contato registrado no histórico do cliente.");
        }
    }

    /**
     * Registra o acionamento de seguradora e polícia feito pelo gerente.
     */
    @FXML
    private void registrarAcionamento() {
        if (!this.exigirSelecao()) {
            return;
        }
        if (!this.confirmar("Confirmar que a seguradora e a polícia foram acionadas para a locação "
                + this.selecionada.getLocacao().getId() + "?")) {
            return;
        }
        if (this.executar(() -> this.model.registrarAcionamento(this.selecionada.getLocacao().getId()))) {
            this.informar("Acionamento registrado.");
        }
    }

    /**
     * Recarrega a lista de locações conforme o filtro.
     */
    private void carregar() {
        this.executar(() -> this.tabelaLocacoes.setItems(FXCollections.observableArrayList(this.campoSomenteAtrasadas.isSelected()
                ? this.model.listarLocacoesEmAtraso() : this.model.listarLocacoesEmAndamento())));
    }

    /**
     * Exibe a locação escolhida e o histórico de pedidos de extensão.
     *
     * @param locacao locação escolhida, ou nula
     */
    private void selecionar(LocacaoEmCurso locacao) {
        this.selecionada = locacao;
        if (locacao == null) {
            this.rotuloSelecionada.setText("Selecione uma locação");
            this.tabelaSolicitacoes.getItems().clear();
            this.campoNovaData.setValue(null);
            this.campoNovaHora.clear();
            return;
        }
        this.rotuloSelecionada.setText("Locação " + locacao.getLocacao().getId() + " - " + locacao.getCliente()
                + " - devolução prevista " + formatar(locacao.getLocacao().getDevolucaoPrevista()));
        this.campoNovaData.setValue(locacao.getLocacao().getDevolucaoPrevista().toLocalDate().plusDays(1));
        this.campoNovaHora.setText(locacao.getLocacao().getDevolucaoPrevista().format(FORMATO_HORA));
        this.executar(() -> this.tabelaSolicitacoes.setItems(FXCollections.observableArrayList(
                this.model.listarSolicitacoes(locacao.getLocacao().getId()))));
    }

    /**
     * Verifica se há locação selecionada; caso contrário avisa o usuário.
     *
     * @return {@code true} se há locação selecionada; caso contrário avisa o usuário
     */
    private boolean exigirSelecao() {
        if (this.selecionada == null) {
            this.avisar("Selecione uma locação na lista.");
            return false;
        }
        return true;
    }
}
