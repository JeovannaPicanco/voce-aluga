package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.ChecklistVistoria;
import br.cefet.vocealuga.model.DadosEntrega;
import br.cefet.vocealuga.model.EntregaModel;
import br.cefet.vocealuga.model.EntregaPendente;
import br.cefet.vocealuga.model.Modelos;
import br.cefet.vocealuga.model.NaoComparecimentoModel;
import br.cefet.vocealuga.model.entity.CartaoCredito;
import br.cefet.vocealuga.model.entity.Cliente;
import br.cefet.vocealuga.model.entity.Locacao;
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
 * Controlador da visão de entrega do carro (diagrama 05) e de registro do não
 * comparecimento na retirada (diagrama 06).
 */
public class EntregaController extends ControladorTela implements Observador {

    /** Model da entrega do carro. */
    private final EntregaModel model;
    /** Model do não comparecimento. */
    private final NaoComparecimentoModel naoComparecimento;

    @FXML private TableView<EntregaPendente> tabelaPendentes;
    @FXML private TableColumn<EntregaPendente, String> colunaOrigem;
    @FXML private TableColumn<EntregaPendente, String> colunaCliente;
    @FXML private TableColumn<EntregaPendente, String> colunaCarro;
    @FXML private TableColumn<EntregaPendente, String> colunaRetirada;
    @FXML private TableColumn<EntregaPendente, String> colunaValor;

