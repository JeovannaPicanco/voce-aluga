package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.DevolucaoModel;
import br.cefet.vocealuga.model.Modelos;
import br.cefet.vocealuga.model.dto.admin.Filial;
import br.cefet.vocealuga.model.dto.operation.DadosDevolucao;
import br.cefet.vocealuga.model.dto.operation.ItemCobranca;
import br.cefet.vocealuga.model.dto.operation.LocacaoEmCurso;
import br.cefet.vocealuga.model.dto.operation.ResumoDevolucao;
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
 * Controlador da visão de devolução do carro: seleção da locação,
 * registro do retorno e da vistoria, conferência da cobrança e emissão da nota.
 */
public class DevolucaoController extends ControladorTela implements Observador {

    /** Model de devolução, observado por esta visão. */
    private final DevolucaoModel model;
    /** Seletor de visões, usado para ir ao pagamento. */
    private final Navegador navegador;
    /** Filial do agente, sugerida como filial de retorno. */
    private final Long filialSessao;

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
    /** Coluna "Situação" de {@link #tabelaLocacoes}. */
    @FXML private TableColumn<LocacaoEmCurso, String> colunaSituacao;

    /** Rótulo com a locação selecionada. */
    @FXML private Label rotuloSelecionada;
    /** Seletor "Filial de retorno". */
    @FXML private ComboBox<Filial> campoFilial;
    /** Seletor de data "Data e hora do retorno". */
    @FXML private DatePicker campoData;
    /** Campo de texto da hora (HH:mm) de "Data e hora do retorno". */
    @FXML private TextField campoHora;
    /** Campo de texto "Quilometragem". */
    @FXML private TextField campoKm;
    /** Área de texto "Pneus, freios, luzes, limpeza, lataria". */
    @FXML private TextArea campoCondicoes;
    /** Caixa de seleção "Dano". */
    @FXML private CheckBox campoDano;
    /** Caixa de seleção "Dano". */
    @FXML private CheckBox campoResponsavel;
    /** Campo de texto "Dano". */
    @FXML private TextField campoValorDano;
    /** Caixa de seleção "Combustível". */
    @FXML private CheckBox campoTanqueCheio;
    /** Campo de texto "Combustível". */
    @FXML private TextField campoValorCombustivel;
    /** Área de texto "Relato do acidente, se houve". */
    @FXML private TextArea campoAcidente;

    /** Tabela de cobrança. */
    @FXML private TableView<ItemCobranca> tabelaItens;
    /** Coluna "Tipo" de {@link #tabelaItens}. */
    @FXML private TableColumn<ItemCobranca, String> colunaItemTipo;
    /** Coluna "Descrição" de {@link #tabelaItens}. */
    @FXML private TableColumn<ItemCobranca, String> colunaItemDescricao;
    /** Coluna "Valor" de {@link #tabelaItens}. */
    @FXML private TableColumn<ItemCobranca, String> colunaItemValor;
    /** Rótulo com o total da cobrança. */
    @FXML private Label rotuloTotal;
    /** Botão "Ir para o pagamento". */
    @FXML private Button botaoPagamento;

    /** Locação escolhida na lista; nula quando nenhuma está selecionada. */
    private LocacaoEmCurso selecionada;

    /**
     * Cria o controlador com os Models e o seletor de visões informados.
     *
     * @param modelos   Models da aplicação
     * @param navegador {@link #navegador}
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
        coluna(this.colunaLocacao, l -> String.valueOf(l.getLocacao().getId()));
        coluna(this.colunaCliente, LocacaoEmCurso::getCliente);
        coluna(this.colunaCarro, LocacaoEmCurso::getCarro);
        coluna(this.colunaPrevista, l -> formatar(l.getLocacao().getDevolucaoPrevista()));
        coluna(this.colunaSituacao, l -> l.atrasada() ? "Atrasada (" + l.getHorasAtraso() + " h)" : "No prazo");
        coluna(this.colunaItemTipo, i -> i.getTipo().toString());
        coluna(this.colunaItemDescricao, ItemCobranca::getDescricao);
        coluna(this.colunaItemValor, i -> moeda(i.getValor()));
        this.campoResponsavel.disableProperty().bind(this.campoDano.selectedProperty().not());
        this.campoValorDano.disableProperty().bind(this.campoResponsavel.selectedProperty().not().or(this.campoDano.selectedProperty().not()));
        this.campoValorCombustivel.disableProperty().bind(this.campoTanqueCheio.selectedProperty());
        this.tabelaLocacoes.getSelectionModel().selectedItemProperty().addListener((obs, antes, locacao) -> this.selecionar(locacao));
        this.executar(() -> this.campoFilial.setItems(FXCollections.observableArrayList(this.model.listarFiliais())));
        this.model.adicionarObservador(this);
        this.carregar();
        this.selecionar(null);
    }

    /**
     * Deixa de observar o Model ao sair da visão.
     */
    @Override
    public void aoSair() {
        this.model.removerObservador(this);
    }

    /**
     * Recarrega a lista de locações quando o Model muda.
     *
     * @param origem Model que mudou
     */
    @Override
    public void atualizar(Observavel origem) {
        this.carregar();
    }

