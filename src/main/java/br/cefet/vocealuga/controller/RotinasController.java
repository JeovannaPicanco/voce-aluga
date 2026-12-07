package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.AlocacaoModel;
import br.cefet.vocealuga.model.Modelos;
import br.cefet.vocealuga.model.RelatorioRotina;
import br.cefet.vocealuga.model.entity.LocadoraExterna;
import br.cefet.vocealuga.model.entity.ModeloCarro;
import br.cefet.vocealuga.model.entity.Reserva;
import br.cefet.vocealuga.model.observer.Observador;
import br.cefet.vocealuga.model.observer.Observavel;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.function.Supplier;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * Controlador da visão de rotinas operacionais, exclusiva do gerente.
 * <p>
 * Dispara as rotinas que o sistema executaria periodicamente (alocação diária,
 * não comparecimento, atrasos, manutenção periódica e expiração de pontos) e
 * permite aplicar as regras extremas às reservas que ficaram sem carro.
 */
public class RotinasController extends ControladorTela implements Observador {

    /** Models da aplicação. */
    private final Modelos modelos;
    /** Model da alocação, observado por esta visão. */
    private final AlocacaoModel alocacao;

    @FXML private DatePicker campoDataAlocacao;
    @FXML private Label rotuloResultado;
    @FXML private ListView<String> listaResultado;
    @FXML private Label rotuloSemCarro;
    @FXML private TableView<Reserva> tabelaSemCarro;
    @FXML private TableColumn<Reserva, String> colunaReserva;
    @FXML private TableColumn<Reserva, String> colunaCliente;
    @FXML private TableColumn<Reserva, String> colunaRetirada;
    @FXML private DatePicker campoNovaData;
    @FXML private TextField campoNovaHora;
    @FXML private ComboBox<LocadoraExterna> campoLocadora;
    @FXML private ComboBox<ModeloCarro> campoModelo;
    @FXML private TextField campoPlaca;
    @FXML private TextField campoValor;

    /**
     * @param modelos   Models da aplicação
     * @param navegador seletor de visões
     */
    public RotinasController(Modelos modelos, Navegador navegador) {
        this.modelos = modelos;
        this.alocacao = modelos.getAlocacao();
    }

    /**
     * Configura a tabela de reservas sem carro, sugere a data de amanhã para a
     * alocação e registra a visão no Model.
     */
    @FXML
    private void initialize() {
        coluna(colunaReserva, r -> "#" + r.getId());
        coluna(colunaCliente, r -> modelos.getCliente().buscar(r.getClienteId()).getNome());
        coluna(colunaRetirada, r -> formatar(r.getRetiradaPrevista()));
        campoDataAlocacao.setValue(LocalDate.now().plusDays(1));
        campoDataAlocacao.valueProperty().addListener((obs, antes, data) -> atualizar(alocacao));
        listaResultado.setPlaceholder(new Label("Execute uma rotina para ver o resultado aqui."));
        tabelaSemCarro.setPlaceholder(new Label("Nenhuma reserva sem carro para o dia escolhido."));
        tabelaSemCarro.getSelectionModel().selectedItemProperty().addListener((obs, antes, reserva) -> carregarModelos(reserva));
        executar(() -> campoLocadora.setItems(FXCollections.observableArrayList(alocacao.listarLocadorasExternas())));
        alocacao.adicionarObservador(this);
        atualizar(alocacao);
    }

    @Override
    public void aoSair() {
        alocacao.removerObservador(this);
    }

    @Override
    public void atualizar(Observavel origem) {
        LocalDate data = campoDataAlocacao.getValue();
        if (data != null) {
            executar(() -> tabelaSemCarro.setItems(FXCollections.observableArrayList(alocacao.listarReservasSemCarro(data))));
            int quantidade = tabelaSemCarro.getItems().size();
            rotuloSemCarro.setText("Reservas sem carro em " + formatar(data)
                    + (quantidade == 0 ? "" : " (" + quantidade + " aguardando decisão)"));
        }
    }

