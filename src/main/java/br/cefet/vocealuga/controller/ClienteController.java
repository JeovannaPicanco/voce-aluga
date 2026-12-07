package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.ClienteModel;
import br.cefet.vocealuga.model.HistoricoCliente;
import br.cefet.vocealuga.model.Modelos;
import br.cefet.vocealuga.model.entity.CartaoCredito;
import br.cefet.vocealuga.model.entity.Cliente;
import br.cefet.vocealuga.model.entity.Habilitacao;
import br.cefet.vocealuga.model.entity.ListaNegra;
import br.cefet.vocealuga.model.entity.Locacao;
import br.cefet.vocealuga.model.entity.OcorrenciaCliente;
import br.cefet.vocealuga.model.entity.Reserva;
import br.cefet.vocealuga.model.entity.SeguroMotorista;
import br.cefet.vocealuga.model.entity.enums.TipoOcorrencia;
import br.cefet.vocealuga.model.observer.Observador;
import br.cefet.vocealuga.model.observer.Observavel;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/**
 * Controlador da visão de clientes: cadastro, documentos, ocorrências e histórico.
 */
public class ClienteController extends ControladorTela implements Observador {

    /** Model de clientes, observado por esta visão. */
    private final ClienteModel model;

    @FXML private TextField campoPesquisa;
    @FXML private TableView<Cliente> tabelaClientes;
    @FXML private TableColumn<Cliente, String> colunaNome;
    @FXML private TableColumn<Cliente, String> colunaCpf;
    @FXML private TableColumn<Cliente, String> colunaNascimento;
    @FXML private TabPane abas;

    @FXML private Label rotuloSelecionado;
    @FXML private TextField campoNome;
    @FXML private TextField campoCpf;
    @FXML private DatePicker campoNascimento;
    @FXML private TextField campoEmail;
    @FXML private TextField campoTelefone;

    @FXML private TableView<Habilitacao> tabelaHabilitacoes;
    @FXML private TableColumn<Habilitacao, String> colunaHabNumero;
    @FXML private TableColumn<Habilitacao, String> colunaHabPais;
    @FXML private TableColumn<Habilitacao, String> colunaHabPrimeira;
    @FXML private TableColumn<Habilitacao, String> colunaHabValidade;
    @FXML private TextField campoHabNumero;
    @FXML private TextField campoHabCategoria;
    @FXML private TextField campoHabPais;
    @FXML private DatePicker campoHabPrimeira;
    @FXML private DatePicker campoHabValidade;

    @FXML private TableView<CartaoCredito> tabelaCartoes;
    @FXML private TableColumn<CartaoCredito, String> colunaCartao;
    @FXML private TableColumn<CartaoCredito, String> colunaCartaoValidade;
    @FXML private TextField campoCartaoToken;
    @FXML private TextField campoCartaoFinal;
    @FXML private TextField campoCartaoBandeira;
    @FXML private TextField campoCartaoMes;
    @FXML private TextField campoCartaoAno;

    @FXML private TableView<SeguroMotorista> tabelaSeguros;
    @FXML private TableColumn<SeguroMotorista, String> colunaSeguradora;
    @FXML private TableColumn<SeguroMotorista, String> colunaApolice;
    @FXML private TableColumn<SeguroMotorista, String> colunaPaises;
    @FXML private TableColumn<SeguroMotorista, String> colunaSeguroValidade;
    @FXML private TextField campoSeguradora;
    @FXML private TextField campoApolice;
    @FXML private TextField campoPaises;
    @FXML private DatePicker campoSeguroValidade;

    @FXML private ComboBox<TipoOcorrencia> campoOcorrenciaTipo;
    @FXML private TextField campoOcorrenciaLocacao;
    @FXML private TextArea campoOcorrenciaDescricao;
    @FXML private TextArea textoHistorico;

    /** Cliente em edição; nulo durante um novo cadastro. */
    private Cliente selecionado;

    /**
     * @param modelos   Models da aplicação
     * @param navegador seletor de visões
     */
    public ClienteController(Modelos modelos, Navegador navegador) {
        this.model = modelos.getCliente();
    }

