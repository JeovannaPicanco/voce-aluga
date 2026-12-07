package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.ManutencaoModel;
import br.cefet.vocealuga.model.Modelos;
import br.cefet.vocealuga.model.dto.enums.StatusManutencao;
import br.cefet.vocealuga.model.dto.enums.TipoManutencao;
import br.cefet.vocealuga.model.dto.fleet.Carro;
import br.cefet.vocealuga.model.dto.fleet.EstacaoServico;
import br.cefet.vocealuga.model.dto.fleet.Manutencao;
import br.cefet.vocealuga.model.dto.operation.SituacaoRevisaoCarro;
import br.cefet.vocealuga.model.observer.Observador;
import br.cefet.vocealuga.model.observer.Observavel;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * Controlador da visão de manutenção: agendamento de serviços, início,
 * conclusão e cancelamento e situação de revisão dos carros.
 */
public class ManutencaoController extends ControladorTela implements Observador {

    /** Model de manutenção. */
    private final ManutencaoModel model;
    /** Placas dos carros, por identificador, para exibir nas tabelas. */
    private final Map<Long, String> placas = new HashMap<>();
    /** Nomes das estações, por identificador, para exibir nas tabelas. */
    private final Map<Long, String> estacoes = new HashMap<>();

    /** Seletor "Todas as situações". */
    @FXML private ComboBox<StatusManutencao> filtroStatus;
    /** Tabela de serviços. */
    @FXML private TableView<Manutencao> tabelaManutencoes;
    /** Coluna "Nº" de {@link #tabelaManutencoes}. */
    @FXML private TableColumn<Manutencao, String> colunaNumero;
    /** Coluna "Carro" de {@link #tabelaManutencoes}. */
    @FXML private TableColumn<Manutencao, String> colunaCarro;
    /** Coluna "Estação" de {@link #tabelaManutencoes}. */
    @FXML private TableColumn<Manutencao, String> colunaEstacao;
    /** Coluna "Tipo" de {@link #tabelaManutencoes}. */
    @FXML private TableColumn<Manutencao, String> colunaTipo;
    /** Coluna "Situação" de {@link #tabelaManutencoes}. */
    @FXML private TableColumn<Manutencao, String> colunaStatus;
    /** Coluna "Início previsto" de {@link #tabelaManutencoes}. */
    @FXML private TableColumn<Manutencao, String> colunaInicioPrevisto;
    /** Coluna "Fim previsto" de {@link #tabelaManutencoes}. */
    @FXML private TableColumn<Manutencao, String> colunaFimPrevisto;
    /** Coluna "Início real" de {@link #tabelaManutencoes}. */
    @FXML private TableColumn<Manutencao, String> colunaInicioReal;
    /** Coluna "Fim real" de {@link #tabelaManutencoes}. */
    @FXML private TableColumn<Manutencao, String> colunaFimReal;
    /** Coluna "Km execução" de {@link #tabelaManutencoes}. */
    @FXML private TableColumn<Manutencao, String> colunaKmExecucao;

    /** Seletor "Carro". */
    @FXML private ComboBox<Carro> campoCarro;
    /** Seletor "Estação". */
    @FXML private ComboBox<EstacaoServico> campoEstacao;
    /** Seletor "Tipo". */
    @FXML private ComboBox<TipoManutencao> campoTipo;
    /** Seletor de data "Início". */
    @FXML private DatePicker campoInicioData;
    /** Campo de texto da hora (HH:mm) de "Início". */
    @FXML private TextField campoInicioHora;
    /** Seletor de data "Término". */
    @FXML private DatePicker campoFimData;
    /** Campo de texto da hora (HH:mm) de "Término". */
    @FXML private TextField campoFimHora;
    /** Campo de texto "Km programado". */
    @FXML private TextField campoKmProgramado;

