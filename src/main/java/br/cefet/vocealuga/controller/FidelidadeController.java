package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.AnaliseEntradaFidelidade;
import br.cefet.vocealuga.model.ClienteModel;
import br.cefet.vocealuga.model.FidelidadeModel;
import br.cefet.vocealuga.model.Modelos;
import br.cefet.vocealuga.model.ParticipanteFidelidade;
import br.cefet.vocealuga.model.entity.Cliente;
import br.cefet.vocealuga.model.entity.Locacao;
import br.cefet.vocealuga.model.entity.MovimentoPontos;
import br.cefet.vocealuga.model.entity.Reserva;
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
 * programa, extrato, locação gratuita e uso de pontos (RF28, RF41, RF42).
 */
public class FidelidadeController extends ControladorTela implements Observador {

    /** Model do programa de fidelidade, observado por esta visão. */
    private final FidelidadeModel model;
    /** Model de clientes, usado para listar os não participantes. */
    private final ClienteModel clienteModel;

    @FXML private TableView<ParticipanteFidelidade> tabelaParticipantes;
    @FXML private TableColumn<ParticipanteFidelidade, String> colunaParticipante;
    @FXML private TableColumn<ParticipanteFidelidade, String> colunaSaldo;
    @FXML private TableColumn<ParticipanteFidelidade, String> colunaDesde;
    @FXML private TextField campoPesquisa;
    @FXML private TableView<Cliente> tabelaClientes;
    @FXML private TableColumn<Cliente, String> colunaClienteNome;
    @FXML private TableColumn<Cliente, String> colunaClienteCpf;

    @FXML private Label rotuloSelecionado;
    @FXML private Label rotuloSituacao;
    @FXML private TableView<MovimentoPontos> tabelaExtrato;
    @FXML private TableColumn<MovimentoPontos, String> colunaData;
    @FXML private TableColumn<MovimentoPontos, String> colunaTipo;
    @FXML private TableColumn<MovimentoPontos, String> colunaPontos;
    @FXML private TableColumn<MovimentoPontos, String> colunaValidade;
    @FXML private TableColumn<MovimentoPontos, String> colunaOrigem;
    @FXML private ComboBox<Reserva> campoReserva;
    @FXML private ComboBox<Locacao> campoLocacao;
    @FXML private TextField campoPontos;

    /** Cliente cujas informações de fidelidade estão em exibição. */
    private Cliente selecionado;

    /**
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
        coluna(colunaParticipante, p -> p.cliente().getNome());
        coluna(colunaSaldo, p -> String.valueOf(p.saldo()));
        coluna(colunaDesde, p -> formatar(p.participacao().getQualificadoEm()));
        coluna(colunaClienteNome, Cliente::getNome);
        coluna(colunaClienteCpf, c -> c.getCpf() == null ? "" : c.getCpf());
        coluna(colunaData, m -> formatar(m.getOcorridoEm()));
        coluna(colunaTipo, m -> m.getTipo().name());
        coluna(colunaPontos, m -> String.valueOf(m.getPontos()));
        coluna(colunaValidade, m -> formatar(m.getValidadeEm()));
        coluna(colunaOrigem, m -> m.getLocacaoId() != null ? "Locação #" + m.getLocacaoId()
                : m.getReservaId() != null ? "Reserva #" + m.getReservaId() : "");
        campoReserva.setConverter(conversor(r -> String.format("#%d  %s a %s  %s", r.getId(),
                formatar(r.getRetiradaPrevista()), formatar(r.getDevolucaoPrevista()), r.getStatus())));
        campoLocacao.setConverter(conversor(l -> String.format("#%d  devolvida em %s", l.getId(), formatar(l.getDevolucaoReal()))));
        tabelaParticipantes.getSelectionModel().selectedItemProperty().addListener((obs, antes, p) -> {
            if (p != null) {
                selecionar(p.cliente());
            }
        });
        tabelaClientes.getSelectionModel().selectedItemProperty().addListener((obs, antes, c) -> {
            if (c != null) {
                selecionar(c);
            }
        });
        model.adicionarObservador(this);
        pesquisar();
        atualizar(model);
    }

    /**
     * Cancela o registro da visão no Model ao sair da tela.
     */
    @Override
    public void aoSair() {
        model.removerObservador(this);
    }