    /**
     * Configura as colunas das tabelas, registra a visão no Model e carrega a lista de clientes.
     */
    @FXML
    private void initialize() {
        coluna(colunaNome, Cliente::getNome);
        coluna(colunaCpf, c -> c.getCpf() == null ? "" : c.getCpf());
        coluna(colunaNascimento, c -> formatar(c.getDataNascimento()));
        coluna(colunaHabNumero, Habilitacao::getNumero);
        coluna(colunaHabPais, Habilitacao::getPaisEmissor);
        coluna(colunaHabPrimeira, h -> formatar(h.getDataPrimeiraHabilitacao()));
        coluna(colunaHabValidade, h -> formatar(h.getDataValidade()));
        coluna(colunaCartao, CartaoCredito::toString);
        coluna(colunaCartaoValidade, c -> String.format("%02d/%d", c.getValidadeMes(), c.getValidadeAno()));
        coluna(colunaSeguradora, SeguroMotorista::getSeguradora);
        coluna(colunaApolice, SeguroMotorista::getNumeroApolice);
        coluna(colunaPaises, SeguroMotorista::getPaisesCobertos);
        coluna(colunaSeguroValidade, s -> formatar(s.getDataValidade()));
        campoOcorrenciaTipo.setItems(FXCollections.observableArrayList(
                TipoOcorrencia.ACIDENTE, TipoOcorrencia.PAGAMENTO, TipoOcorrencia.OUTRA));
        tabelaClientes.getSelectionModel().selectedItemProperty().addListener((obs, antes, cliente) -> selecionar(cliente));
        model.adicionarObservador(this);
        pesquisar();
        selecionar(null);
    }

    @Override
    public void aoSair() {
        model.removerObservador(this);
    }

    @Override
    public void atualizar(Observavel origem) {
        Long idSelecionado = selecionado == null ? null : selecionado.getId();
        pesquisar();
        if (idSelecionado != null) {
            tabelaClientes.getItems().stream()
                    .filter(c -> c.getId().equals(idSelecionado))
                    .findFirst()
                    .ifPresent(c -> tabelaClientes.getSelectionModel().select(c));
        }
    }

    /**
     * Filtra a lista de clientes pelo texto digitado.
     */
    @FXML
    private void pesquisar() {
        executar(() -> tabelaClientes.setItems(FXCollections.observableArrayList(model.pesquisar(campoPesquisa.getText()))));
    }

    /**
     * Limpa o formulário para o cadastro de um novo cliente.
     */
    @FXML
    private void novo() {
        tabelaClientes.getSelectionModel().clearSelection();
        selecionar(null);
        abas.getSelectionModel().selectFirst();
        campoNome.requestFocus();
    }

    /**
     * Cadastra o cliente novo ou atualiza o cliente selecionado (RF09).
     */
    @FXML
    private void salvar() {
        Cliente cliente = selecionado == null ? new Cliente() : selecionado;
        cliente.setNome(campoNome.getText());
        cliente.setCpf(campoCpf.getText());
        cliente.setDataNascimento(campoNascimento.getValue());
        cliente.setEmail(campoEmail.getText());
        cliente.setTelefone(campoTelefone.getText());
        boolean novo = cliente.getId() == null;
        if (executar(() -> {
            if (novo) {
                model.cadastrar(cliente);
            } else {
                model.atualizar(cliente);
            }
        })) {
            informar(novo ? "Cliente cadastrado e disponível para reservas e locações." : "Dados atualizados.");
            selecionado = cliente;
            atualizar(model);
        }
    }

    /**
     * Registra uma habilitação para o cliente selecionado.
     */
    @FXML
    private void adicionarHabilitacao() {
        if (!exigirSelecao()) {
            return;
        }
        Habilitacao habilitacao = new Habilitacao();
        habilitacao.setClienteId(selecionado.getId());
        habilitacao.setNumero(campoHabNumero.getText());
        habilitacao.setCategoria(campoHabCategoria.getText());
        habilitacao.setPaisEmissor(campoHabPais.getText());
        habilitacao.setDataPrimeiraHabilitacao(campoHabPrimeira.getValue());
        habilitacao.setDataValidade(campoHabValidade.getValue());
        if (executar(() -> model.adicionarHabilitacao(habilitacao))) {
            campoHabNumero.clear();
            campoHabCategoria.clear();
        }
    }

    /**
     * Registra um cartão de crédito para o cliente selecionado.
     */
    @FXML
    private void adicionarCartao() {
        if (!exigirSelecao()) {
            return;
        }
        executar(() -> {
            CartaoCredito cartao = new CartaoCredito();
            cartao.setClienteId(selecionado.getId());
            cartao.setTokenReferencia(campoCartaoToken.getText());
            cartao.setUltimosQuatro(campoCartaoFinal.getText());
            cartao.setBandeira(campoCartaoBandeira.getText());
            cartao.setValidadeMes(lerInteiro(campoCartaoMes, "mês de validade"));
            cartao.setValidadeAno(lerInteiro(campoCartaoAno, "ano de validade"));
            model.adicionarCartao(cartao);
            campoCartaoToken.clear();
            campoCartaoFinal.clear();
        });
    }

    /**
     * Registra uma apólice de seguro para o cliente selecionado (RNF10).
     */
    @FXML
    private void adicionarSeguro() {
        if (!exigirSelecao()) {
            return;
        }
        SeguroMotorista seguro = new SeguroMotorista();
        seguro.setClienteId(selecionado.getId());
        seguro.setSeguradora(campoSeguradora.getText());
        seguro.setNumeroApolice(campoApolice.getText());
        seguro.setPaisesCobertos(campoPaises.getText());
        seguro.setDataValidade(campoSeguroValidade.getValue());
        if (executar(() -> model.adicionarSeguro(seguro))) {
            campoApolice.clear();
        }
    }

