package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.AlocacaoModel;
import br.cefet.vocealuga.model.CapacidadeFilial;
import br.cefet.vocealuga.model.ClienteModel;
import br.cefet.vocealuga.model.HistoricoCliente;
import br.cefet.vocealuga.model.Modelos;
import br.cefet.vocealuga.model.RegraNegocioException;
import br.cefet.vocealuga.model.ReservaModel;
import br.cefet.vocealuga.model.entity.Cliente;
import br.cefet.vocealuga.model.entity.Filial;
import br.cefet.vocealuga.model.entity.GrupoCarro;
import br.cefet.vocealuga.model.entity.ListaNegra;
import br.cefet.vocealuga.model.entity.Locacao;
import br.cefet.vocealuga.model.entity.ModeloCarro;
import br.cefet.vocealuga.model.entity.OcorrenciaCliente;
import br.cefet.vocealuga.model.entity.Reserva;
import br.cefet.vocealuga.model.entity.enums.StatusReserva;
import br.cefet.vocealuga.model.observer.Observador;
import br.cefet.vocealuga.model.observer.Observavel;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/**
 * Controlador da visão de reservas: registro (diagrama 02), consulta de capacidade
 * (RF38) e aprovação, rejeição e cancelamento apoiados pelo histórico do cliente
 * (RF12, RF27).
 */
public class ReservaController extends ControladorTela implements Observador {

    /** Model de reservas, observado por esta visão. */
    private final ReservaModel model;
    /** Model de alocação, observado para refletir reservas alocadas. */
    private final AlocacaoModel alocacao;
    /** Model de clientes, usado para exibir o histórico. */
    private final ClienteModel clientes;

    @FXML private ComboBox<Cliente> campoCliente;
    @FXML private ComboBox<Filial> campoFilialRetirada;
    @FXML private ComboBox<Filial> campoFilialDevolucao;
    @FXML private ComboBox<GrupoCarro> campoGrupo;
    @FXML private ComboBox<ModeloCarro> campoModelo;
    @FXML private DatePicker campoDataRetirada;
    @FXML private TextField campoHoraRetirada;
    @FXML private DatePicker campoDataDevolucao;
    @FXML private TextField campoHoraDevolucao;
    @FXML private CheckBox campoGarantida;
    @FXML private Label rotuloCapacidade;

    @FXML private ComboBox<StatusReserva> campoFiltroStatus;
    @FXML private TableView<Reserva> tabelaReservas;
    @FXML private TableColumn<Reserva, String> colunaNumero;
    @FXML private TableColumn<Reserva, String> colunaCliente;
    @FXML private TableColumn<Reserva, String> colunaFilial;
    @FXML private TableColumn<Reserva, String> colunaGrupo;
    @FXML private TableColumn<Reserva, String> colunaRetirada;
    @FXML private TableColumn<Reserva, String> colunaDevolucao;
    @FXML private TableColumn<Reserva, String> colunaGarantida;
    @FXML private TableColumn<Reserva, String> colunaStatus;
    @FXML private TextArea textoHistorico;

    /** Nome dos clientes por identificador, para exibição na tabela. */
    private final Map<Long, String> nomesClientes = new HashMap<>();
    /** Nome das filiais por identificador, para exibição na tabela. */
    private final Map<Long, String> nomesFiliais = new HashMap<>();
    /** Código dos grupos por identificador, para exibição na tabela. */
    private final Map<Long, String> codigosGrupos = new HashMap<>();

    /**
     * @param modelos   Models da aplicação
     * @param navegador seletor de visões
     */
    public ReservaController(Modelos modelos, Navegador navegador) {
        this.model = modelos.getReserva();
        this.alocacao = modelos.getAlocacao();
        this.clientes = modelos.getCliente();
    }

    /**
     * Configura colunas e listas, registra-se nos Models e carrega os dados.
     */
    @FXML
    private void initialize() {
        coluna(colunaNumero, r -> String.valueOf(r.getId()));
        coluna(colunaCliente, r -> nomesClientes.getOrDefault(r.getClienteId(), "#" + r.getClienteId()));
        coluna(colunaFilial, r -> nomesFiliais.getOrDefault(r.getFilialRetiradaId(), "#" + r.getFilialRetiradaId()));
        coluna(colunaGrupo, r -> codigosGrupos.getOrDefault(r.getGrupoCarroId(), "#" + r.getGrupoCarroId()));
        coluna(colunaRetirada, r -> formatar(r.getRetiradaPrevista()));
        coluna(colunaDevolucao, r -> formatar(r.getDevolucaoPrevista()));
        coluna(colunaGarantida, r -> Boolean.TRUE.equals(r.getGarantidaCartao()) ? "Sim" : "Não");
        coluna(colunaStatus, r -> r.getStatus() == null ? "" : r.getStatus().getDescricao());
        campoFiltroStatus.setItems(FXCollections.observableArrayList(StatusReserva.values()));
        campoGrupo.valueProperty().addListener((obs, antes, grupo) -> carregarModelos(grupo));
        tabelaReservas.getSelectionModel().selectedItemProperty().addListener((obs, antes, reserva) -> exibirHistorico(reserva));
        model.adicionarObservador(this);
        alocacao.adicionarObservador(this);
        carregarListas();
        filtrar();
    }