    /**
     * Executa a alocação diária para as retiradas da data escolhida (RF03).
     */
    @FXML
    private void executarAlocacao() {
        LocalDate data = campoDataAlocacao.getValue();
        if (data == null) {
            avisar("Informe a data das retiradas.");
            return;
        }
        rodar(() -> alocacao.executarAlocacao(data));
    }

    /**
     * Verifica reservas cujo cliente não compareceu para a retirada (RF19, RF39, RF40).
     */
    @FXML
    private void verificarNaoComparecimentos() {
        rodar(() -> modelos.getNaoComparecimento().verificarNaoComparecimentos());
    }

    /**
     * Verifica locações em atraso sem pedido de extensão (RF49, RF50).
     */
    @FXML
    private void verificarAtrasos() {
        rodar(() -> modelos.getAtrasoExtensao().verificarAtrasos());
    }

    /**
     * Verifica a necessidade de revisão periódica da frota (RF51).
     */
    @FXML
    private void verificarManutencaoPeriodica() {
        rodar(() -> modelos.getManutencao().verificarManutencaoPeriodica());
    }

    /**
     * Baixa os pontos de fidelidade vencidos (RN24).
     */
    @FXML
    private void expirarPontos() {
        rodar(() -> modelos.getFidelidade().expirarPontos());
    }

    /**
     * Adia a retirada da reserva selecionada para a data e hora informadas.
     */
    @FXML
    private void adiarRetirada() {
        Reserva reserva = reservaSelecionada();
        if (reserva != null && executar(() ->
                alocacao.adiarRetirada(reserva.getId(), lerDataHora(campoNovaData, campoNovaHora, "nova retirada")))) {
            informar("Retirada da reserva #" + reserva.getId() + " adiada.");
        }
    }

    /**
     * Atende a reserva selecionada com um carro alugado de locadora concorrente (RF17).
     */
    @FXML
    private void atenderComConcorrente() {
        Reserva reserva = reservaSelecionada();
        if (reserva == null) {
            return;
        }
        LocadoraExterna locadora = campoLocadora.getValue();
        ModeloCarro modelo = campoModelo.getValue();
        if (locadora == null || modelo == null) {
            avisar("Escolha a locadora e o modelo do carro.");
            return;
        }
        if (executar(() -> alocacao.atenderComConcorrente(reserva.getId(), locadora.getId(), modelo.getId(),
                campoPlaca.getText(), lerValor(campoValor, "valor contratado")))) {
            campoPlaca.clear();
            campoValor.clear();
            informar("Reserva #" + reserva.getId() + " atendida com carro de " + locadora.getNome() + ".");
        }
    }

    /**
     * Executa uma rotina e exibe o relatório produzido, uma linha por ação.
     *
     * @param rotina rotina a executar
     */
    private void rodar(Supplier<RelatorioRotina> rotina) {
        executar(() -> {
            RelatorioRotina relatorio = rotina.get();
            rotuloResultado.setText(relatorio.getTitulo() + " — executada às " + LocalTime.now().format(FORMATO_HORA));
            listaResultado.setItems(FXCollections.observableArrayList(relatorio.getLinhas().isEmpty()
                    ? List.of("Nenhuma ação necessária.")
                    : relatorio.getLinhas()));
        });
        atualizar(alocacao);
    }

    /**
     * Carrega os modelos aceitos para atender a reserva com carro de concorrente.
     *
     * @param reserva reserva selecionada, ou nulo
     */
    private void carregarModelos(Reserva reserva) {
        campoModelo.getItems().clear();
        if (reserva != null) {
            executar(() -> campoModelo.setItems(FXCollections.observableArrayList(
                    alocacao.listarModelosAceitosParaConcorrente(reserva.getId()))));
        }
    }

    /**
     * @return reserva sem carro selecionada, ou nulo após avisar o usuário
     */
    private Reserva reservaSelecionada() {
        Reserva reserva = tabelaSemCarro.getSelectionModel().getSelectedItem();
        if (reserva == null) {
            avisar("Selecione uma reserva sem carro.");
        }
        return reserva;
    }
}
