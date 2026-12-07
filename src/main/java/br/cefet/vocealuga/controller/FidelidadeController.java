package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.ClienteModel;
import br.cefet.vocealuga.model.FidelidadeModel;
import br.cefet.vocealuga.model.Modelos;
import br.cefet.vocealuga.model.dto.customer.Cliente;
import br.cefet.vocealuga.model.dto.finance.MovimentoPontos;
import br.cefet.vocealuga.model.dto.operation.AnaliseEntradaFidelidade;
import br.cefet.vocealuga.model.dto.operation.ParticipanteFidelidade;
import br.cefet.vocealuga.model.dto.rental.Locacao;
import br.cefet.vocealuga.model.dto.rental.Reserva;
import br.cefet.vocealuga.model.observer.Observador;
import br.cefet.vocealuga.model.observer.Observavel;
import java.math.BigDecimal;
import java.util.function.Function;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

/**
 * Controlador da visão do programa de fidelidade: participantes, entrada no
 * programa, extrato, locação gratuita e uso de pontos.
 */
public class FidelidadeController extends ControladorTela implements Observador {

    /** Model do programa de fidelidade, observado por esta visão. */
    private final FidelidadeModel model;
    /** Model de clientes, usado para listar os não participantes. */
    private final ClienteModel clienteModel;

    /** Tabela de participantes do programa de fidelidade. */
    @FXML private TableView<ParticipanteFidelidade> tabelaParticipantes;
    /** Coluna "Cliente" de {@link #tabelaParticipantes}. */
    @FXML private TableColumn<ParticipanteFidelidade, String> colunaParticipante;
    /** Coluna "Saldo (pontos)" de {@link #tabelaParticipantes}. */
    @FXML private TableColumn<ParticipanteFidelidade, String> colunaSaldo;
    /** Coluna "Desde" de {@link #tabelaParticipantes}. */
    @FXML private TableColumn<ParticipanteFidelidade, String> colunaDesde;
    /** Campo de texto "Nome ou CPF". */
    @FXML private TextField campoPesquisa;
    /** Tabela de clientes. */
    @FXML private TableView<Cliente> tabelaClientes;
    /** Coluna "Nome" de {@link #tabelaClientes}. */
    @FXML private TableColumn<Cliente, String> colunaClienteNome;
    /** Coluna "CPF" de {@link #tabelaClientes}. */
    @FXML private TableColumn<Cliente, String> colunaClienteCpf;

    /** Rótulo com o cliente selecionado. */
    @FXML private Label rotuloSelecionado;
    /** Rótulo com a situação do cliente no programa de fidelidade. */
    @FXML private Label rotuloSituacao;
    /** Tabela de movimentos de pontos do cliente selecionado. */
    @FXML private TableView<MovimentoPontos> tabelaExtrato;
    /** Coluna "Data" de {@link #tabelaExtrato}. */
    @FXML private TableColumn<MovimentoPontos, String> colunaData;
    /** Coluna "Tipo" de {@link #tabelaExtrato}. */
    @FXML private TableColumn<MovimentoPontos, String> colunaTipo;
    /** Coluna "Pontos" de {@link #tabelaExtrato}. */
    @FXML private TableColumn<MovimentoPontos, String> colunaPontos;
    /** Coluna "Validade" de {@link #tabelaExtrato}. */
    @FXML private TableColumn<MovimentoPontos, String> colunaValidade;
    /** Coluna "Origem" de {@link #tabelaExtrato}. */
    @FXML private TableColumn<MovimentoPontos, String> colunaOrigem;
    /** Seletor "Reserva pendente ou confirmada". */
    @FXML private ComboBox<Reserva> campoReserva;
    /** Seletor "Locação devolvida". */
    @FXML private ComboBox<Locacao> campoLocacao;
    /** Campo de texto "Pontos". */
    @FXML private TextField campoPontos;

    /** Cliente cujas informações de fidelidade estão em exibição. */
    private Cliente selecionado;

