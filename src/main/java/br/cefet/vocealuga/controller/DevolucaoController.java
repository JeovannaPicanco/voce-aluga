package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.DadosDevolucao;
import br.cefet.vocealuga.model.DevolucaoModel;
import br.cefet.vocealuga.model.ItemCobranca;
import br.cefet.vocealuga.model.LocacaoEmCurso;
import br.cefet.vocealuga.model.Modelos;
import br.cefet.vocealuga.model.ResumoDevolucao;
import br.cefet.vocealuga.model.entity.Filial;
import br.cefet.vocealuga.model.observer.Observador;
import br.cefet.vocealuga.model.observer.Observavel;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/**
 * Controlador da visão de devolução do carro (diagrama 07): seleção da locação,
 * registro do retorno e da vistoria, conferência da cobrança e emissão da nota.
 */
public class DevolucaoController extends ControladorTela implements Observador {

    /** Model de devolução, observado por esta visão. */
    private final DevolucaoModel model;
    /** Seletor de visões, usado para ir ao pagamento. */
    private final Navegador navegador;
    /** Filial do agente, sugerida como filial de retorno. */
    private final Long filialSessao;

    @FXML private TableView<LocacaoEmCurso> tabelaLocacoes;
    @FXML private TableColumn<LocacaoEmCurso, String> colunaLocacao;
    @FXML private TableColumn<LocacaoEmCurso, String> colunaCliente;
    @FXML private TableColumn<LocacaoEmCurso, String> colunaCarro;
    @FXML private TableColumn<LocacaoEmCurso, String> colunaPrevista;
    @FXML private TableColumn<LocacaoEmCurso, String> colunaSituacao;

    @FXML private Label rotuloSelecionada;
    @FXML private ComboBox<Filial> campoFilial;
    @FXML private DatePicker campoData;
    @FXML private TextField campoHora;
    @FXML private TextField campoKm;
    @FXML private TextArea campoCondicoes;
    @FXML private CheckBox campoDano;
    @FXML private CheckBox campoResponsavel;
    @FXML private TextField campoValorDano;
    @FXML private CheckBox campoTanqueCheio;
    @FXML private TextField campoValorCombustivel;
    @FXML private TextArea campoAcidente;

    @FXML private TableView<ItemCobranca> tabelaItens;
    @FXML private TableColumn<ItemCobranca, String> colunaItemTipo;
    @FXML private TableColumn<ItemCobranca, String> colunaItemDescricao;
    @FXML private TableColumn<ItemCobranca, String> colunaItemValor;
    @FXML private Label rotuloTotal;
    @FXML private Button botaoPagamento;

    /** Locação escolhida na lista; nula quando nenhuma está selecionada. */
    private LocacaoEmCurso selecionada;

    /**
     * @param modelos   Models da aplicação
     * @param navegador seletor de visões, usado para seguir ao pagamento
     */
    public DevolucaoController(Modelos modelos, Navegador navegador) {
        this.model = modelos.getDevolucao();
        this.navegador = navegador;
        this.filialSessao = modelos.getSessao().getFilialId();
    }

    /**
     * Configura tabelas e campos e passa a observar o Model.
     */
    @FXML
    private void initialize() {
        coluna(colunaLocacao, l -> String.valueOf(l.locacao().getId()));
        coluna(colunaCliente, LocacaoEmCurso::cliente);
        coluna(colunaCarro, LocacaoEmCurso::carro);
        coluna(colunaPrevista, l -> formatar(l.locacao().getDevolucaoPrevista()));
        coluna(colunaSituacao, l -> l.atrasada() ? "Atrasada (" + l.horasAtraso() + " h)" : "No prazo");
        coluna(colunaItemTipo, i -> i.tipo().toString());
        coluna(colunaItemDescricao, ItemCobranca::descricao);
        coluna(colunaItemValor, i -> moeda(i.valor()));
        campoResponsavel.disableProperty().bind(campoDano.selectedProperty().not());
        campoValorDano.disableProperty().bind(campoResponsavel.selectedProperty().not().or(campoDano.selectedProperty().not()));
        campoValorCombustivel.disableProperty().bind(campoTanqueCheio.selectedProperty());
        tabelaLocacoes.getSelectionModel().selectedItemProperty().addListener((obs, antes, locacao) -> selecionar(locacao));
        executar(() -> campoFilial.setItems(FXCollections.observableArrayList(model.listarFiliais())));
        model.adicionarObservador(this);
        carregar();
        selecionar(null);
    }

    /**
     * Deixa de observar o Model ao sair da visão.
     */
    @Override
    public void aoSair() {
        model.removerObservador(this);
    }

    /**
     * Recarrega a lista de locações quando o Model muda.
     *
     * @param origem Model que mudou
     */
    @Override
    public void atualizar(Observavel origem) {
        carregar();
    }

