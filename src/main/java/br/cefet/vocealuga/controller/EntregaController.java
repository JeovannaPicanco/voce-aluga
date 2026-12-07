package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.EntregaModel;
import br.cefet.vocealuga.model.Modelos;
import br.cefet.vocealuga.model.NaoComparecimentoModel;
import br.cefet.vocealuga.model.dto.customer.CartaoCredito;
import br.cefet.vocealuga.model.dto.customer.Cliente;
import br.cefet.vocealuga.model.dto.operation.ChecklistVistoria;
import br.cefet.vocealuga.model.dto.operation.DadosEntrega;
import br.cefet.vocealuga.model.dto.operation.EntregaPendente;
import br.cefet.vocealuga.model.dto.rental.Locacao;
import br.cefet.vocealuga.model.observer.Observador;
import br.cefet.vocealuga.model.observer.Observavel;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;

/**
 * Controlador da visão de entrega do carro e de registro do não
 * comparecimento na retirada.
 */
public class EntregaController extends ControladorTela implements Observador {

    /** Model da entrega do carro. */
    private final EntregaModel model;
    /** Model do não comparecimento. */
    private final NaoComparecimentoModel naoComparecimento;

    /** Tabela de reservas alocadas até hoje e locações programadas. */
    @FXML private TableView<EntregaPendente> tabelaPendentes;
    /** Coluna "Origem" de {@link #tabelaPendentes}. */
    @FXML private TableColumn<EntregaPendente, String> colunaOrigem;
    /** Coluna "Cliente" de {@link #tabelaPendentes}. */
    @FXML private TableColumn<EntregaPendente, String> colunaCliente;
    /** Coluna "Carro" de {@link #tabelaPendentes}. */
    @FXML private TableColumn<EntregaPendente, String> colunaCarro;
    /** Coluna "Retirada" de {@link #tabelaPendentes}. */
    @FXML private TableColumn<EntregaPendente, String> colunaRetirada;
    /** Coluna "Valor estimado" de {@link #tabelaPendentes}. */
    @FXML private TableColumn<EntregaPendente, String> colunaValor;

    /** Rótulo com o cliente da entrega selecionada. */
    @FXML private Label rotuloCliente;
    /** Rótulo com o carro da entrega selecionada. */
    @FXML private Label rotuloCarro;
    /** Rótulo com o valor estimado da entrega selecionada. */
    @FXML private Label rotuloValor;
    /** Seletor "Cliente cadastrado". */
    @FXML private ComboBox<Cliente> campoAdicional;
    /** Lista de motoristas autorizados. */
    @FXML private ListView<Cliente> listaAdicionais;
    /** Seletor "Motorista responsável". */
    @FXML private ComboBox<Cliente> campoResponsavel;
    /** Seletor "2. Cartão garantidor". */
    @FXML private ComboBox<CartaoCredito> campoCartao;
    /** Caixa de seleção "Não aparenta estar alcoolizado, drogado ou incapaz de dirigir". */
    @FXML private CheckBox campoApto;
    /** Caixa de seleção "Pneus". */
    @FXML private CheckBox campoPneus;
    /** Caixa de seleção "Freios". */
    @FXML private CheckBox campoFreios;
    /** Caixa de seleção "Luzes". */
    @FXML private CheckBox campoLuzes;
    /** Caixa de seleção "Escapamento". */
    @FXML private CheckBox campoEscapamento;
    /** Caixa de seleção "Limpadores". */
    @FXML private CheckBox campoLimpadores;
    /** Caixa de seleção "Limpeza". */
    @FXML private CheckBox campoLimpeza;
    /** Caixa de seleção "Tanque cheio". */
    @FXML private CheckBox campoTanque;
    /** Caixa de seleção "Óleo e água". */
    @FXML private CheckBox campoOleoAgua;
    /** Caixa de seleção "Conformidade legal". */
    @FXML private CheckBox campoConformidade;
    /** Área de texto "Observações da vistoria". */
    @FXML private TextArea campoObservacoes;

    /** Entrega pendente selecionada na lista. */
    private EntregaPendente selecionada;
    /** Motorista principal da entrega selecionada. */
    private Cliente principal;
    /** Clientes cadastrados, candidatos a motorista adicional. */
    private List<Cliente> clientes = List.of();
    /** Indica que a lista está sendo recarregada, para não reiniciar o formulário em preenchimento. */
    private boolean recarregando;

