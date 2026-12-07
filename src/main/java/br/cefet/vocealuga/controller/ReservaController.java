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
 * Controlador da visão de reservas: registro, consulta de capacidade
 * e aprovação, rejeição e cancelamento apoiados pelo histórico do cliente
 *.
 */
public class ReservaController extends ControladorTela implements Observador {

    /** Model de reservas, observado por esta visão. */
    private final ReservaModel model;
    /** Model de alocação, observado para refletir reservas alocadas. */
    private final AlocacaoModel alocacao;
    /** Model de clientes, usado para exibir o histórico. */
    private final ClienteModel clientes;

    /** Seletor "Cliente". */
    @FXML private ComboBox<Cliente> campoCliente;
    /** Seletor "Filial de retirada". */
    @FXML private ComboBox<Filial> campoFilialRetirada;
    /** Seletor "Filial de devolução". */
    @FXML private ComboBox<Filial> campoFilialDevolucao;
    /** Seletor "Grupo". */
    @FXML private ComboBox<GrupoCarro> campoGrupo;
    /** Seletor "Modelo". */
    @FXML private ComboBox<ModeloCarro> campoModelo;
    /** Seletor de data "Retirada". */
    @FXML private DatePicker campoDataRetirada;
    /** Campo de texto da hora (HH:mm) de "Retirada". */
    @FXML private TextField campoHoraRetirada;
    /** Seletor de data "Devolução". */
    @FXML private DatePicker campoDataDevolucao;
    /** Campo de texto da hora (HH:mm) de "Devolução". */
    @FXML private TextField campoHoraDevolucao;
    /** Caixa de seleção "Garantida por cartão". */
    @FXML private CheckBox campoGarantida;
    /** Rótulo com a capacidade da filial consultada. */
    @FXML private Label rotuloCapacidade;

    /** Seletor "Situação". */
    @FXML private ComboBox<StatusReserva> campoFiltroStatus;
    /** Tabela de reservas. */
    @FXML private TableView<Reserva> tabelaReservas;
    /** Coluna "Nº" de {@link #tabelaReservas}. */
    @FXML private TableColumn<Reserva, String> colunaNumero;
    /** Coluna "Cliente" de {@link #tabelaReservas}. */
    @FXML private TableColumn<Reserva, String> colunaCliente;
    /** Coluna "Retirada em" de {@link #tabelaReservas}. */
    @FXML private TableColumn<Reserva, String> colunaFilial;
    /** Coluna "Grupo" de {@link #tabelaReservas}. */
    @FXML private TableColumn<Reserva, String> colunaGrupo;
    /** Coluna "Retirada" de {@link #tabelaReservas}. */
    @FXML private TableColumn<Reserva, String> colunaRetirada;
    /** Coluna "Devolução" de {@link #tabelaReservas}. */
    @FXML private TableColumn<Reserva, String> colunaDevolucao;
    /** Coluna "Garantida" de {@link #tabelaReservas}. */
    @FXML private TableColumn<Reserva, String> colunaGarantida;
    /** Coluna "Situação" de {@link #tabelaReservas}. */
    @FXML private TableColumn<Reserva, String> colunaStatus;
    /** Área de texto com o histórico do cliente da reserva selecionada. */
    @FXML private TextArea textoHistorico;

    /** Nome dos clientes por identificador, para exibição na tabela. */
    private final Map<Long, String> nomesClientes = new HashMap<>();
    /** Nome das filiais por identificador, para exibição na tabela. */
    private final Map<Long, String> nomesFiliais = new HashMap<>();
    /** Código dos grupos por identificador, para exibição na tabela. */
    private final Map<Long, String> codigosGrupos = new HashMap<>();

    /**
     * Cria o controlador com os Models e o seletor de visões informados.
     *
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
        coluna(this.colunaNumero, r -> String.valueOf(r.getId()));
        coluna(this.colunaCliente, r -> this.nomesClientes.getOrDefault(r.getClienteId(), "#" + r.getClienteId()));
        coluna(this.colunaFilial, r -> this.nomesFiliais.getOrDefault(r.getFilialRetiradaId(), "#" + r.getFilialRetiradaId()));
        coluna(this.colunaGrupo, r -> this.codigosGrupos.getOrDefault(r.getGrupoCarroId(), "#" + r.getGrupoCarroId()));
        coluna(this.colunaRetirada, r -> formatar(r.getRetiradaPrevista()));
        coluna(this.colunaDevolucao, r -> formatar(r.getDevolucaoPrevista()));
        coluna(this.colunaGarantida, r -> Boolean.TRUE.equals(r.getGarantidaCartao()) ? "Sim" : "Não");
        coluna(this.colunaStatus, r -> r.getStatus() == null ? "" : r.getStatus().getDescricao());
        this.campoFiltroStatus.setItems(FXCollections.observableArrayList(StatusReserva.values()));
        this.campoGrupo.valueProperty().addListener((obs, antes, grupo) -> this.carregarModelos(grupo));
        this.tabelaReservas.getSelectionModel().selectedItemProperty().addListener((obs, antes, reserva) -> this.exibirHistorico(reserva));
        this.model.adicionarObservador(this);
        this.alocacao.adicionarObservador(this);
        this.carregarListas();
        this.filtrar();
    }

    /**
     * Cancela o registro nos Models observados.
     */
    @Override
    public void aoSair() {
        this.model.removerObservador(this);
        this.alocacao.removerObservador(this);
    }