    /**
     * Calcula e exibe a cobrança sem gravar.
     */
    @FXML
    private void calcular() {
        if (!exigirSelecao()) {
            return;
        }
        executar(() -> exibir(model.simularCobranca(lerDados())));
    }

    /**
     * Registra a devolução após confirmação do agente.
     */
    @FXML
    private void confirmar() {
        if (!exigirSelecao()) {
            return;
        }
        if (!confirmar("Confirmar a devolução da locação " + selecionada.locacao().getId() + " e emitir a nota fiscal?")) {
            return;
        }
        executar(() -> {
            ResumoDevolucao resumo = model.registrarDevolucao(lerDados());
            exibir(resumo);
            botaoPagamento.setDisable(false);
            StringBuilder mensagem = new StringBuilder("Devolução registrada. Nota fiscal ")
                    .append(resumo.numeroNota()).append(" emitida no valor de ").append(moeda(resumo.total())).append('.');
            resumo.avisos().forEach(aviso -> mensagem.append("\n- ").append(aviso));
            informar(mensagem.toString());
        });
    }

    /**
     * Abre a visão financeira para receber o pagamento.
     */
    @FXML
    private void irParaPagamento() {
        navegador.exibir("financeiro.fxml");
    }

    /**
     * Recarrega a lista de locações em andamento.
     */
    private void carregar() {
        executar(() -> tabelaLocacoes.setItems(FXCollections.observableArrayList(model.listarLocacoesEmAndamento())));
    }

    /**
     * Mostra a locação escolhida e prepara o formulário com valores padrão.
     *
     * @param locacao locação escolhida, ou nula
     */
    private void selecionar(LocacaoEmCurso locacao) {
        selecionada = locacao;
        rotuloSelecionada.setText(locacao == null ? "Selecione uma locação"
                : "Locação " + locacao.locacao().getId() + " - " + locacao.cliente() + " - " + locacao.carro());
        LocalDateTime agora = LocalDateTime.now();
        campoData.setValue(agora.toLocalDate());
        campoHora.setText(agora.format(FORMATO_HORA));
        campoKm.setText(locacao == null || locacao.locacao().getKmSaida() == null ? "" : String.valueOf(locacao.locacao().getKmSaida()));
        campoFilial.getItems().stream()
                .filter(f -> locacao != null && f.getId().equals(filialSessao))
                .findFirst()
                .ifPresentOrElse(f -> campoFilial.setValue(f), () -> campoFilial.setValue(null));
        campoCondicoes.clear();
        campoDano.setSelected(false);
        campoResponsavel.setSelected(false);
        campoValorDano.clear();
        campoTanqueCheio.setSelected(true);
        campoValorCombustivel.clear();
        campoAcidente.clear();
        tabelaItens.getItems().clear();
        rotuloTotal.setText("");
        botaoPagamento.setDisable(true);
    }

    /**
     * @return dados do formulário convertidos para o Model
     */
    private DadosDevolucao lerDados() {
        return new DadosDevolucao(
                selecionada.locacao().getId(),
                campoFilial.getValue() == null ? null : campoFilial.getValue().getId(),
                lerDataHora(campoData, campoHora, "retorno"),
                lerInteiro(campoKm, "quilometragem de retorno"),
                campoCondicoes.getText(),
                campoDano.isSelected(),
                campoDano.isSelected() && campoResponsavel.isSelected(),
                lerOpcional(campoValorDano, "valor do dano"),
                campoTanqueCheio.isSelected(),
                lerOpcional(campoValorCombustivel, "valor do combustível"),
                campoAcidente.getText());
    }

    /**
     * @param campo campo monetário que pode estar desabilitado ou vazio
     * @param nome  nome do campo, usado na mensagem de erro
     * @return valor digitado, ou nulo se o campo estiver vazio ou desabilitado
     */
    private BigDecimal lerOpcional(TextField campo, String nome) {
        if (campo.isDisabled() || campo.getText() == null || campo.getText().isBlank()) {
            return null;
        }
        return lerValor(campo, nome);
    }

    /**
     * Exibe as parcelas e o total da cobrança.
     *
     * @param resumo resultado do cálculo
     */
    private void exibir(ResumoDevolucao resumo) {
        tabelaItens.setItems(FXCollections.observableArrayList(resumo.itens()));
        rotuloTotal.setText("Total: " + moeda(resumo.total()));
    }

    /**
     * @return {@code true} se há locação selecionada; caso contrário avisa o usuário
     */
    private boolean exigirSelecao() {
        if (selecionada == null) {
            avisar("Selecione uma locação em andamento na lista.");
            return false;
        }
        return true;
    }
}