    /**
     * Cria o controlador com os Models e o seletor de visões informados.
     *
     * @param modelos   Models da aplicação
     * @param navegador seletor de visões
     */
    public EntregaController(Modelos modelos, Navegador navegador) {
        this.model = modelos.getEntrega();
        this.naoComparecimento = modelos.getNaoComparecimento();
    }

    /**
     * Prepara as colunas, as listas e passa a observar os Models.
     */
    @FXML
    private void initialize() {
        coluna(colunaOrigem, EntregaPendente::origem);
        coluna(colunaCliente, EntregaPendente::getCliente);
        coluna(colunaCarro, EntregaPendente::getCarro);
        coluna(colunaRetirada, e -> formatar(e.getRetiradaPrevista()));
        coluna(colunaValor, e -> moeda(e.getValorEstimado()));
        tabelaPendentes.getSelectionModel().selectedItemProperty().addListener((obs, antes, item) -> {
            if (!recarregando) {
                selecionar(item);
            }
        });
        model.adicionarObservador(this);
        naoComparecimento.adicionarObservador(this);
        executar(() -> clientes = model.listarClientes());
        carregarPendentes();
        selecionar(null);
    }

    /**
     * Deixa de observar os Models ao sair da visão.
     */
    @Override
    public void aoSair() {
        this.model.removerObservador(this);
        this.naoComparecimento.removerObservador(this);
    }

    /**
     * Recarrega a lista de entregas pendentes quando um Model muda.
     *
     * @param origem Model que mudou
     */
    @Override
    public void atualizar(Observavel origem) {
        this.carregarPendentes();
    }

    /**
     * Recarrega a lista de entregas pendentes mantendo a entrega em atendimento
     * selecionada e o formulário preenchido, inclusive após uma tentativa recusada.
     */
    @FXML
    private void carregarPendentes() {
        EntregaPendente anterior = selecionada;
        recarregando = true;
        try {
            executar(() -> tabelaPendentes.setItems(FXCollections.observableArrayList(model.listarEntregasPendentes())));
            EntregaPendente mesma = anterior == null ? null : tabelaPendentes.getItems().stream()
                    .filter(item -> mesmaEntrega(item, anterior))
                    .findFirst()
                    .orElse(null);
            if (mesma != null) {
                tabelaPendentes.getSelectionModel().select(mesma);
                selecionada = mesma;
            }
        } finally {
            recarregando = false;
        }
        if (anterior != null && selecionada == anterior) {
            selecionar(null);
        }
    }

    /**
     * @param item     entrega da lista recarregada
     * @param anterior entrega que estava selecionada
     * @return {@code true} se ambas se referem à mesma reserva ou à mesma locação
     */
    private static boolean mesmaEntrega(EntregaPendente item, EntregaPendente anterior) {
        if (anterior.getReservaId() != null) {
            return Objects.equals(item.getReservaId(), anterior.getReservaId());
        }
        return Objects.equals(item.getLocacaoId(), anterior.getLocacaoId());
    }

    /**
     * Acrescenta o cliente escolhido como motorista adicional autorizado.
     */
    @FXML
    private void adicionarMotorista() {
        Cliente cliente = this.campoAdicional.getValue();
        if (cliente == null || this.principal == null) {
            this.avisar("Selecione uma entrega e o cliente a autorizar.");
            return;
        }
        boolean repetido = Objects.equals(cliente.getId(), this.principal.getId())
                || this.listaAdicionais.getItems().stream().anyMatch(c -> Objects.equals(c.getId(), cliente.getId()));
        if (!repetido) {
            this.listaAdicionais.getItems().add(cliente);
            this.atualizarMotoristas();
        }
    }

    /**
     * Retira o motorista adicional selecionado da lista de autorizados.
     */
    @FXML
    private void removerMotorista() {
        Cliente cliente = this.listaAdicionais.getSelectionModel().getSelectedItem();
        if (cliente != null) {
            this.listaAdicionais.getItems().remove(cliente);
            this.atualizarMotoristas();
        }
    }

