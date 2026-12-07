package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.DevolucaoModel;
import br.cefet.vocealuga.model.Modelos;
import br.cefet.vocealuga.model.PagamentoModel;
import br.cefet.vocealuga.model.dto.customer.CartaoCredito;
import br.cefet.vocealuga.model.dto.enums.FormaPagamento;
import br.cefet.vocealuga.model.dto.finance.NotaFiscalItem;
import br.cefet.vocealuga.model.dto.finance.Pagamento;
import br.cefet.vocealuga.model.dto.operation.ResultadoPagamento;
import br.cefet.vocealuga.model.dto.operation.SituacaoFinanceira;
import br.cefet.vocealuga.model.observer.Observador;
import br.cefet.vocealuga.model.observer.Observavel;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/**
 * Controlador da visão financeira: notas com saldo pendente, seus itens e
 * pagamentos, registro de pagamento e de problema de pagamento.
 */
public class FinanceiroController extends ControladorTela implements Observador {

    /** Model de pagamentos, observado por esta visão. */
    private final PagamentoModel model;
    /** Model de devolução, observado para listar novas notas. */
    private final DevolucaoModel devolucao;

    /** Tabela de notas de locações devolvidas aguardando pagamento. */
    @FXML private TableView<SituacaoFinanceira> tabelaNotas;
    /** Coluna "Locação" de {@link #tabelaNotas}. */
    @FXML private TableColumn<SituacaoFinanceira, String> colunaLocacao;
    /** Coluna "Nota" de {@link #tabelaNotas}. */
    @FXML private TableColumn<SituacaoFinanceira, String> colunaNota;
    /** Coluna "Cliente" de {@link #tabelaNotas}. */
    @FXML private TableColumn<SituacaoFinanceira, String> colunaCliente;
    /** Coluna "Total" de {@link #tabelaNotas}. */
    @FXML private TableColumn<SituacaoFinanceira, String> colunaTotal;
    /** Coluna "Pago" de {@link #tabelaNotas}. */
    @FXML private TableColumn<SituacaoFinanceira, String> colunaPago;
    /** Coluna "Pontos" de {@link #tabelaNotas}. */
    @FXML private TableColumn<SituacaoFinanceira, String> colunaPontos;
    /** Coluna "Saldo" de {@link #tabelaNotas}. */
    @FXML private TableColumn<SituacaoFinanceira, String> colunaSaldo;

    /** Rótulo com a nota selecionada. */
    @FXML private Label rotuloSelecionada;
    /** Tabela de itens da nota selecionada. */
    @FXML private TableView<NotaFiscalItem> tabelaItens;
    /** Coluna "Tipo" de {@link #tabelaItens}. */
    @FXML private TableColumn<NotaFiscalItem, String> colunaItemTipo;
    /** Coluna "Descrição" de {@link #tabelaItens}. */
    @FXML private TableColumn<NotaFiscalItem, String> colunaItemDescricao;
    /** Coluna "Valor" de {@link #tabelaItens}. */
    @FXML private TableColumn<NotaFiscalItem, String> colunaItemValor;
    /** Coluna "Aceita pontos" de {@link #tabelaItens}. */
    @FXML private TableColumn<NotaFiscalItem, String> colunaItemPontos;
    /** Tabela de pagamentos da nota selecionada. */
    @FXML private TableView<Pagamento> tabelaPagamentos;
    /** Coluna "Data" de {@link #tabelaPagamentos}. */
    @FXML private TableColumn<Pagamento, String> colunaPagData;
    /** Coluna "Forma" de {@link #tabelaPagamentos}. */
    @FXML private TableColumn<Pagamento, String> colunaPagForma;
    /** Coluna "Valor" de {@link #tabelaPagamentos}. */
    @FXML private TableColumn<Pagamento, String> colunaPagValor;
    /** Coluna "Situação" de {@link #tabelaPagamentos}. */
    @FXML private TableColumn<Pagamento, String> colunaPagStatus;

    /** Seletor "Forma de pagamento". */
    @FXML private ComboBox<FormaPagamento> campoForma;
    /** Seletor "Cartão do cliente". */
    @FXML private ComboBox<CartaoCredito> campoCartao;
    /** Campo de texto "Valor". */
    @FXML private TextField campoValor;
    /** Área de texto "Descrição do problema". */
    @FXML private TextArea campoProblema;

    /** Nota escolhida na lista; nula quando nenhuma está selecionada. */
    private SituacaoFinanceira selecionada;

    /**
     * Cria o controlador com os Models e o seletor de visões informados.
     *
     * @param modelos   Models da aplicação
     * @param navegador seletor de visões
     */
    public FinanceiroController(Modelos modelos, Navegador navegador) {
        this.model = modelos.getPagamento();
        this.devolucao = modelos.getDevolucao();
    }

