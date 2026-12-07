package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.ManutencaoModel;
import br.cefet.vocealuga.model.Modelos;
import br.cefet.vocealuga.model.SituacaoRevisaoCarro;
import br.cefet.vocealuga.model.entity.Carro;
import br.cefet.vocealuga.model.entity.EstacaoServico;
import br.cefet.vocealuga.model.entity.Manutencao;
import br.cefet.vocealuga.model.entity.enums.StatusManutencao;
import br.cefet.vocealuga.model.entity.enums.TipoManutencao;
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
 * conclusão e cancelamento (RF07, RF08) e situação de revisão dos carros (RF36).
 */
public class ManutencaoController extends ControladorTela implements Observador {

    /** Model de manutenção. */
    private final ManutencaoModel model;
    /** Placas dos carros, por identificador, para exibir nas tabelas. */
    private final Map<Long, String> placas = new HashMap<>();
    /** Nomes das estações, por identificador, para exibir nas tabelas. */
    private final Map<Long, String> estacoes = new HashMap<>();

    @FXML private ComboBox<StatusManutencao> filtroStatus;
    @FXML private TableView<Manutencao> tabelaManutencoes;
    @FXML private TableColumn<Manutencao, String> colunaNumero;
    @FXML private TableColumn<Manutencao, String> colunaCarro;
    @FXML private TableColumn<Manutencao, String> colunaEstacao;
    @FXML private TableColumn<Manutencao, String> colunaTipo;
    @FXML private TableColumn<Manutencao, String> colunaStatus;
    @FXML private TableColumn<Manutencao, String> colunaInicioPrevisto;
    @FXML private TableColumn<Manutencao, String> colunaFimPrevisto;
    @FXML private TableColumn<Manutencao, String> colunaInicioReal;
    @FXML private TableColumn<Manutencao, String> colunaFimReal;
    @FXML private TableColumn<Manutencao, String> colunaKmExecucao;

    @FXML private ComboBox<Carro> campoCarro;
    @FXML private ComboBox<EstacaoServico> campoEstacao;
    @FXML private ComboBox<TipoManutencao> campoTipo;
    @FXML private DatePicker campoInicioData;
    @FXML private TextField campoInicioHora;
    @FXML private DatePicker campoFimData;
    @FXML private TextField campoFimHora;
    @FXML private TextField campoKmProgramado;

    @FXML private TableView<SituacaoRevisaoCarro> tabelaRevisao;
    @FXML private TableColumn<SituacaoRevisaoCarro, String> colunaRevCarro;
    @FXML private TableColumn<SituacaoRevisaoCarro, String> colunaRevReferencia;
    @FXML private TableColumn<SituacaoRevisaoCarro, String> colunaRevData;
    @FXML private TableColumn<SituacaoRevisaoCarro, String> colunaRevKm;
    @FXML private TableColumn<SituacaoRevisaoCarro, String> colunaRevProximaData;
    @FXML private TableColumn<SituacaoRevisaoCarro, String> colunaRevProximoKm;
    @FXML private TableColumn<SituacaoRevisaoCarro, String> colunaRevDias;
    @FXML private TableColumn<SituacaoRevisaoCarro, String> colunaRevKmRestantes;
    @FXML private TableColumn<SituacaoRevisaoCarro, String> colunaRevSituacao;

    /**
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
        coluna(colunaNumero, m -> String.valueOf(m.getId()));
        coluna(colunaCarro, m -> placas.getOrDefault(m.getCarroId(), "#" + m.getCarroId()));
        coluna(colunaEstacao, m -> estacoes.getOrDefault(m.getEstacaoServicoId(), "#" + m.getEstacaoServicoId()));
        coluna(colunaTipo, m -> m.getTipo().toString());
        coluna(colunaStatus, m -> m.getStatus().toString());
        coluna(colunaInicioPrevisto, m -> formatar(m.getInicioPrevisto()));
        coluna(colunaFimPrevisto, m -> formatar(m.getFimPrevisto()));
        coluna(colunaInicioReal, m -> formatar(m.getInicioReal()));
        coluna(colunaFimReal, m -> formatar(m.getFimReal()));
        coluna(colunaKmExecucao, m -> m.getKmExecucao() == null ? "" : String.valueOf(m.getKmExecucao()));
        coluna(colunaRevCarro, s -> s.carro().toString());
        coluna(colunaRevReferencia, SituacaoRevisaoCarro::origemReferencia);
        coluna(colunaRevData, s -> formatar(s.dataReferencia()));
        coluna(colunaRevKm, s -> String.valueOf(s.kmReferencia()));
        coluna(colunaRevProximaData, s -> formatar(s.proximaData()));
        coluna(colunaRevProximoKm, s -> String.valueOf(s.proximoKm()));
        coluna(colunaRevDias, s -> s.diasRestantes() == null ? "" : String.valueOf(s.diasRestantes()));
        coluna(colunaRevKmRestantes, s -> String.valueOf(s.kmRestantes()));
        coluna(colunaRevSituacao, SituacaoRevisaoCarro::descricao);
        filtroStatus.setItems(FXCollections.observableArrayList(StatusManutencao.values()));
        campoTipo.setItems(FXCollections.observableArrayList(TipoManutencao.values()));
        campoTipo.setValue(TipoManutencao.REVISAO);
        campoCarro.valueProperty().addListener((obs, antes, carro) -> carregarEstacoes(carro));
        model.adicionarObservador(this);
        atualizar(model);
    }

    /**
     * Cancela o registro da visão no Model.
     */
    @Override
    public void aoSair() {
        model.removerObservador(this);
    }