    /** Tabela de situação de revisão dos carros. */
    @FXML private TableView<SituacaoRevisaoCarro> tabelaRevisao;
    /** Coluna "Carro" de {@link #tabelaRevisao}. */
    @FXML private TableColumn<SituacaoRevisaoCarro, String> colunaRevCarro;
    /** Coluna "Referência" de {@link #tabelaRevisao}. */
    @FXML private TableColumn<SituacaoRevisaoCarro, String> colunaRevReferencia;
    /** Coluna "Data" de {@link #tabelaRevisao}. */
    @FXML private TableColumn<SituacaoRevisaoCarro, String> colunaRevData;
    /** Coluna "Km" de {@link #tabelaRevisao}. */
    @FXML private TableColumn<SituacaoRevisaoCarro, String> colunaRevKm;
    /** Coluna "Vence em" de {@link #tabelaRevisao}. */
    @FXML private TableColumn<SituacaoRevisaoCarro, String> colunaRevProximaData;
    /** Coluna "Vence aos km" de {@link #tabelaRevisao}. */
    @FXML private TableColumn<SituacaoRevisaoCarro, String> colunaRevProximoKm;
    /** Coluna "Dias restantes" de {@link #tabelaRevisao}. */
    @FXML private TableColumn<SituacaoRevisaoCarro, String> colunaRevDias;
    /** Coluna "Km restantes" de {@link #tabelaRevisao}. */
    @FXML private TableColumn<SituacaoRevisaoCarro, String> colunaRevKmRestantes;
    /** Coluna "Situação" de {@link #tabelaRevisao}. */
    @FXML private TableColumn<SituacaoRevisaoCarro, String> colunaRevSituacao;

    /**
     * Cria o controlador com os Models e o seletor de visões informados.
     *
     * @param modelos   Models da aplicação
     * @param navegador seletor de visões
     */
    public ManutencaoController(Modelos modelos, Navegador navegador) {
        this.model = modelos.getManutencao();
    }

    /**
     * Configura tabelas e campos, registra a visão no Model e carrega os dados.
     */
    @FXML
    private void initialize() {
        coluna(this.colunaNumero, m -> String.valueOf(m.getId()));
        coluna(this.colunaCarro, m -> this.placas.getOrDefault(m.getCarroId(), "#" + m.getCarroId()));
        coluna(this.colunaEstacao, m -> this.estacoes.getOrDefault(m.getEstacaoServicoId(), "#" + m.getEstacaoServicoId()));
        coluna(this.colunaTipo, m -> m.getTipo().toString());
        coluna(this.colunaStatus, m -> m.getStatus().toString());
        coluna(this.colunaInicioPrevisto, m -> formatar(m.getInicioPrevisto()));
        coluna(this.colunaFimPrevisto, m -> formatar(m.getFimPrevisto()));
        coluna(this.colunaInicioReal, m -> formatar(m.getInicioReal()));
        coluna(this.colunaFimReal, m -> formatar(m.getFimReal()));
        coluna(this.colunaKmExecucao, m -> m.getKmExecucao() == null ? "" : String.valueOf(m.getKmExecucao()));
        coluna(this.colunaRevCarro, s -> s.getCarro().toString());
        coluna(this.colunaRevReferencia, SituacaoRevisaoCarro::getOrigemReferencia);
        coluna(this.colunaRevData, s -> formatar(s.getDataReferencia()));
        coluna(this.colunaRevKm, s -> String.valueOf(s.getKmReferencia()));
        coluna(this.colunaRevProximaData, s -> formatar(s.getProximaData()));
        coluna(this.colunaRevProximoKm, s -> String.valueOf(s.getProximoKm()));
        coluna(this.colunaRevDias, s -> s.getDiasRestantes() == null ? "" : String.valueOf(s.getDiasRestantes()));
        coluna(this.colunaRevKmRestantes, s -> String.valueOf(s.getKmRestantes()));
        coluna(this.colunaRevSituacao, SituacaoRevisaoCarro::getDescricao);
        this.filtroStatus.setItems(FXCollections.observableArrayList(StatusManutencao.values()));
        this.campoTipo.setItems(FXCollections.observableArrayList(TipoManutencao.values()));
        this.campoTipo.setValue(TipoManutencao.REVISAO);
        this.campoCarro.valueProperty().addListener((obs, antes, carro) -> this.carregarEstacoes(carro));
        this.model.adicionarObservador(this);
        this.atualizar(this.model);
    }

    /**
     * Cancela o registro da visão no Model.
     */
    @Override
    public void aoSair() {
        this.model.removerObservador(this);
    }