    /**
     * Registra uma ocorrência no histórico do cliente selecionado (RF11, RF24, RF25).
     */
    @FXML
    private void registrarOcorrencia() {
        if (!exigirSelecao()) {
            return;
        }
        if (executar(() -> {
            String locacao = campoOcorrenciaLocacao.getText();
            Long locacaoId = locacao == null || locacao.isBlank() ? null : Long.valueOf(lerInteiro(campoOcorrenciaLocacao, "locação"));
            model.registrarOcorrencia(selecionado.getId(), locacaoId, campoOcorrenciaTipo.getValue(), campoOcorrenciaDescricao.getText());
        })) {
            campoOcorrenciaDescricao.clear();
            campoOcorrenciaLocacao.clear();
            informar("Ocorrência registrada no histórico do cliente.");
        }
    }

    /**
     * @return {@code true} se há um cliente cadastrado selecionado; caso contrário avisa o usuário
     */
    private boolean exigirSelecao() {
        if (selecionado == null || selecionado.getId() == null) {
            avisar("Selecione um cliente na lista.");
            return false;
        }
        return true;
    }

    /**
     * Exibe os dados, documentos e histórico de um cliente.
     *
     * @param cliente cliente selecionado; nulo prepara um novo cadastro
     */
    private void selecionar(Cliente cliente) {
        selecionado = cliente;
        rotuloSelecionado.setText(cliente == null ? "Novo cliente" : cliente.getNome());
        campoNome.setText(cliente == null ? "" : cliente.getNome());
        campoCpf.setText(cliente == null || cliente.getCpf() == null ? "" : cliente.getCpf());
        campoNascimento.setValue(cliente == null ? null : cliente.getDataNascimento());
        campoEmail.setText(cliente == null || cliente.getEmail() == null ? "" : cliente.getEmail());
        campoTelefone.setText(cliente == null || cliente.getTelefone() == null ? "" : cliente.getTelefone());
        if (cliente == null) {
            tabelaHabilitacoes.getItems().clear();
            tabelaCartoes.getItems().clear();
            tabelaSeguros.getItems().clear();
            textoHistorico.clear();
            return;
        }
        executar(() -> {
            tabelaHabilitacoes.setItems(FXCollections.observableArrayList(model.listarHabilitacoes(cliente.getId())));
            tabelaCartoes.setItems(FXCollections.observableArrayList(model.listarCartoes(cliente.getId())));
            tabelaSeguros.setItems(FXCollections.observableArrayList(model.listarSeguros(cliente.getId())));
            textoHistorico.setText(descrever(model.consultarHistorico(cliente.getId())));
        });
    }

    /**
     * Monta o texto do histórico exibido na aba Histórico (RF27).
     *
     * @param historico histórico consultado no Model
     * @return texto formatado
     */
    private String descrever(HistoricoCliente historico) {
        StringBuilder texto = new StringBuilder();
        texto.append(historico.isRestrito() ? "SITUAÇÃO: CLIENTE NA LISTA NEGRA\n\n" : "Situação: sem restrições\n\n");
        texto.append("Reservas (").append(historico.reservas().size()).append(")\n");
        for (Reserva r : historico.reservas()) {
            texto.append(String.format("  #%d  %s a %s  %s%n", r.getId(), formatar(r.getRetiradaPrevista()),
                    formatar(r.getDevolucaoPrevista()), r.getStatus()));
        }
        texto.append("\nLocações (").append(historico.locacoes().size()).append(")\n");
        for (Locacao l : historico.locacoes()) {
            texto.append(String.format("  #%d  %s a %s  %s%n", l.getId(), formatar(l.getRetiradaPrevista()),
                    formatar(l.getDevolucaoReal() != null ? l.getDevolucaoReal() : l.getDevolucaoPrevista()), l.getStatus()));
        }
        texto.append("\nOcorrências (").append(historico.ocorrencias().size()).append(")\n");
        for (OcorrenciaCliente o : historico.ocorrencias()) {
            texto.append(String.format("  %s  %s: %s%n", formatar(o.getDataHora()), o.getTipo(), o.getDescricao()));
        }
        texto.append("\nLista negra (").append(historico.listaNegra().size()).append(")\n");
        for (ListaNegra item : historico.listaNegra()) {
            texto.append(String.format("  %s a %s: %s%n", formatar(item.getDataInclusao()),
                    item.getDataRemocao() == null ? "atual" : formatar(item.getDataRemocao()), item.getMotivo()));
        }
        return texto.toString();
    }
}