    @FXML private Label rotuloCliente;
    @FXML private Label rotuloCarro;
    @FXML private Label rotuloValor;
    @FXML private ComboBox<Cliente> campoAdicional;
    @FXML private ListView<Cliente> listaAdicionais;
    @FXML private ComboBox<Cliente> campoResponsavel;
    @FXML private ComboBox<CartaoCredito> campoCartao;
    @FXML private CheckBox campoApto;
    @FXML private CheckBox campoPneus;
    @FXML private CheckBox campoFreios;
    @FXML private CheckBox campoLuzes;
    @FXML private CheckBox campoEscapamento;
    @FXML private CheckBox campoLimpadores;
    @FXML private CheckBox campoLimpeza;
    @FXML private CheckBox campoTanque;
    @FXML private CheckBox campoOleoAgua;
    @FXML private CheckBox campoConformidade;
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
        coluna(colunaCliente, EntregaPendente::cliente);
        coluna(colunaCarro, EntregaPendente::carro);
        coluna(colunaRetirada, e -> formatar(e.retiradaPrevista()));
        coluna(colunaValor, e -> moeda(e.valorEstimado()));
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
        model.removerObservador(this);
        naoComparecimento.removerObservador(this);
    }

    /**
     * Recarrega a lista de entregas pendentes quando um Model muda.
     *
     * @param origem Model que mudou
     */
    @Override
    public void atualizar(Observavel origem) {
        carregarPendentes();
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
        if (anterior.reservaId() != null) {
            return Objects.equals(item.reservaId(), anterior.reservaId());
        }
        return Objects.equals(item.locacaoId(), anterior.locacaoId());
    }

    /**
     * Acrescenta o cliente escolhido como motorista adicional autorizado (RF31).
     */
    @FXML
    private void adicionarMotorista() {
        Cliente cliente = campoAdicional.getValue();
        if (cliente == null || principal == null) {
            avisar("Selecione uma entrega e o cliente a autorizar.");
            return;
        }
        boolean repetido = Objects.equals(cliente.getId(), principal.getId())
                || listaAdicionais.getItems().stream().anyMatch(c -> Objects.equals(c.getId(), cliente.getId()));
        if (!repetido) {
            listaAdicionais.getItems().add(cliente);
            atualizarMotoristas();
        }
    }

    /**
     * Retira o motorista adicional selecionado da lista de autorizados.
     */
    @FXML
    private void removerMotorista() {
        Cliente cliente = listaAdicionais.getSelectionModel().getSelectedItem();
        if (cliente != null) {
            listaAdicionais.getItems().remove(cliente);
            atualizarMotoristas();
        }
    }

    /**
     * Executa a entrega do carro e informa o resultado ou as pendências que a bloquearam.
     */
    @FXML
    private void liberarCarro() {
        if (selecionada == null) {
            avisar("Selecione a reserva ou locação a entregar.");
            return;
        }
        Locacao[] entregue = new Locacao[1];
        boolean concluida = executar(() -> {
            Cliente responsavel = campoResponsavel.getValue();
            CartaoCredito cartao = campoCartao.getValue();
            entregue[0] = model.realizarEntrega(new DadosEntrega(
                    selecionada.reservaId(),
                    selecionada.locacaoId(),
                    listaAdicionais.getItems().stream().map(Cliente::getId).toList(),
                    responsavel == null ? null : responsavel.getId(),
                    cartao == null ? null : cartao.getId(),
                    campoApto.isSelected(),
                    new ChecklistVistoria(campoPneus.isSelected(), campoFreios.isSelected(), campoLuzes.isSelected(),
                            campoEscapamento.isSelected(), campoLimpadores.isSelected(), campoLimpeza.isSelected(),
                            campoTanque.isSelected(), campoOleoAgua.isSelected(), campoConformidade.isSelected()),
                    campoObservacoes.getText()));
        });
        if (concluida) {
            informar("Carro liberado. Locação #" + entregue[0].getId() + " em andamento, quilometragem de saída "
                    + entregue[0].getKmSaida() + " km.");
            selecionar(null);
        }
    }

    /**
     * Registra o não comparecimento do cliente da reserva selecionada (RF19, RF39, RF40).
     */
    @FXML
    private void registrarNaoComparecimento() {
        if (selecionada == null || selecionada.reservaId() == null) {
            avisar("Selecione uma reserva alocada.");
            return;
        }
        if (!confirmar("Registrar o não comparecimento do cliente da reserva #" + selecionada.reservaId() + "?")) {
            return;
        }
        String[] resultado = new String[1];
        if (executar(() -> resultado[0] = naoComparecimento.registrarNaoComparecimento(selecionada.reservaId()))) {
            informar(resultado[0]);
            selecionar(null);
        }
    }

    /**
     * Exibe os dados da entrega selecionada e reinicia o formulário.
     *
     * @param item entrega pendente selecionada, ou nulo
     */
    private void selecionar(EntregaPendente item) {
        selecionada = item;
        principal = null;
        listaAdicionais.getItems().clear();
        campoApto.setSelected(false);
        for (CheckBox caixa : List.of(campoPneus, campoFreios, campoLuzes, campoEscapamento, campoLimpadores,
                campoLimpeza, campoTanque, campoOleoAgua, campoConformidade)) {
            caixa.setSelected(false);
        }
        campoObservacoes.clear();
        rotuloCliente.setText(item == null ? "-" : item.cliente());
        rotuloCarro.setText(item == null ? "-" : item.carro());
        rotuloValor.setText(item == null || item.valorEstimado() == null ? "-" : moeda(item.valorEstimado()));
        if (item != null && item.clienteId() != null) {
            executar(() -> principal = model.buscarCliente(item.clienteId()));
        }
        atualizarMotoristas();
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
        if (principal != null) {
            autorizados.add(principal);
        }
        autorizados.addAll(listaAdicionais.getItems());
        Cliente responsavel = campoResponsavel.getValue();
        campoResponsavel.setItems(FXCollections.observableArrayList(autorizados));
        campoResponsavel.setValue(autorizados.stream()
                .filter(c -> responsavel != null && Objects.equals(c.getId(), responsavel.getId()))
                .findFirst()
                .orElse(principal));
        executar(() -> {
            campoCartao.setItems(FXCollections.observableArrayList(
                    model.listarCartoesDosMotoristas(autorizados.stream().map(Cliente::getId).toList())));
            if (!campoCartao.getItems().isEmpty()) {
                campoCartao.setValue(campoCartao.getItems().get(0));
            }
        });
    }
}