    /**
     * Recarrega carros, estações, manutenções e situação de revisão.
     *
     * @param origem Model que mudou
     */
    @Override
    public void atualizar(Observavel origem) {
        this.executar(() -> {
            this.placas.clear();
            this.estacoes.clear();
            var carros = this.model.listarCarrosAtivos();
            carros.forEach(c -> this.placas.put(c.getId(), c.toString()));
            this.model.listarEstacoes().forEach(e -> this.estacoes.put(e.getId(), e.getNome()));
            Carro escolhido = this.campoCarro.getValue();
            this.campoCarro.setItems(FXCollections.observableArrayList(carros));
            if (escolhido != null) {
                carros.stream().filter(c -> c.getId().equals(escolhido.getId())).findFirst().ifPresent(this.campoCarro::setValue);
            }
            this.tabelaManutencoes.setItems(FXCollections.observableArrayList(this.model.listarManutencoes(this.filtroStatus.getValue())));
            this.tabelaRevisao.setItems(FXCollections.observableArrayList(this.model.listarSituacaoRevisao()));
        });
    }

    /**
     * Aplica o filtro de situação à tabela de manutenções.
     */
    @FXML
    private void filtrar() {
        this.executar(() -> this.tabelaManutencoes.setItems(
                FXCollections.observableArrayList(this.model.listarManutencoes(this.filtroStatus.getValue()))));
    }

    /**
     * Remove o filtro de situação e lista todas as manutenções.
     */
    @FXML
    private void limparFiltro() {
        this.filtroStatus.setValue(null);
        this.filtrar();
    }

    /**
     * Agenda o serviço informado no formulário.
     */
    @FXML
    private void agendar() {
        Carro carro = this.campoCarro.getValue();
        EstacaoServico estacao = this.campoEstacao.getValue();
        if (carro == null || estacao == null) {
            this.avisar("Selecione o carro e a estação de serviço.");
            return;
        }
        if (this.executar(() -> {
            LocalDateTime inicio = this.lerDataHora(this.campoInicioData, this.campoInicioHora, "início");
            LocalDateTime fim = this.lerDataHora(this.campoFimData, this.campoFimHora, "término");
            String km = this.campoKmProgramado.getText();
            Integer kmProgramado = km == null || km.isBlank() ? null : this.lerInteiro(this.campoKmProgramado, "km programado");
            this.model.agendarManutencao(carro.getId(), estacao.getId(), this.campoTipo.getValue(), inicio, fim, kmProgramado);
        })) {
            this.informar("Manutenção agendada. O carro fica bloqueado para locação nos dias do serviço.");
            this.campoKmProgramado.clear();
        }
    }

    /**
     * Registra o início da manutenção selecionada.
     */
    @FXML
    private void iniciar() {
        this.selecionada().ifPresent(m -> this.executar(() -> this.model.iniciarManutencao(m.getId())));
    }

    /**
     * Conclui a manutenção selecionada, pedindo a quilometragem de execução.
     */
    @FXML
    private void concluir() {
        Optional<Manutencao> manutencao = this.selecionada();
        if (manutencao.isEmpty()) {
            return;
        }
        this.perguntar("Concluir manutenção", "Quilometragem do carro ao concluir:").ifPresent(texto -> this.executar(() -> {
            Integer km;
            try {
                km = Integer.valueOf(texto);
            } catch (NumberFormatException e) {
                this.avisar("Quilometragem inválida.");
                return;
            }
            this.model.concluirManutencao(manutencao.get().getId(), km, null);
            this.informar("Manutenção concluída.");
        }));
    }

    /**
     * Cancela a manutenção selecionada após confirmação.
     */
    @FXML
    private void cancelar() {
        this.selecionada().ifPresent(m -> {
            if (this.confirmar("Cancelar a manutenção nº " + m.getId() + "?")) {
                this.executar(() -> this.model.cancelarManutencao(m.getId()));
            }
        });
    }

    /**
     * Carrega as estações ativas que atendem a filial do carro escolhido.
     *
     * @param carro carro escolhido; nulo limpa a lista
     */
    private void carregarEstacoes(Carro carro) {
        this.campoEstacao.getItems().clear();
        if (carro != null) {
            this.executar(() -> this.campoEstacao.setItems(
                    FXCollections.observableArrayList(this.model.listarEstacoesParaCarro(carro.getId()))));
        }
    }

    /**
     * Obtém manutenção selecionada na tabela, avisando se não houver.
     *
     * @return manutenção selecionada na tabela, avisando se não houver
     */
    private Optional<Manutencao> selecionada() {
        Manutencao manutencao = this.tabelaManutencoes.getSelectionModel().getSelectedItem();
        if (manutencao == null) {
            this.avisar("Selecione uma manutenção na tabela.");
        }
        return Optional.ofNullable(manutencao);
    }
}