    /**
     * Recarrega a tabela mantendo a reserva selecionada.
     *
     * @param origem Model que mudou
     */
    @Override
    public void atualizar(Observavel origem) {
        Reserva selecionada = this.tabelaReservas.getSelectionModel().getSelectedItem();
        this.filtrar();
        if (selecionada != null) {
            this.tabelaReservas.getItems().stream()
                    .filter(r -> r.getId().equals(selecionada.getId()))
                    .findFirst()
                    .ifPresent(r -> this.tabelaReservas.getSelectionModel().select(r));
        }
    }

    /**
     * Preenche as listas de clientes, filiais e grupos e os mapas de exibição.
     */
    private void carregarListas() {
        this.executar(() -> {
            List<Cliente> listaClientes = this.model.listarClientes();
            List<Filial> filiais = this.model.listarFiliais();
            List<GrupoCarro> grupos = this.model.listarGrupos();
            listaClientes.forEach(c -> this.nomesClientes.put(c.getId(), c.getNome()));
            filiais.forEach(f -> this.nomesFiliais.put(f.getId(), f.getNome()));
            grupos.forEach(g -> this.codigosGrupos.put(g.getId(), g.getCodigo()));
            this.campoCliente.setItems(FXCollections.observableArrayList(listaClientes));
            this.campoFilialRetirada.setItems(FXCollections.observableArrayList(filiais));
            this.campoFilialDevolucao.setItems(FXCollections.observableArrayList(filiais));
            this.campoGrupo.setItems(FXCollections.observableArrayList(grupos));
            this.carregarModelos(null);
        });
    }

    /**
     * Mostra no campo de modelo apenas os modelos do grupo escolhido.
     *
     * @param grupo grupo escolhido; nulo mostra todos os modelos
     */
    private void carregarModelos(GrupoCarro grupo) {
        this.executar(() -> {
            this.campoModelo.setValue(null);
            this.campoModelo.setItems(FXCollections.observableArrayList(this.model.listarModelos(grupo == null ? null : grupo.getId())));
        });
    }

    /**
     * Mostra a cota, a ocupação e as vagas do grupo na filial de retirada no dia.
     */
    @FXML
    private void consultarCapacidade() {
        this.executar(() -> {
            Filial filial = Optional.ofNullable(this.campoFilialRetirada.getValue())
                    .orElseThrow(() -> new RegraNegocioException("Informe a filial de retirada."));
            if (this.campoDataRetirada.getValue() == null) {
                throw new RegraNegocioException("Informe a data de retirada.");
            }
            GrupoCarro grupo = this.grupoEscolhido();
            CapacidadeFilial capacidade = this.model.consultarCapacidade(filial.getId(), grupo.getId(), this.campoDataRetirada.getValue());
            this.rotuloCapacidade.setText("Grupo " + grupo.getCodigo() + " em " + filial.getNome() + " no dia "
                    + formatar(this.campoDataRetirada.getValue()) + ": cota " + capacidade.cota()
                    + ", reservas " + capacidade.reservas() + ", locações " + capacidade.locacoes()
                    + ", disponível " + capacidade.disponivel());
        });
    }

    /**
     * Registra a reserva com os dados do formulário.
     */
    @FXML
    private void registrar() {
        Reserva dados = new Reserva();
        if (this.executar(() -> {
            dados.setClienteId(this.campoCliente.getValue() == null ? null : this.campoCliente.getValue().getId());
            dados.setFilialRetiradaId(this.campoFilialRetirada.getValue() == null ? null : this.campoFilialRetirada.getValue().getId());
            dados.setFilialDevolucaoPrevistaId(this.campoFilialDevolucao.getValue() == null ? null : this.campoFilialDevolucao.getValue().getId());
            dados.setGrupoCarroId(this.campoGrupo.getValue() == null ? null : this.campoGrupo.getValue().getId());
            dados.setModeloCarroId(this.campoModelo.getValue() == null ? null : this.campoModelo.getValue().getId());
            LocalDateTime retirada = this.lerDataHora(this.campoDataRetirada, this.campoHoraRetirada, "retirada");
            LocalDateTime devolucao = this.lerDataHora(this.campoDataDevolucao, this.campoHoraDevolucao, "devolução");
            dados.setRetiradaPrevista(retirada);
            dados.setDevolucaoPrevista(devolucao);
            dados.setGarantidaCartao(this.campoGarantida.isSelected());
            this.model.registrar(dados);
        })) {
            this.informar("Reserva #" + dados.getId() + " registrada e pendente de aprovação e alocação.");
            this.limpar();
        }
    }