    /**
     * Executa a entrega do carro e informa o resultado ou as pendências que a bloquearam.
     */
    @FXML
    private void liberarCarro() {
        if (this.selecionada == null) {
            this.avisar("Selecione a reserva ou locação a entregar.");
            return;
        }
        Locacao[] entregue = new Locacao[1];
        boolean concluida = this.executar(() -> {
            Cliente responsavel = this.campoResponsavel.getValue();
            CartaoCredito cartao = this.campoCartao.getValue();
            entregue[0] = this.model.realizarEntrega(new DadosEntrega(
                    this.selecionada.getReservaId(),
                    this.selecionada.getLocacaoId(),
                    this.listaAdicionais.getItems().stream().map(Cliente::getId).toList(),
                    responsavel == null ? null : responsavel.getId(),
                    cartao == null ? null : cartao.getId(),
                    this.campoApto.isSelected(),
                    new ChecklistVistoria(this.campoPneus.isSelected(), this.campoFreios.isSelected(), this.campoLuzes.isSelected(),
                            this.campoEscapamento.isSelected(), this.campoLimpadores.isSelected(), this.campoLimpeza.isSelected(),
                            this.campoTanque.isSelected(), this.campoOleoAgua.isSelected(), this.campoConformidade.isSelected()),
                    this.campoObservacoes.getText()));
        });
        if (concluida) {
            this.informar("Carro liberado. Locação #" + entregue[0].getId() + " em andamento, quilometragem de saída "
                    + entregue[0].getKmSaida() + " km.");
            this.selecionar(null);
        }
    }

    /**
     * Registra o não comparecimento do cliente da reserva selecionada.
     */
    @FXML
    private void registrarNaoComparecimento() {
        if (this.selecionada == null || this.selecionada.getReservaId() == null) {
            this.avisar("Selecione uma reserva alocada.");
            return;
        }
        if (!this.confirmar("Registrar o não comparecimento do cliente da reserva #" + this.selecionada.getReservaId() + "?")) {
            return;
        }
        String[] resultado = new String[1];
        if (this.executar(() -> resultado[0] = this.naoComparecimento.registrarNaoComparecimento(this.selecionada.getReservaId()))) {
            this.informar(resultado[0]);
            this.selecionar(null);
        }
    }

    /**
     * Exibe os dados da entrega selecionada e reinicia o formulário.
     *
     * @param item entrega pendente selecionada, ou nulo
     */
    private void selecionar(EntregaPendente item) {
        this.selecionada = item;
        this.principal = null;
        this.listaAdicionais.getItems().clear();
        this.campoApto.setSelected(false);
        for (CheckBox caixa : List.of(this.campoPneus, this.campoFreios, this.campoLuzes, this.campoEscapamento, this.campoLimpadores,
                this.campoLimpeza, this.campoTanque, this.campoOleoAgua, this.campoConformidade)) {
            caixa.setSelected(false);
        }
        this.campoObservacoes.clear();
        this.rotuloCliente.setText(item == null ? "-" : item.getCliente());
        this.rotuloCarro.setText(item == null ? "-" : item.getCarro());
        this.rotuloValor.setText(item == null || item.getValorEstimado() == null ? "-" : moeda(item.getValorEstimado()));
        if (item != null && item.getClienteId() != null) {
            this.executar(() -> this.principal = this.model.buscarCliente(item.getClienteId()));
        }
        this.atualizarMotoristas();
    }

    /**
     * Atualiza as opções de motorista responsável e de cartão garantidor a partir
     * dos motoristas autorizados (o principal e os adicionais) e deixa como
     * candidatos a adicional apenas os clientes que ainda não estão autorizados.
     */
    private void atualizarMotoristas() {
        campoAdicional.setValue(null);
        campoAdicional.setItems(FXCollections.observableArrayList(clientes.stream()
                .filter(c -> principal == null || !Objects.equals(c.getId(), principal.getId()))
                .filter(c -> listaAdicionais.getItems().stream().noneMatch(a -> Objects.equals(a.getId(), c.getId())))
                .toList()));
        List<Cliente> autorizados = new ArrayList<>();
        if (this.principal != null) {
            autorizados.add(this.principal);
        }
        autorizados.addAll(this.listaAdicionais.getItems());
        Cliente responsavel = this.campoResponsavel.getValue();
        this.campoResponsavel.setItems(FXCollections.observableArrayList(autorizados));
        this.campoResponsavel.setValue(autorizados.stream()
                .filter(c -> responsavel != null && Objects.equals(c.getId(), responsavel.getId()))
                .findFirst()
                .orElse(this.principal));
        this.executar(() -> {
            this.campoCartao.setItems(FXCollections.observableArrayList(
                    this.model.listarCartoesDosMotoristas(autorizados.stream().map(Cliente::getId).toList())));
            if (!this.campoCartao.getItems().isEmpty()) {
                this.campoCartao.setValue(this.campoCartao.getItems().get(0));
            }
        });
    }
}