    /**
     * Configura tabelas e campos e passa a observar os Models de pagamento e devolução.
     */
    @FXML
    private void initialize() {
        coluna(this.colunaLocacao, s -> String.valueOf(s.getLocacao().getId()));
        coluna(this.colunaNota, s -> s.getNota().getNumero() == null ? "" : s.getNota().getNumero());
        coluna(this.colunaCliente, SituacaoFinanceira::getCliente);
        coluna(this.colunaTotal, s -> moeda(s.getTotal()));
        coluna(this.colunaPago, s -> moeda(s.getPago()));
        coluna(this.colunaPontos, s -> moeda(s.getPontos()));
        coluna(this.colunaSaldo, s -> moeda(s.getSaldo()));
        coluna(this.colunaItemTipo, i -> i.getTipo().toString());
        coluna(this.colunaItemDescricao, NotaFiscalItem::getDescricao);
        coluna(this.colunaItemValor, i -> moeda(i.getValor()));
        coluna(this.colunaItemPontos, i -> Boolean.TRUE.equals(i.getElegivelPontos()) ? "Sim" : "Não");
        coluna(this.colunaPagData, p -> formatar(p.getPagoEm()));
        coluna(this.colunaPagForma, p -> p.getForma().toString());
        coluna(this.colunaPagValor, p -> moeda(p.getValor()));
        coluna(this.colunaPagStatus, p -> p.getStatus().toString());
        this.campoForma.setItems(FXCollections.observableArrayList(FormaPagamento.values()));
        this.campoForma.setValue(FormaPagamento.DINHEIRO);
        this.campoCartao.disableProperty().bind(this.campoForma.valueProperty().isNotEqualTo(FormaPagamento.CARTAO_CREDITO));
        this.tabelaNotas.getSelectionModel().selectedItemProperty().addListener((obs, antes, nota) -> this.selecionar(nota));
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
     * Recarrega a lista de notas mantendo a seleção quando possível.
     *
     * @param origem Model que mudou
     */
    @Override
    public void atualizar(Observavel origem) {
        Long locacaoId = this.selecionada == null ? null : this.selecionada.getLocacao().getId();
        this.carregar();
        if (locacaoId != null) {
            this.tabelaNotas.getItems().stream()
                    .filter(s -> s.getLocacao().getId().equals(locacaoId))
                    .findFirst()
                    .ifPresent(s -> this.tabelaNotas.getSelectionModel().select(s));
        }
    }

    /**
     * Registra o pagamento informado.
     */
    @FXML
    private void registrarPagamento() {
        if (!this.exigirSelecao()) {
            return;
        }
        this.executar(() -> {
            FormaPagamento forma = this.campoForma.getValue();
            Long cartaoId = forma == FormaPagamento.CARTAO_CREDITO && this.campoCartao.getValue() != null
                    ? this.campoCartao.getValue().getId() : null;
            ResultadoPagamento resultado = this.model.registrarPagamento(this.selecionada.getLocacao().getId(), forma, cartaoId,
                    this.lerValor(this.campoValor, "valor do pagamento"));
            this.informar(resultado.isLocacaoEncerrada()
                    ? "Pagamento confirmado. Locação quitada e encerrada."
                    : "Pagamento confirmado. Saldo restante: " + moeda(resultado.getSaldoRestante()) + ".");
        });
    }

    /**
     * Encerra a locação selecionada quando o saldo já está zerado.
     */
    @FXML
    private void encerrarQuitada() {
        if (!this.exigirSelecao()) {
            return;
        }
        if (this.executar(() -> this.model.encerrarLocacaoQuitada(this.selecionada.getLocacao().getId()))) {
            this.informar("Locação encerrada.");
        }
    }

    /**
     * Registra um problema de pagamento no histórico do cliente.
     */
    @FXML
    private void registrarProblema() {
        if (!this.exigirSelecao()) {
            return;
        }
        if (this.executar(() -> this.model.registrarProblemaPagamento(this.selecionada.getLocacao().getId(), this.campoProblema.getText()))) {
            this.campoProblema.clear();
            this.informar("Problema de pagamento registrado no histórico do cliente.");
        }
    }

    /**
     * Recarrega a lista de notas com saldo pendente.
     */
    private void carregar() {
        this.executar(() -> this.tabelaNotas.setItems(FXCollections.observableArrayList(this.model.listarNotasPendentes())));
    }

    /**
     * Exibe itens, pagamentos e cartões aceitos da nota escolhida.
     *
     * @param situacao nota escolhida, ou nula
     */
    private void selecionar(SituacaoFinanceira situacao) {
        this.selecionada = situacao;
        if (situacao == null) {
            this.rotuloSelecionada.setText("Selecione uma nota");
            this.tabelaItens.getItems().clear();
            this.tabelaPagamentos.getItems().clear();
            this.campoCartao.getItems().clear();
            this.campoValor.clear();
            return;
        }
        this.rotuloSelecionada.setText("Locação " + situacao.getLocacao().getId() + " - " + situacao.getCliente()
                + " - saldo " + moeda(situacao.getSaldo()));
        this.campoValor.setText(situacao.getSaldo().toPlainString());
        this.executar(() -> {
            this.tabelaItens.setItems(FXCollections.observableArrayList(this.model.listarItens(situacao.getNota().getId())));
            this.tabelaPagamentos.setItems(FXCollections.observableArrayList(this.model.listarPagamentos(situacao.getNota().getId())));
            this.campoCartao.setItems(FXCollections.observableArrayList(this.model.listarCartoesParaPagamento(situacao.getLocacao().getId())));
        });
    }

    /**
     * Verifica se há nota selecionada; caso contrário avisa o usuário.
     *
     * @return {@code true} se há nota selecionada; caso contrário avisa o usuário
     */
    private boolean exigirSelecao() {
        if (this.selecionada == null) {
            this.avisar("Selecione uma nota na lista.");
            return false;
        }
        return true;
    }
}
