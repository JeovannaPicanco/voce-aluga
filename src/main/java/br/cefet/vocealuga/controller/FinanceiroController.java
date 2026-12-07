package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.DevolucaoModel;
import br.cefet.vocealuga.model.Modelos;
import br.cefet.vocealuga.model.PagamentoModel;
import br.cefet.vocealuga.model.ResultadoPagamento;
import br.cefet.vocealuga.model.SituacaoFinanceira;
import br.cefet.vocealuga.model.entity.CartaoCredito;
import br.cefet.vocealuga.model.entity.NotaFiscalItem;
import br.cefet.vocealuga.model.entity.Pagamento;
import br.cefet.vocealuga.model.entity.enums.FormaPagamento;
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
 * pagamentos, registro de pagamento (RF23) e de problema de pagamento (RF24).
 */
public class FinanceiroController extends ControladorTela implements Observador {

    /** Model de pagamentos, observado por esta visão. */
    private final PagamentoModel model;
    /** Model de devolução, observado para listar novas notas. */
    private final DevolucaoModel devolucao;

    @FXML private TableView<SituacaoFinanceira> tabelaNotas;
    @FXML private TableColumn<SituacaoFinanceira, String> colunaLocacao;
    @FXML private TableColumn<SituacaoFinanceira, String> colunaNota;
    @FXML private TableColumn<SituacaoFinanceira, String> colunaCliente;
    @FXML private TableColumn<SituacaoFinanceira, String> colunaTotal;
    @FXML private TableColumn<SituacaoFinanceira, String> colunaPago;
    @FXML private TableColumn<SituacaoFinanceira, String> colunaPontos;
    @FXML private TableColumn<SituacaoFinanceira, String> colunaSaldo;

    @FXML private Label rotuloSelecionada;
    @FXML private TableView<NotaFiscalItem> tabelaItens;
    @FXML private TableColumn<NotaFiscalItem, String> colunaItemTipo;
    @FXML private TableColumn<NotaFiscalItem, String> colunaItemDescricao;
    @FXML private TableColumn<NotaFiscalItem, String> colunaItemValor;
    @FXML private TableColumn<NotaFiscalItem, String> colunaItemPontos;
    @FXML private TableView<Pagamento> tabelaPagamentos;
    @FXML private TableColumn<Pagamento, String> colunaPagData;
    @FXML private TableColumn<Pagamento, String> colunaPagForma;
    @FXML private TableColumn<Pagamento, String> colunaPagValor;
    @FXML private TableColumn<Pagamento, String> colunaPagStatus;

    @FXML private ComboBox<FormaPagamento> campoForma;
    @FXML private ComboBox<CartaoCredito> campoCartao;
    @FXML private TextField campoValor;
    @FXML private TextArea campoProblema;

    /** Nota escolhida na lista; nula quando nenhuma está selecionada. */
    private SituacaoFinanceira selecionada;

    /**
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
        coluna(colunaLocacao, s -> String.valueOf(s.locacao().getId()));
        coluna(colunaNota, s -> s.nota().getNumero() == null ? "" : s.nota().getNumero());
        coluna(colunaCliente, SituacaoFinanceira::cliente);
        coluna(colunaTotal, s -> moeda(s.total()));
        coluna(colunaPago, s -> moeda(s.pago()));
        coluna(colunaPontos, s -> moeda(s.pontos()));
        coluna(colunaSaldo, s -> moeda(s.saldo()));
        coluna(colunaItemTipo, i -> i.getTipo().toString());
        coluna(colunaItemDescricao, NotaFiscalItem::getDescricao);
        coluna(colunaItemValor, i -> moeda(i.getValor()));
        coluna(colunaItemPontos, i -> Boolean.TRUE.equals(i.getElegivelPontos()) ? "Sim" : "Não");
        coluna(colunaPagData, p -> formatar(p.getPagoEm()));
        coluna(colunaPagForma, p -> p.getForma().toString());
        coluna(colunaPagValor, p -> moeda(p.getValor()));
        coluna(colunaPagStatus, p -> p.getStatus().toString());
        campoForma.setItems(FXCollections.observableArrayList(FormaPagamento.values()));
        campoForma.setValue(FormaPagamento.DINHEIRO);
        campoCartao.disableProperty().bind(campoForma.valueProperty().isNotEqualTo(FormaPagamento.CARTAO_CREDITO));
        tabelaNotas.getSelectionModel().selectedItemProperty().addListener((obs, antes, nota) -> selecionar(nota));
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
     * Recarrega a lista de notas mantendo a seleção quando possível.
     *
     * @param origem Model que mudou
     */
    @Override
    public void atualizar(Observavel origem) {
        Long locacaoId = selecionada == null ? null : selecionada.locacao().getId();
        carregar();
        if (locacaoId != null) {
            tabelaNotas.getItems().stream()
                    .filter(s -> s.locacao().getId().equals(locacaoId))
                    .findFirst()
                    .ifPresent(s -> tabelaNotas.getSelectionModel().select(s));
        }
    }

