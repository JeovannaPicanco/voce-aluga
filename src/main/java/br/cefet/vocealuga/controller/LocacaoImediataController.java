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
 * Controlador da visão de locação imediata, sem reserva.
 */
public class LocacaoImediataController extends ControladorTela implements Observador {

    /** Model da locação imediata. */
    private final LocacaoModel model;
    /** Seletor de visões, usado para seguir para a entrega. */
    private final Navegador navegador;

    /** Seletor "Cliente". */
    @FXML private ComboBox<Cliente> campoCliente;
    /** Seletor "Grupo". */
    @FXML private ComboBox<GrupoCarro> campoGrupo;
    /** Seletor de data "Devolução prevista". */
    @FXML private DatePicker campoDevolucaoData;
    /** Campo de texto da hora (HH:mm) de "Devolução prevista". */
    @FXML private TextField campoDevolucaoHora;
    /** Seletor "Filial de devolução". */
    @FXML private ComboBox<Filial> campoFilialDevolucao;
    /** Seletor "Cartão garantidor". */
    @FXML private ComboBox<CartaoCredito> campoCartao;
    /** Tabela de carros livres do grupo. */
    @FXML private TableView<CarroDisponivel> tabelaCarros;
    /** Coluna "Placa" de {@link #tabelaCarros}. */
    @FXML private TableColumn<CarroDisponivel, String> colunaPlaca;
    /** Coluna "Modelo" de {@link #tabelaCarros}. */
    @FXML private TableColumn<CarroDisponivel, String> colunaModelo;
    /** Coluna "Km" de {@link #tabelaCarros}. */
    @FXML private TableColumn<CarroDisponivel, String> colunaKm;
    /** Rótulo com o resultado do registro da locação. */
    @FXML private Label rotuloResultado;

    /**
     * Cria o controlador com os Models e o seletor de visões informados.
     *
     * @param modelos   Models da aplicação
     * @param navegador {@link #navegador}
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
        coluna(this.colunaPlaca, c -> c.carro().toString());
        coluna(this.colunaModelo, CarroDisponivel::modelo);
        coluna(this.colunaKm, c -> String.valueOf(c.carro().getQuilometragemAtual()));
        this.campoCliente.valueProperty().addListener((obs, antes, cliente) -> this.carregarCartoes(cliente));
        this.model.adicionarObservador(this);
        this.carregarListas();
    }

    /**
     * Deixa de observar o Model ao sair da visão.
     */
    @Override
    public void aoSair() {
        this.model.removerObservador(this);
    }

    /**
     * Recarrega as listas quando o Model muda.
     *
     * @param origem Model que mudou
     */
    @Override
    public void atualizar(Observavel origem) {
        Cliente cliente = this.campoCliente.getValue();
        this.carregarListas();
        if (cliente != null) {
            this.campoCliente.getItems().stream()
                    .filter(c -> Objects.equals(c.getId(), cliente.getId()))
                    .findFirst()
                    .ifPresent(this.campoCliente::setValue);
        }
    }

    /**
     * Mostra os carros do grupo livres na filial até a devolução prevista.
     */
    @FXML
    private void verCarros() {
        this.executar(() -> {
            GrupoCarro grupo = this.campoGrupo.getValue();
            this.tabelaCarros.setItems(FXCollections.observableArrayList(this.model.simularDisponibilidade(null,
                    grupo == null ? null : grupo.getId(), this.lerDataHora(this.campoDevolucaoData, this.campoDevolucaoHora, "devolução"))));
            if (this.tabelaCarros.getItems().isEmpty()) {
                this.avisar("Indisponibilidade para aluguel imediato: não há carro livre do grupo na filial para o período.");
            }
        });
    }

    /**
     * Registra a locação imediata e oferece seguir para a entrega do carro.
     */
    @FXML
    private void registrar() {
        Locacao[] registrada = new Locacao[1];
        if (!this.executar(() -> {
            Cliente cliente = this.campoCliente.getValue();
            GrupoCarro grupo = this.campoGrupo.getValue();
            Filial devolucao = this.campoFilialDevolucao.getValue();
            CartaoCredito cartao = this.campoCartao.getValue();
            registrada[0] = this.model.registrarLocacaoImediata(new DadosLocacaoImediata(
                    cliente == null ? null : cliente.getId(),
                    null,
                    devolucao == null ? null : devolucao.getId(),
                    grupo == null ? null : grupo.getId(),
                    this.lerDataHora(this.campoDevolucaoData, this.campoDevolucaoHora, "devolução"),
                    cartao == null ? null : cartao.getId()));
        })) {
            return;
        }
        Locacao locacao = registrada[0];
        this.rotuloResultado.setText("Locação #" + locacao.getId() + " registrada com o carro #" + locacao.getCarroId()
                + ". Valor estimado: " + moeda(this.model.valorEstimado(locacao.getId())));
        this.tabelaCarros.getItems().clear();
        if (this.confirmar("Locação imediata #" + locacao.getId() + " registrada.\nDeseja seguir para a entrega do carro?")) {
            this.navegador.exibir("entrega.fxml");
        }
    }

    /**
     * Carrega clientes, grupos e filiais nas listas de seleção.
     */
    private void carregarListas() {
        this.executar(() -> {
            this.campoCliente.setItems(FXCollections.observableArrayList(this.model.listarClientes()));
            this.campoGrupo.setItems(FXCollections.observableArrayList(this.model.listarGrupos()));
            this.campoFilialDevolucao.setItems(FXCollections.observableArrayList(this.model.listarFiliais()));
            Long filialAgente = this.model.filialDaSessao();
            this.campoFilialDevolucao.getItems().stream()
                    .filter(f -> Objects.equals(f.getId(), filialAgente))
                    .findFirst()
                    .ifPresent(this.campoFilialDevolucao::setValue);
        });
    }

    /**
     * Carrega os cartões do cliente selecionado.
     *
     * @param cliente cliente selecionado
     */
    private void carregarCartoes(Cliente cliente) {
        this.executar(() -> {
            this.campoCartao.setItems(FXCollections.observableArrayList(this.model.listarCartoes(cliente == null ? null : cliente.getId())));
            if (!this.campoCartao.getItems().isEmpty()) {
                this.campoCartao.setValue(this.campoCartao.getItems().get(0));
            }
        });
    }
}
