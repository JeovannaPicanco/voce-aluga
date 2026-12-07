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
import java.util.function.Supplier;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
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

    /** Seletor de data "Retiradas do dia". */
    @FXML private DatePicker campoDataAlocacao;
    /** Área de texto com o relatório da rotina executada. */
    @FXML private TextArea textoRelatorio;
    /** Tabela de reservas sem carro. */
    @FXML private TableView<Reserva> tabelaSemCarro;
    /** Coluna "Reserva" de {@link #tabelaSemCarro}. */
    @FXML private TableColumn<Reserva, String> colunaReserva;
    /** Coluna "Cliente" de {@link #tabelaSemCarro}. */
    @FXML private TableColumn<Reserva, String> colunaCliente;
    /** Coluna "Retirada" de {@link #tabelaSemCarro}. */
    @FXML private TableColumn<Reserva, String> colunaRetirada;
    /** Seletor de data "Nova data". */
    @FXML private DatePicker campoNovaData;
    /** Campo de texto da hora (HH:mm). */
    @FXML private TextField campoNovaHora;
    /** Seletor "Locadora". */
    @FXML private ComboBox<LocadoraExterna> campoLocadora;
    /** Seletor "Modelo". */
    @FXML private ComboBox<ModeloCarro> campoModelo;
    /** Campo de texto "Placa". */
    @FXML private TextField campoPlaca;
    /** Campo de texto "Valor contratado". */
    @FXML private TextField campoValor;

    /**
     * Cria o controlador com os Models e o seletor de visões informados.
     *
     * @param modelos   {@link #modelos}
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
        coluna(this.colunaReserva, r -> "#" + r.getId());
        coluna(this.colunaCliente, r -> this.modelos.getCliente().buscar(r.getClienteId()).getNome());
        coluna(this.colunaRetirada, r -> formatar(r.getRetiradaPrevista()));
        this.campoDataAlocacao.setValue(LocalDate.now().plusDays(1));
        this.tabelaSemCarro.getSelectionModel().selectedItemProperty().addListener((obs, antes, reserva) -> this.carregarModelos(reserva));
        this.executar(() -> this.campoLocadora.setItems(FXCollections.observableArrayList(this.alocacao.listarLocadorasExternas())));
        this.alocacao.adicionarObservador(this);
        this.atualizar(this.alocacao);
    }

    @Override
    public void aoSair() {
        this.alocacao.removerObservador(this);
    }

    @Override
    public void atualizar(Observavel origem) {
        LocalDate data = this.campoDataAlocacao.getValue();
        if (data != null) {
            this.executar(() -> this.tabelaSemCarro.setItems(FXCollections.observableArrayList(this.alocacao.listarReservasSemCarro(data))));
        }
    }

    /**
     * Executa a alocação diária para as retiradas da data escolhida.
     */
    @FXML
    private void executarAlocacao() {
        LocalDate data = this.campoDataAlocacao.getValue();
        if (data == null) {
            this.avisar("Informe a data das retiradas.");
            return;
        }
        this.rodar(() -> this.alocacao.executarAlocacao(data));
    }

    /**
     * Verifica reservas cujo cliente não compareceu para a retirada.
     */
    @FXML
    private void verificarNaoComparecimentos() {
        this.rodar(() -> this.modelos.getNaoComparecimento().verificarNaoComparecimentos());
    }

    /**
     * Verifica locações em atraso sem pedido de extensão.
     */
    @FXML
    private void verificarAtrasos() {
        this.rodar(() -> this.modelos.getAtrasoExtensao().verificarAtrasos());
    }

    /**
     * Verifica a necessidade de revisão periódica da frota.
     */
    @FXML
    private void verificarManutencaoPeriodica() {
        this.rodar(() -> this.modelos.getManutencao().verificarManutencaoPeriodica());
    }

    /**
     * Baixa os pontos de fidelidade vencidos.
     */
    @FXML
    private void expirarPontos() {
        this.rodar(() -> this.modelos.getFidelidade().expirarPontos());
    }

    /**
     * Adia a retirada da reserva selecionada para a data e hora informadas.
     */
    @FXML
    private void adiarRetirada() {
        Reserva reserva = this.reservaSelecionada();
        if (reserva != null && this.executar(() ->
                this.alocacao.adiarRetirada(reserva.getId(), this.lerDataHora(this.campoNovaData, this.campoNovaHora, "nova retirada")))) {
            this.informar("Retirada da reserva #" + reserva.getId() + " adiada.");
        }
    }

    /**
     * Atende a reserva selecionada com um carro alugado de locadora concorrente.
     */
    @FXML
    private void atenderComConcorrente() {
        Reserva reserva = this.reservaSelecionada();
        if (reserva == null) {
            return;
        }
        LocadoraExterna locadora = this.campoLocadora.getValue();
        ModeloCarro modelo = this.campoModelo.getValue();
        if (locadora == null || modelo == null) {
            this.avisar("Escolha a locadora e o modelo do carro.");
            return;
        }
        if (this.executar(() -> this.alocacao.atenderComConcorrente(reserva.getId(), locadora.getId(), modelo.getId(),
                this.campoPlaca.getText(), this.lerValor(this.campoValor, "valor contratado")))) {
            this.campoPlaca.clear();
            this.campoValor.clear();
            this.informar("Reserva #" + reserva.getId() + " atendida com carro de " + locadora.getNome() + ".");
        }
    }

    /**
     * Executa uma rotina e exibe o relatório produzido.
     *
     * @param rotina rotina a executar
     */
    private void rodar(Supplier<RelatorioRotina> rotina) {
        this.executar(() -> this.textoRelatorio.setText(rotina.get().formatar()));
        this.atualizar(this.alocacao);
    }

    /**
     * Carrega os modelos aceitos para atender a reserva com carro de concorrente.
     *
     * @param reserva reserva selecionada, ou nulo
     */
    private void carregarModelos(Reserva reserva) {
        this.campoModelo.getItems().clear();
        if (reserva != null) {
            this.executar(() -> this.campoModelo.setItems(FXCollections.observableArrayList(
                    this.alocacao.listarModelosAceitosParaConcorrente(reserva.getId()))));
        }
    }

    /**
     * Obtém reserva sem carro selecionada, ou nulo após avisar o usuário.
     *
     * @return reserva sem carro selecionada, ou nulo após avisar o usuário
     */
    private Reserva reservaSelecionada() {
        Reserva reserva = this.tabelaSemCarro.getSelectionModel().getSelectedItem();
        if (reserva == null) {
            this.avisar("Selecione uma reserva sem carro.");
        }
        return reserva;
    }
}