    /**
     * Cria o controlador com os Models e o seletor de visões informados.
     *
     * @param modelos   Models da aplicação
     * @param navegador seletor de visões
     */
    public FidelidadeController(Modelos modelos, Navegador navegador) {
        this.model = modelos.getFidelidade();
        this.clienteModel = modelos.getCliente();
    }

    /**
     * Configura tabelas e listas, registra a visão no Model e carrega os participantes.
     */
    @FXML
    private void initialize() {
        coluna(this.colunaParticipante, p -> p.getCliente().getNome());
        coluna(this.colunaSaldo, p -> String.valueOf(p.getSaldo()));
        coluna(this.colunaDesde, p -> formatar(p.getParticipacao().getQualificadoEm()));
        coluna(this.colunaClienteNome, Cliente::getNome);
        coluna(this.colunaClienteCpf, c -> c.getCpf() == null ? "" : c.getCpf());
        coluna(this.colunaData, m -> formatar(m.getOcorridoEm()));
        coluna(this.colunaTipo, m -> m.getTipo().name());
        coluna(this.colunaPontos, m -> String.valueOf(m.getPontos()));
        coluna(this.colunaValidade, m -> formatar(m.getValidadeEm()));
        coluna(this.colunaOrigem, m -> m.getLocacaoId() != null ? "Locação #" + m.getLocacaoId()
                : m.getReservaId() != null ? "Reserva #" + m.getReservaId() : "");
        this.campoReserva.setConverter(conversor(r -> String.format("#%d  %s a %s  %s", r.getId(),
                formatar(r.getRetiradaPrevista()), formatar(r.getDevolucaoPrevista()), r.getStatus())));
        this.campoLocacao.setConverter(conversor(l -> String.format("#%d  devolvida em %s", l.getId(), formatar(l.getDevolucaoReal()))));
        this.tabelaParticipantes.getSelectionModel().selectedItemProperty().addListener((obs, antes, p) -> {
            if (p != null) {
                this.selecionar(p.getCliente());
            }
        });
        this.tabelaClientes.getSelectionModel().selectedItemProperty().addListener((obs, antes, c) -> {
            if (c != null) {
                this.selecionar(c);
            }
        });
        this.model.adicionarObservador(this);
        this.pesquisar();
        this.atualizar(this.model);
    }

    /**
     * Cancela o registro da visão no Model ao sair da tela.
     */
    @Override
    public void aoSair() {
        this.model.removerObservador(this);
    }

    /**
     * Recarrega os participantes e os dados do cliente selecionado quando o Model muda.
     *
     * @param origem Model que notificou a mudança
     */
    @Override
    public void atualizar(Observavel origem) {
        this.executar(() -> this.tabelaParticipantes.setItems(FXCollections.observableArrayList(this.model.listarParticipantes())));
        this.selecionar(this.selecionado);
    }

    /**
     * Pesquisa clientes por nome ou CPF para análise de entrada no programa.
     */
    @FXML
    private void pesquisar() {
        this.executar(() -> this.tabelaClientes.setItems(FXCollections.observableArrayList(this.clienteModel.pesquisar(this.campoPesquisa.getText()))));
    }

    /**
     * Mostra se o cliente selecionado atende ao critério de entrada.
     */
    @FXML
    private void analisarEntrada() {
        if (!this.exigirSelecao()) {
            return;
        }
        this.executar(() -> {
            AnaliseEntradaFidelidade analise = this.model.analisarEntrada(this.selecionado.getId());
            if (analise.isParticipa()) {
                this.informar("O cliente já está registrado no programa de fidelidade.");
            } else if (analise.atendeCriterio()) {
                this.informar("O cliente possui " + analise.getLocacoesPagas() + " locações pagas no último ano e pode entrar no programa.");
            } else {
                this.avisar("O cliente não atende ao critério de entrada: " + analise.getLocacoesPagas() + " de "
                        + analise.getLocacoesExigidas() + " locações pagas no último ano.");
            }
        });
    }