    /**
     * Cancela o registro nos Models observados.
     */
    @Override
    public void aoSair() {
        model.removerObservador(this);
        alocacao.removerObservador(this);
    }

    /**
     * Recarrega a tabela mantendo a reserva selecionada.
     *
     * @param origem Model que mudou
     */
    @Override
    public void atualizar(Observavel origem) {
        Reserva selecionada = tabelaReservas.getSelectionModel().getSelectedItem();
        filtrar();
        if (selecionada != null) {
            tabelaReservas.getItems().stream()
                    .filter(r -> r.getId().equals(selecionada.getId()))
                    .findFirst()
                    .ifPresent(r -> tabelaReservas.getSelectionModel().select(r));
        }
    }

    /**
     * Preenche as listas de clientes, filiais e grupos e os mapas de exibição.
     */
    private void carregarListas() {
        executar(() -> {
            List<Cliente> listaClientes = model.listarClientes();
            List<Filial> filiais = model.listarFiliais();
            List<GrupoCarro> grupos = model.listarGrupos();
            listaClientes.forEach(c -> nomesClientes.put(c.getId(), c.getNome()));
            filiais.forEach(f -> nomesFiliais.put(f.getId(), f.getNome()));
            grupos.forEach(g -> codigosGrupos.put(g.getId(), g.getCodigo()));
            campoCliente.setItems(FXCollections.observableArrayList(listaClientes));
            campoFilialRetirada.setItems(FXCollections.observableArrayList(filiais));
            campoFilialDevolucao.setItems(FXCollections.observableArrayList(filiais));
            campoGrupo.setItems(FXCollections.observableArrayList(grupos));
            carregarModelos(null);
        });
    }

    /**
     * Mostra no campo de modelo apenas os modelos do grupo escolhido.
     *
     * @param grupo grupo escolhido; nulo mostra todos os modelos
     */
    private void carregarModelos(GrupoCarro grupo) {
        executar(() -> {
            campoModelo.setValue(null);
            campoModelo.setItems(FXCollections.observableArrayList(model.listarModelos(grupo == null ? null : grupo.getId())));
        });
    }

    /**
     * Mostra a cota, a ocupação e as vagas do grupo na filial de retirada no dia (RF38).
     */
    @FXML
    private void consultarCapacidade() {
        executar(() -> {
            Filial filial = Optional.ofNullable(campoFilialRetirada.getValue())
                    .orElseThrow(() -> new RegraNegocioException("Informe a filial de retirada."));
            if (campoDataRetirada.getValue() == null) {
                throw new RegraNegocioException("Informe a data de retirada.");
            }
            GrupoCarro grupo = grupoEscolhido();
            CapacidadeFilial capacidade = model.consultarCapacidade(filial.getId(), grupo.getId(), campoDataRetirada.getValue());
            rotuloCapacidade.setText("Grupo " + grupo.getCodigo() + " em " + filial.getNome() + " no dia "
                    + formatar(campoDataRetirada.getValue()) + ": cota " + capacidade.cota()
                    + ", reservas " + capacidade.reservas() + ", locações " + capacidade.locacoes()
                    + ", disponível " + capacidade.disponivel());
        });
    }

    /**
     * Registra a reserva com os dados do formulário (RF01).
     */
    @FXML
    private void registrar() {
        Reserva dados = new Reserva();
        if (executar(() -> {
            dados.setClienteId(campoCliente.getValue() == null ? null : campoCliente.getValue().getId());
            dados.setFilialRetiradaId(campoFilialRetirada.getValue() == null ? null : campoFilialRetirada.getValue().getId());
            dados.setFilialDevolucaoPrevistaId(campoFilialDevolucao.getValue() == null ? null : campoFilialDevolucao.getValue().getId());
            dados.setGrupoCarroId(campoGrupo.getValue() == null ? null : campoGrupo.getValue().getId());
            dados.setModeloCarroId(campoModelo.getValue() == null ? null : campoModelo.getValue().getId());
            LocalDateTime retirada = lerDataHora(campoDataRetirada, campoHoraRetirada, "retirada");
            LocalDateTime devolucao = lerDataHora(campoDataDevolucao, campoHoraDevolucao, "devolução");
            dados.setRetiradaPrevista(retirada);
            dados.setDevolucaoPrevista(devolucao);
            dados.setGarantidaCartao(campoGarantida.isSelected());
            model.registrar(dados);
        })) {
            informar("Reserva #" + dados.getId() + " registrada e pendente de aprovação e alocação.");
            limpar();
        }
    }

    /**
     * Limpa o formulário de nova reserva.
     */
    @FXML
    private void limpar() {
        campoCliente.setValue(null);
        campoFilialRetirada.setValue(null);
        campoFilialDevolucao.setValue(null);
        campoGrupo.setValue(null);
        campoModelo.setValue(null);
        campoDataRetirada.setValue(null);
        campoHoraRetirada.clear();
        campoDataDevolucao.setValue(null);
        campoHoraDevolucao.clear();
        campoGarantida.setSelected(false);
        rotuloCapacidade.setText("");
    }

