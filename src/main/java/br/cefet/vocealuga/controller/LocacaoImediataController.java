package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.CarroDisponivel;
import br.cefet.vocealuga.model.DadosLocacaoImediata;
import br.cefet.vocealuga.model.LocacaoModel;
import br.cefet.vocealuga.model.Modelos;
import br.cefet.vocealuga.model.entity.CartaoCredito;
import br.cefet.vocealuga.model.entity.Cliente;
import br.cefet.vocealuga.model.entity.Filial;
import br.cefet.vocealuga.model.entity.GrupoCarro;
import br.cefet.vocealuga.model.entity.Locacao;
import br.cefet.vocealuga.model.observer.Observador;
import br.cefet.vocealuga.model.observer.Observavel;
import java.util.Objects;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * Controlador da visão de locação imediata, sem reserva (RF02, diagrama 04).
 */
public class LocacaoImediataController extends ControladorTela implements Observador {

    /** Model da locação imediata. */
    private final LocacaoModel model;
    /** Seletor de visões, usado para seguir para a entrega. */
    private final Navegador navegador;

    @FXML private ComboBox<Cliente> campoCliente;
    @FXML private ComboBox<GrupoCarro> campoGrupo;
    @FXML private DatePicker campoDevolucaoData;
    @FXML private TextField campoDevolucaoHora;
    @FXML private ComboBox<Filial> campoFilialDevolucao;
    @FXML private ComboBox<CartaoCredito> campoCartao;
    @FXML private TableView<CarroDisponivel> tabelaCarros;
    @FXML private TableColumn<CarroDisponivel, String> colunaPlaca;
    @FXML private TableColumn<CarroDisponivel, String> colunaModelo;
    @FXML private TableColumn<CarroDisponivel, String> colunaKm;
    @FXML private Label rotuloResultado;

    /**
     * @param modelos   Models da aplicação
     * @param navegador seletor de visões
     */
    public LocacaoImediataController(Modelos modelos, Navegador navegador) {
        this.model = modelos.getLocacao();
        this.navegador = navegador;
    }

    /**
     * Prepara as colunas e as listas de seleção e passa a observar o Model.
     */
    @FXML
    private void initialize() {
        coluna(colunaPlaca, c -> c.carro().toString());
        coluna(colunaModelo, CarroDisponivel::modelo);
        coluna(colunaKm, c -> String.valueOf(c.carro().getQuilometragemAtual()));
        campoCliente.valueProperty().addListener((obs, antes, cliente) -> carregarCartoes(cliente));
        model.adicionarObservador(this);
        carregarListas();
    }

    /**
     * Deixa de observar o Model ao sair da visão.
     */
    @Override
    public void aoSair() {
        model.removerObservador(this);
    }

    /**
     * Recarrega as listas quando o Model muda.
     *
     * @param origem Model que mudou
     */
    @Override
    public void atualizar(Observavel origem) {
        Cliente cliente = campoCliente.getValue();
        carregarListas();
        if (cliente != null) {
            campoCliente.getItems().stream()
                    .filter(c -> Objects.equals(c.getId(), cliente.getId()))
                    .findFirst()
                    .ifPresent(campoCliente::setValue);
        }
    }

    /**
     * Mostra os carros do grupo livres na filial até a devolução prevista (RF30).
     */
    @FXML
    private void verCarros() {
        executar(() -> {
            GrupoCarro grupo = campoGrupo.getValue();
            tabelaCarros.setItems(FXCollections.observableArrayList(model.simularDisponibilidade(null,
                    grupo == null ? null : grupo.getId(), lerDataHora(campoDevolucaoData, campoDevolucaoHora, "devolução"))));
            if (tabelaCarros.getItems().isEmpty()) {
                avisar("Indisponibilidade para aluguel imediato: não há carro livre do grupo na filial para o período.");
            }
        });
    }

    /**
     * Registra a locação imediata e oferece seguir para a entrega do carro.
     */
    @FXML
    private void registrar() {
        Locacao[] registrada = new Locacao[1];
        if (!executar(() -> {
            Cliente cliente = campoCliente.getValue();
            GrupoCarro grupo = campoGrupo.getValue();
            Filial devolucao = campoFilialDevolucao.getValue();
            CartaoCredito cartao = campoCartao.getValue();
            registrada[0] = model.registrarLocacaoImediata(new DadosLocacaoImediata(
                    cliente == null ? null : cliente.getId(),
                    null,
                    devolucao == null ? null : devolucao.getId(),
                    grupo == null ? null : grupo.getId(),
                    lerDataHora(campoDevolucaoData, campoDevolucaoHora, "devolução"),
                    cartao == null ? null : cartao.getId()));
        })) {
            return;
        }
        Locacao locacao = registrada[0];
        rotuloResultado.setText("Locação #" + locacao.getId() + " registrada com o carro #" + locacao.getCarroId()
                + ". Valor estimado: " + moeda(model.valorEstimado(locacao.getId())));
        tabelaCarros.getItems().clear();
        if (confirmar("Locação imediata #" + locacao.getId() + " registrada.\nDeseja seguir para a entrega do carro?")) {
            navegador.exibir("entrega.fxml");
        }
    }

    /**
     * Carrega clientes, grupos e filiais nas listas de seleção.
     */
    private void carregarListas() {
        executar(() -> {
            campoCliente.setItems(FXCollections.observableArrayList(model.listarClientes()));
            campoGrupo.setItems(FXCollections.observableArrayList(model.listarGrupos()));
            campoFilialDevolucao.setItems(FXCollections.observableArrayList(model.listarFiliais()));
            Long filialAgente = model.filialDaSessao();
            campoFilialDevolucao.getItems().stream()
                    .filter(f -> Objects.equals(f.getId(), filialAgente))
                    .findFirst()
                    .ifPresent(campoFilialDevolucao::setValue);
        });
    }

    /**
     * @param cliente cliente selecionado
     */
    private void carregarCartoes(Cliente cliente) {
        executar(() -> {
            campoCartao.setItems(FXCollections.observableArrayList(model.listarCartoes(cliente == null ? null : cliente.getId())));
            if (!campoCartao.getItems().isEmpty()) {
                campoCartao.setValue(campoCartao.getItems().get(0));
            }
        });
    }
}