    /**
     * Limpa o formulário de nova reserva.
     */
    @FXML
    private void limpar() {
        this.campoCliente.setValue(null);
        this.campoFilialRetirada.setValue(null);
        this.campoFilialDevolucao.setValue(null);
        this.campoGrupo.setValue(null);
        this.campoModelo.setValue(null);
        this.campoDataRetirada.setValue(null);
        this.campoHoraRetirada.clear();
        this.campoDataDevolucao.setValue(null);
        this.campoHoraDevolucao.clear();
        this.campoGarantida.setSelected(false);
        this.rotuloCapacidade.setText("");
    }

    /**
     * Lista as reservas no estado escolhido no filtro, ou todas.
     */
    @FXML
    private void filtrar() {
        this.executar(() -> this.tabelaReservas.setItems(FXCollections.observableArrayList(this.model.listarPorStatus(this.campoFiltroStatus.getValue()))));
    }

    /**
     * Remove o filtro de estado e lista todas as reservas.
     */
    @FXML
    private void mostrarTodas() {
        this.campoFiltroStatus.setValue(null);
        this.filtrar();
    }

    /**
     * Aprova a reserva selecionada.
     */
    @FXML
    private void aprovar() {
        Reserva reserva = this.selecionada();
        if (reserva != null && this.executar(() -> this.model.aprovar(reserva.getId()))) {
            this.informar("Reserva #" + reserva.getId() + " confirmada.");
        }
    }

    /**
     * Rejeita a reserva selecionada, pedindo o motivo.
     */
    @FXML
    private void rejeitar() {
        Reserva reserva = this.selecionada();
        if (reserva == null) {
            return;
        }
        this.perguntar("Rejeitar reserva", "Motivo da rejeição:").ifPresent(motivo -> {
            if (this.executar(() -> this.model.rejeitar(reserva.getId(), motivo))) {
                this.informar("Reserva #" + reserva.getId() + " rejeitada.");
            }
        });
    }

    /**
     * Cancela a reserva selecionada após confirmação.
     */
    @FXML
    private void cancelar() {
        Reserva reserva = this.selecionada();
        if (reserva == null || !this.confirmar("Cancelar a reserva #" + reserva.getId() + "?")) {
            return;
        }
        String motivo = this.perguntar("Cancelar reserva", "Motivo (opcional):").orElse(null);
        if (this.executar(() -> this.model.cancelar(reserva.getId(), motivo))) {
            this.informar("Reserva #" + reserva.getId() + " cancelada.");
        }
    }

    /**
     * Obtém grupo escolhido, ou o grupo do modelo, ou o grupo A.
     *
     * @return grupo escolhido, ou o grupo do modelo, ou o grupo A
     */
    private GrupoCarro grupoEscolhido() {
        if (this.campoGrupo.getValue() != null) {
            return this.campoGrupo.getValue();
        }
        Long grupoId = this.campoModelo.getValue() == null ? null : this.campoModelo.getValue().getGrupoCarroId();
        return this.campoGrupo.getItems().stream()
                .filter(g -> grupoId == null ? "A".equals(g.getCodigo()) : g.getId().equals(grupoId))
                .findFirst()
                .orElseThrow(() -> new RegraNegocioException("Informe o grupo."));
    }

    /**
     * Obtém reserva selecionada na tabela, ou nulo após avisar o usuário.
     *
     * @return reserva selecionada na tabela, ou nulo após avisar o usuário
     */
    private Reserva selecionada() {
        Reserva reserva = this.tabelaReservas.getSelectionModel().getSelectedItem();
        if (reserva == null) {
            this.avisar("Selecione uma reserva na tabela.");
        }
        return reserva;
    }

    /**
     * Exibe o histórico do cliente da reserva selecionada.
     *
     * @param reserva reserva selecionada, ou nulo
     */
    private void exibirHistorico(Reserva reserva) {
        if (reserva == null) {
            this.textoHistorico.clear();
            return;
        }
        this.executar(() -> this.textoHistorico.setText(this.descrever(this.clientes.consultarHistorico(reserva.getClienteId()))));
    }

    /**
     * Obtém texto resumido para apoiar a aprovação.
     *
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