    /**
     * Recarrega os participantes e os dados do cliente selecionado quando o Model muda.
     *
     * @param origem Model que notificou a mudança
     */
    @Override
    public void atualizar(Observavel origem) {
        executar(() -> tabelaParticipantes.setItems(FXCollections.observableArrayList(model.listarParticipantes())));
        selecionar(selecionado);
    }

    /**
     * Pesquisa clientes por nome ou CPF para análise de entrada no programa.
     */
    @FXML
    private void pesquisar() {
        executar(() -> tabelaClientes.setItems(FXCollections.observableArrayList(clienteModel.pesquisar(campoPesquisa.getText()))));
    }

    /**
     * Mostra se o cliente selecionado atende ao critério de entrada (RF28, RN19).
     */
    @FXML
    private void analisarEntrada() {
        if (!exigirSelecao()) {
            return;
        }
        executar(() -> {
            AnaliseEntradaFidelidade analise = model.analisarEntrada(selecionado.getId());
            if (analise.participa()) {
                informar("O cliente já está registrado no programa de fidelidade.");
            } else if (analise.atendeCriterio()) {
                informar("O cliente possui " + analise.locacoesPagas() + " locações pagas no último ano e pode entrar no programa.");
            } else {
                avisar("O cliente não atende ao critério de entrada: " + analise.locacoesPagas() + " de "
                        + analise.locacoesExigidas() + " locações pagas no último ano.");
            }
        });
    }

    /**
     * Registra o cliente selecionado no programa (RF28).
     */
    @FXML
    private void inscrever() {
        if (!exigirSelecao()) {
            return;
        }
        if (executar(() -> model.inscrever(selecionado.getId()))) {
            informar("Cliente registrado no programa. Saldo inicial: " + model.consultarSaldo(selecionado.getId()) + " pontos.");
        }
    }

    /**
     * Converte a reserva escolhida em locação gratuita paga com pontos (RN21, RN22).
     */
    @FXML
    private void resgatar() {
        if (!exigirSelecao()) {
            return;
        }
        Reserva reserva = campoReserva.getValue();
        if (reserva == null) {
            avisar("Selecione a reserva.");
            return;
        }
        if (!confirmar("Usar pontos para tornar gratuita a reserva #" + reserva.getId()
                + "? Extras, seguro, combustível e impostos continuam a ser pagos em dinheiro ou cartão.")) {
            return;
        }
        executar(() -> {
            int pontos = model.resgatarLocacaoGratuita(reserva.getId());
            informar(pontos + " pontos resgatados. A reserva #" + reserva.getId() + " terá o custo básico coberto por pontos.");
        });
    }

    /**
     * Usa pontos no pagamento do custo básico da locação escolhida (RF42).
     */
    @FXML
    private void usarPontos() {
        if (!exigirSelecao()) {
            return;
        }
        Locacao locacao = campoLocacao.getValue();
        if (locacao == null) {
            avisar("Selecione a locação.");
            return;
        }
        executar(() -> {
            BigDecimal valor = model.usarPontosNaLocacao(locacao.getId(), lerInteiro(campoPontos, "pontos"));
            campoPontos.clear();
            informar("Pontos aplicados: " + moeda(valor) + " abatidos do custo básico. O restante deve ser pago em dinheiro ou cartão.");
        });
    }

    /**
     * @return {@code true} se há cliente selecionado; caso contrário avisa o usuário
     */
    private boolean exigirSelecao() {
        if (selecionado == null) {
            avisar("Selecione um cliente.");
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
        selecionado = cliente;
        rotuloSelecionado.setText(cliente == null ? "Selecione um cliente" : cliente.getNome());
        if (cliente == null) {
            rotuloSituacao.setText("");
            tabelaExtrato.getItems().clear();
            campoReserva.getItems().clear();
            campoLocacao.getItems().clear();
            return;
        }
        executar(() -> {
            boolean participa = model.isFidelizado(cliente.getId());
            rotuloSituacao.setText(participa
                    ? "Participante do programa. Saldo válido: " + model.consultarSaldo(cliente.getId()) + " pontos."
                    : "Não participa do programa de fidelidade.");
            tabelaExtrato.setItems(FXCollections.observableArrayList(model.listarExtrato(cliente.getId())));
            campoReserva.setItems(FXCollections.observableArrayList(model.listarReservasParaResgate(cliente.getId())));
            campoLocacao.setItems(FXCollections.observableArrayList(model.listarLocacoesParaUsoDePontos(cliente.getId())));
        });
    }

    /**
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