    /**
     * Registra o cliente selecionado no programa.
     */
    @FXML
    private void inscrever() {
        if (!this.exigirSelecao()) {
            return;
        }
        if (this.executar(() -> this.model.inscrever(this.selecionado.getId()))) {
            this.informar("Cliente registrado no programa. Saldo inicial: " + this.model.consultarSaldo(this.selecionado.getId()) + " pontos.");
        }
    }

    /**
     * Converte a reserva escolhida em locação gratuita paga com pontos.
     */
    @FXML
    private void resgatar() {
        if (!this.exigirSelecao()) {
            return;
        }
        Reserva reserva = this.campoReserva.getValue();
        if (reserva == null) {
            this.avisar("Selecione a reserva.");
            return;
        }
        if (!this.confirmar("Usar pontos para tornar gratuita a reserva #" + reserva.getId()
                + "? Extras, seguro, combustível e impostos continuam a ser pagos em dinheiro ou cartão.")) {
            return;
        }
        this.executar(() -> {
            int pontos = this.model.resgatarLocacaoGratuita(reserva.getId());
            this.informar(pontos + " pontos resgatados. A reserva #" + reserva.getId() + " terá o custo básico coberto por pontos.");
        });
    }

    /**
     * Usa pontos no pagamento do custo básico da locação escolhida.
     */
    @FXML
    private void usarPontos() {
        if (!this.exigirSelecao()) {
            return;
        }
        Locacao locacao = this.campoLocacao.getValue();
        if (locacao == null) {
            this.avisar("Selecione a locação.");
            return;
        }
        this.executar(() -> {
            BigDecimal valor = this.model.usarPontosNaLocacao(locacao.getId(), this.lerInteiro(this.campoPontos, "pontos"));
            this.campoPontos.clear();
            this.informar("Pontos aplicados: " + moeda(valor) + " abatidos do custo básico. O restante deve ser pago em dinheiro ou cartão.");
        });
    }

    /**
     * Verifica se há cliente selecionado; caso contrário avisa o usuário.
     *
     * @return {@code true} se há cliente selecionado; caso contrário avisa o usuário
     */
    private boolean exigirSelecao() {
        if (this.selecionado == null) {
            this.avisar("Selecione um cliente.");
            return false;
        }
        return true;
    }

    /**
     * Exibe a situação, o extrato e as opções de uso de pontos do cliente.
     *
     * @param cliente cliente escolhido; nulo limpa a área de detalhes
     */
    private void selecionar(Cliente cliente) {
        this.selecionado = cliente;
        this.rotuloSelecionado.setText(cliente == null ? "Selecione um cliente" : cliente.getNome());
        if (cliente == null) {
            this.rotuloSituacao.setText("");
            this.tabelaExtrato.getItems().clear();
            this.campoReserva.getItems().clear();
            this.campoLocacao.getItems().clear();
            return;
        }
        this.executar(() -> {
            boolean participa = this.model.isFidelizado(cliente.getId());
            this.rotuloSituacao.setText(participa
                    ? "Participante do programa. Saldo válido: " + this.model.consultarSaldo(cliente.getId()) + " pontos."
                    : "Não participa do programa de fidelidade.");
            this.tabelaExtrato.setItems(FXCollections.observableArrayList(this.model.listarExtrato(cliente.getId())));
            this.campoReserva.setItems(FXCollections.observableArrayList(this.model.listarReservasParaResgate(cliente.getId())));
            this.campoLocacao.setItems(FXCollections.observableArrayList(this.model.listarLocacoesParaUsoDePontos(cliente.getId())));
        });
    }

    /**
     * Cria um conversor que exibe cada item pelo texto informado.
     *
     * @param texto função que descreve o item
     * @param <T>   tipo dos itens da lista
     * @return conversor que exibe cada item pela descrição informada
     */
    private static <T> StringConverter<T> conversor(Function<T, String> texto) {
        return new StringConverter<>() {
            @Override
            public String toString(T item) {
                return item == null ? "" : texto.apply(item);
            }

            @Override
            public T fromString(String valor) {
                return null;
            }
        };
    }
}