    /**
     * Recarrega carros, estações, manutenções e situação de revisão.
     *
     * @param origem Model que mudou
     */
    @Override
    public void atualizar(Observavel origem) {
        executar(() -> {
            placas.clear();
            estacoes.clear();
            var carros = model.listarCarrosAtivos();
            carros.forEach(c -> placas.put(c.getId(), c.toString()));
            model.listarEstacoes().forEach(e -> estacoes.put(e.getId(), e.getNome()));
            Carro escolhido = campoCarro.getValue();
            campoCarro.setItems(FXCollections.observableArrayList(carros));
            if (escolhido != null) {
                carros.stream().filter(c -> c.getId().equals(escolhido.getId())).findFirst().ifPresent(campoCarro::setValue);
            }
            tabelaManutencoes.setItems(FXCollections.observableArrayList(model.listarManutencoes(filtroStatus.getValue())));
            tabelaRevisao.setItems(FXCollections.observableArrayList(model.listarSituacaoRevisao()));
        });
    }

    /**
     * Aplica o filtro de situação à tabela de manutenções.
     */
    @FXML
    private void filtrar() {
        executar(() -> tabelaManutencoes.setItems(
                FXCollections.observableArrayList(model.listarManutencoes(filtroStatus.getValue()))));
    }

    /**
     * Remove o filtro de situação e lista todas as manutenções.
     */
    @FXML
    private void limparFiltro() {
        filtroStatus.setValue(null);
        filtrar();
    }

    /**
     * Agenda o serviço informado no formulário (RF07, RN18).
     */
    @FXML
    private void agendar() {
        Carro carro = campoCarro.getValue();
        EstacaoServico estacao = campoEstacao.getValue();
        if (carro == null || estacao == null) {
            avisar("Selecione o carro e a estação de serviço.");
            return;
        }
        if (executar(() -> {
            LocalDateTime inicio = lerDataHora(campoInicioData, campoInicioHora, "início");
            LocalDateTime fim = lerDataHora(campoFimData, campoFimHora, "término");
            String km = campoKmProgramado.getText();
            Integer kmProgramado = km == null || km.isBlank() ? null : lerInteiro(campoKmProgramado, "km programado");
            model.agendarManutencao(carro.getId(), estacao.getId(), campoTipo.getValue(), inicio, fim, kmProgramado);
        })) {
            informar("Manutenção agendada. O carro fica bloqueado para locação nos dias do serviço.");
            campoKmProgramado.clear();
        }
    }

    /**
     * Registra o início da manutenção selecionada.
     */
    @FXML
    private void iniciar() {
        selecionada().ifPresent(m -> executar(() -> model.iniciarManutencao(m.getId())));
    }

    /**
     * Conclui a manutenção selecionada, pedindo a quilometragem de execução (RF08).
     */
    @FXML
    private void concluir() {
        Optional<Manutencao> manutencao = selecionada();
        if (manutencao.isEmpty()) {
            return;
        }
        perguntar("Concluir manutenção", "Quilometragem do carro ao concluir:").ifPresent(texto -> executar(() -> {
            Integer km;
            try {
                km = Integer.valueOf(texto);
            } catch (NumberFormatException e) {
                avisar("Quilometragem inválida.");
                return;
            }
            model.concluirManutencao(manutencao.get().getId(), km, null);
            informar("Manutenção concluída.");
        }));
    }

    /**
     * Cancela a manutenção selecionada após confirmação.
     */
    @FXML
    private void cancelar() {
        selecionada().ifPresent(m -> {
            if (confirmar("Cancelar a manutenção nº " + m.getId() + "?")) {
                executar(() -> model.cancelarManutencao(m.getId()));
            }
        });
    }

    /**
     * Carrega as estações ativas que atendem a filial do carro escolhido.
     *
     * @param carro carro escolhido; nulo limpa a lista
     */
    private void carregarEstacoes(Carro carro) {
        campoEstacao.getItems().clear();
        if (carro != null) {
            executar(() -> campoEstacao.setItems(
                    FXCollections.observableArrayList(model.listarEstacoesParaCarro(carro.getId()))));
        }
    }

    /**
     * @return manutenção selecionada na tabela, avisando se não houver
     */
    private Optional<Manutencao> selecionada() {
        Manutencao manutencao = tabelaManutencoes.getSelectionModel().getSelectedItem();
        if (manutencao == null) {
            avisar("Selecione uma manutenção na tabela.");
        }
        return Optional.ofNullable(manutencao);
    }
}