    /**
     * Lista as reservas no estado escolhido no filtro, ou todas.
     */
    @FXML
    private void filtrar() {
        executar(() -> tabelaReservas.setItems(FXCollections.observableArrayList(model.listarPorStatus(campoFiltroStatus.getValue()))));
    }

    /**
     * Remove o filtro de estado e lista todas as reservas.
     */
    @FXML
    private void mostrarTodas() {
        campoFiltroStatus.setValue(null);
        filtrar();
    }

    /**
     * Aprova a reserva selecionada (RF12).
     */
    @FXML
    private void aprovar() {
        Reserva reserva = selecionada();
        if (reserva != null && executar(() -> model.aprovar(reserva.getId()))) {
            informar("Reserva #" + reserva.getId() + " confirmada.");
        }
    }

    /**
     * Rejeita a reserva selecionada, pedindo o motivo (RF12).
     */
    @FXML
    private void rejeitar() {
        Reserva reserva = selecionada();
        if (reserva == null) {
            return;
        }
        perguntar("Rejeitar reserva", "Motivo da rejeição:").ifPresent(motivo -> {
            if (executar(() -> model.rejeitar(reserva.getId(), motivo))) {
                informar("Reserva #" + reserva.getId() + " rejeitada.");
            }
        });
    }

    /**
     * Cancela a reserva selecionada após confirmação.
     */
    @FXML
    private void cancelar() {
        Reserva reserva = selecionada();
        if (reserva == null || !confirmar("Cancelar a reserva #" + reserva.getId() + "?")) {
            return;
        }
        String motivo = perguntar("Cancelar reserva", "Motivo (opcional):").orElse(null);
        if (executar(() -> model.cancelar(reserva.getId(), motivo))) {
            informar("Reserva #" + reserva.getId() + " cancelada.");
        }
    }

    /**
     * @return grupo escolhido, ou o grupo do modelo, ou o grupo A (RN01)
     */
    private GrupoCarro grupoEscolhido() {
        if (campoGrupo.getValue() != null) {
            return campoGrupo.getValue();
        }
        Long grupoId = campoModelo.getValue() == null ? null : campoModelo.getValue().getGrupoCarroId();
        return campoGrupo.getItems().stream()
                .filter(g -> grupoId == null ? "A".equals(g.getCodigo()) : g.getId().equals(grupoId))
                .findFirst()
                .orElseThrow(() -> new RegraNegocioException("Informe o grupo."));
    }

    /**
     * @return reserva selecionada na tabela, ou nulo após avisar o usuário
     */
    private Reserva selecionada() {
        Reserva reserva = tabelaReservas.getSelectionModel().getSelectedItem();
        if (reserva == null) {
            avisar("Selecione uma reserva na tabela.");
        }
        return reserva;
    }

    /**
     * Exibe o histórico do cliente da reserva selecionada (RF27).
     *
     * @param reserva reserva selecionada, ou nulo
     */
    private void exibirHistorico(Reserva reserva) {
        if (reserva == null) {
            textoHistorico.clear();
            return;
        }
        executar(() -> textoHistorico.setText(descrever(clientes.consultarHistorico(reserva.getClienteId()))));
    }

    /**
     * @param historico histórico consultado no Model
     * @return texto resumido para apoiar a aprovação
     */
    private String descrever(HistoricoCliente historico) {
        StringBuilder texto = new StringBuilder(historico.cliente().getNome()).append('\n');
        texto.append(historico.isRestrito() ? "SITUAÇÃO: CLIENTE NA LISTA NEGRA\n\n" : "Situação: sem restrições\n\n");
        texto.append("Reservas (").append(historico.reservas().size()).append(")\n");
        for (Reserva r : historico.reservas()) {
            texto.append("  #").append(r.getId()).append(" ").append(formatar(r.getRetiradaPrevista()))
                    .append(" - ").append(r.getStatus().getDescricao()).append('\n');
        }
        texto.append("\nLocações (").append(historico.locacoes().size()).append(")\n");
        for (Locacao l : historico.locacoes()) {
            texto.append("  #").append(l.getId()).append(" ").append(formatar(l.getRetiradaPrevista()))
                    .append(" - ").append(l.getStatus().getDescricao()).append('\n');
        }
        texto.append("\nOcorrências (").append(historico.ocorrencias().size()).append(")\n");
        for (OcorrenciaCliente o : historico.ocorrencias()) {
            texto.append("  ").append(o.getTipo()).append(": ").append(o.getDescricao()).append('\n');
        }
        texto.append("\nLista negra (").append(historico.listaNegra().size()).append(")\n");
        for (ListaNegra item : historico.listaNegra()) {
            texto.append("  ").append(formatar(item.getDataInclusao())).append(" - ").append(item.getMotivo())
                    .append(item.getDataRemocao() == null ? " (ativa)" : " (removida)").append('\n');
        }
        return texto.toString();
    }
}