    /**
     * Calcula e exibe a cobrança sem gravar.
     */
    @FXML
    private void calcular() {
        if (!this.exigirSelecao()) {
            return;
        }
        this.executar(() -> this.exibir(this.model.simularCobranca(this.lerDados())));
    }

    /**
     * Registra a devolução após confirmação do agente.
     */
    @FXML
    private void confirmar() {
        if (!this.exigirSelecao()) {
            return;
        }
        if (!this.confirmar("Confirmar a devolução da locação " + this.selecionada.getLocacao().getId() + " e emitir a nota fiscal?")) {
            return;
        }
        this.executar(() -> {
            ResumoDevolucao resumo = this.model.registrarDevolucao(this.lerDados());
            this.exibir(resumo);
            this.botaoPagamento.setDisable(false);
            StringBuilder mensagem = new StringBuilder("Devolução registrada. Nota fiscal ")
                    .append(resumo.getNumeroNota()).append(" emitida no valor de ").append(moeda(resumo.getTotal())).append('.');
            resumo.getAvisos().forEach(aviso -> mensagem.append("\n- ").append(aviso));
            this.informar(mensagem.toString());
        });
    }

    /**
     * Abre a visão financeira para receber o pagamento.
     */
    @FXML
    private void irParaPagamento() {
        this.navegador.exibir("financeiro.fxml");
    }

    /**
     * Recarrega a lista de locações em andamento.
     */
    private void carregar() {
        this.executar(() -> this.tabelaLocacoes.setItems(FXCollections.observableArrayList(this.model.listarLocacoesEmAndamento())));
    }

    /**
     * Mostra a locação escolhida e prepara o formulário com valores padrão.
     *
     * @param locacao locação escolhida, ou nula
     */
    private void selecionar(LocacaoEmCurso locacao) {
        this.selecionada = locacao;
        this.rotuloSelecionada.setText(locacao == null ? "Selecione uma locação"
                : "Locação " + locacao.getLocacao().getId() + " - " + locacao.getCliente() + " - " + locacao.getCarro());
        LocalDateTime agora = LocalDateTime.now();
        campoData.setValue(agora.toLocalDate());
        campoHora.setText(agora.format(FORMATO_HORA));
        campoKm.setText(locacao == null || locacao.getLocacao().getKmSaida() == null ? "" : String.valueOf(locacao.getLocacao().getKmSaida()));
        campoFilial.getItems().stream()
                .filter(f -> locacao != null && f.getId().equals(filialSessao))
                .findFirst()
                .ifPresentOrElse(f -> this.campoFilial.setValue(f), () -> this.campoFilial.setValue(null));
        this.campoCondicoes.clear();
        this.campoDano.setSelected(false);
        this.campoResponsavel.setSelected(false);
        this.campoValorDano.clear();
        this.campoTanqueCheio.setSelected(true);
        this.campoValorCombustivel.clear();
        this.campoAcidente.clear();
        this.tabelaItens.getItems().clear();
        this.rotuloTotal.setText("");
        this.botaoPagamento.setDisable(true);
    }

    /**
     * Lê dados do formulário convertidos para o Model.
     *
     * @return dados do formulário convertidos para o Model
     */
    private DadosDevolucao lerDados() {
        return new DadosDevolucao(
                this.selecionada.getLocacao().getId(),
                this.campoFilial.getValue() == null ? null : this.campoFilial.getValue().getId(),
                this.lerDataHora(this.campoData, this.campoHora, "retorno"),
                this.lerInteiro(this.campoKm, "quilometragem de retorno"),
                this.campoCondicoes.getText(),
                this.campoDano.isSelected(),
                this.campoDano.isSelected() && this.campoResponsavel.isSelected(),
                this.lerOpcional(this.campoValorDano, "valor do dano"),
                this.campoTanqueCheio.isSelected(),
                this.lerOpcional(this.campoValorCombustivel, "valor do combustível"),
                this.campoAcidente.getText());
    }

    /**
     * Lê o valor monetário do campo quando ele está habilitado e preenchido.
     *
     * @param campo campo monetário que pode estar desabilitado ou vazio
     * @param nome  nome do campo, usado na mensagem de erro
     * @return valor digitado, ou nulo se o campo estiver vazio ou desabilitado
     */
    private BigDecimal lerOpcional(TextField campo, String nome) {
        if (campo.isDisabled() || campo.getText() == null || campo.getText().isBlank()) {
            return null;
        }
        return this.lerValor(campo, nome);
    }

    /**
     * Exibe as parcelas e o total da cobrança.
     *
     * @param resumo resultado do cálculo
     */
    private void exibir(ResumoDevolucao resumo) {
        this.tabelaItens.setItems(FXCollections.observableArrayList(resumo.getItens()));
        this.rotuloTotal.setText("Total: " + moeda(resumo.getTotal()));
    }

    /**
     * Verifica se há locação selecionada; caso contrário avisa o usuário.
     *
     * @return {@code true} se há locação selecionada; caso contrário avisa o usuário
     */
    private boolean exigirSelecao() {
        if (this.selecionada == null) {
            this.avisar("Selecione uma locação em andamento na lista.");
            return false;
        }
        return true;
    }
}