    /**
     * Registra o pagamento informado (RF23).
     */
    @FXML
    private void registrarPagamento() {
        if (!exigirSelecao()) {
            return;
        }
        executar(() -> {
            FormaPagamento forma = campoForma.getValue();
            Long cartaoId = forma == FormaPagamento.CARTAO_CREDITO && campoCartao.getValue() != null
                    ? campoCartao.getValue().getId() : null;
            ResultadoPagamento resultado = model.registrarPagamento(selecionada.locacao().getId(), forma, cartaoId,
                    lerValor(campoValor, "valor do pagamento"));
            informar(resultado.locacaoEncerrada()
                    ? "Pagamento confirmado. Locação quitada e encerrada."
                    : "Pagamento confirmado. Saldo restante: " + moeda(resultado.saldoRestante()) + ".");
        });
    }

    /**
     * Encerra a locação selecionada quando o saldo já está zerado (RF34).
     */
    @FXML
    private void encerrarQuitada() {
        if (!exigirSelecao()) {
            return;
        }
        if (executar(() -> model.encerrarLocacaoQuitada(selecionada.locacao().getId()))) {
            informar("Locação encerrada.");
        }
    }

    /**
     * Registra um problema de pagamento no histórico do cliente (RF24).
     */
    @FXML
    private void registrarProblema() {
        if (!exigirSelecao()) {
            return;
        }
        if (executar(() -> model.registrarProblemaPagamento(selecionada.locacao().getId(), campoProblema.getText()))) {
            campoProblema.clear();
            informar("Problema de pagamento registrado no histórico do cliente.");
        }
    }

    /**
     * Recarrega a lista de notas com saldo pendente.
     */
    private void carregar() {
        executar(() -> tabelaNotas.setItems(FXCollections.observableArrayList(model.listarNotasPendentes())));
    }

    /**
     * Exibe itens, pagamentos e cartões aceitos da nota escolhida.
     *
     * @param situacao nota escolhida, ou nula
     */
    private void selecionar(SituacaoFinanceira situacao) {
        selecionada = situacao;
        if (situacao == null) {
            rotuloSelecionada.setText("Selecione uma nota");
            tabelaItens.getItems().clear();
            tabelaPagamentos.getItems().clear();
            campoCartao.getItems().clear();
            campoValor.clear();
            return;
        }
        rotuloSelecionada.setText("Locação " + situacao.locacao().getId() + " - " + situacao.cliente()
                + " - saldo " + moeda(situacao.saldo()));
        campoValor.setText(situacao.saldo().toPlainString());
        executar(() -> {
            tabelaItens.setItems(FXCollections.observableArrayList(model.listarItens(situacao.nota().getId())));
            tabelaPagamentos.setItems(FXCollections.observableArrayList(model.listarPagamentos(situacao.nota().getId())));
            campoCartao.setItems(FXCollections.observableArrayList(model.listarCartoesParaPagamento(situacao.locacao().getId())));
        });
    }

    /**
     * @return {@code true} se há nota selecionada; caso contrário avisa o usuário
     */
    private boolean exigirSelecao() {
        if (selecionada == null) {
            avisar("Selecione uma nota na lista.");
            return false;
        }
        return true;
    }
}
