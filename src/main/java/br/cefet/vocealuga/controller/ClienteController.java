package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.ClienteModel;
import br.cefet.vocealuga.model.Modelos;
import br.cefet.vocealuga.model.dto.customer.CartaoCredito;
import br.cefet.vocealuga.model.dto.customer.Cliente;
import br.cefet.vocealuga.model.dto.customer.Habilitacao;
import br.cefet.vocealuga.model.dto.customer.ListaNegra;
import br.cefet.vocealuga.model.dto.customer.OcorrenciaCliente;
import br.cefet.vocealuga.model.dto.customer.SeguroMotorista;
import br.cefet.vocealuga.model.dto.enums.TipoOcorrencia;
import br.cefet.vocealuga.model.dto.operation.HistoricoCliente;
import br.cefet.vocealuga.model.dto.rental.Locacao;
import br.cefet.vocealuga.model.dto.rental.Reserva;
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

    /** Campo de texto "Nome ou CPF". */
    @FXML private TextField campoPesquisa;
    /** Tabela de clientes. */
    @FXML private TableView<Cliente> tabelaClientes;
    /** Coluna "Nome" de {@link #tabelaClientes}. */
    @FXML private TableColumn<Cliente, String> colunaNome;
    /** Coluna "CPF" de {@link #tabelaClientes}. */
    @FXML private TableColumn<Cliente, String> colunaCpf;
    /** Coluna "Nascimento" de {@link #tabelaClientes}. */
    @FXML private TableColumn<Cliente, String> colunaNascimento;
    /** Abas com os dados do cliente selecionado. */
    @FXML private TabPane abas;

    /** Rótulo com o cliente selecionado. */
    @FXML private Label rotuloSelecionado;
    /** Campo de texto "Nome". */
    @FXML private TextField campoNome;
    /** Campo de texto "CPF". */
    @FXML private TextField campoCpf;
    /** Seletor de data "Nascimento". */
    @FXML private DatePicker campoNascimento;
    /** Campo de texto "E-mail". */
    @FXML private TextField campoEmail;
    /** Campo de texto "Telefone". */
    @FXML private TextField campoTelefone;

    /** Tabela de habilitações do cliente selecionado. */
    @FXML private TableView<Habilitacao> tabelaHabilitacoes;
    /** Coluna "Número" de {@link #tabelaHabilitacoes}. */
    @FXML private TableColumn<Habilitacao, String> colunaHabNumero;
    /** Coluna "País" de {@link #tabelaHabilitacoes}. */
    @FXML private TableColumn<Habilitacao, String> colunaHabPais;
    /** Coluna "1ª habilitação" de {@link #tabelaHabilitacoes}. */
    @FXML private TableColumn<Habilitacao, String> colunaHabPrimeira;
    /** Coluna "Validade" de {@link #tabelaHabilitacoes}. */
    @FXML private TableColumn<Habilitacao, String> colunaHabValidade;
    /** Campo de texto "Número". */
    @FXML private TextField campoHabNumero;
    /** Campo de texto "Categoria". */
    @FXML private TextField campoHabCategoria;
    /** Campo de texto "Brasil". */
    @FXML private TextField campoHabPais;
    /** Seletor de data "1ª habilitação". */
    @FXML private DatePicker campoHabPrimeira;
    /** Seletor de data "Validade". */
    @FXML private DatePicker campoHabValidade;

    /** Tabela de cartões de crédito do cliente selecionado. */
    @FXML private TableView<CartaoCredito> tabelaCartoes;
    /** Coluna "Cartão" de {@link #tabelaCartoes}. */
    @FXML private TableColumn<CartaoCredito, String> colunaCartao;
    /** Coluna "Validade" de {@link #tabelaCartoes}. */
    @FXML private TableColumn<CartaoCredito, String> colunaCartaoValidade;
    /** Campo de texto "Token do provedor". */
    @FXML private TextField campoCartaoToken;
    /** Campo de texto "Final". */
    @FXML private TextField campoCartaoFinal;
    /** Campo de texto "Bandeira". */
    @FXML private TextField campoCartaoBandeira;
    /** Campo de texto "Mês". */
    @FXML private TextField campoCartaoMes;
    /** Campo de texto "Ano". */
    @FXML private TextField campoCartaoAno;

    /** Tabela de seguros do cliente selecionado. */
    @FXML private TableView<SeguroMotorista> tabelaSeguros;
    /** Coluna "Seguradora" de {@link #tabelaSeguros}. */
    @FXML private TableColumn<SeguroMotorista, String> colunaSeguradora;
    /** Coluna "Apólice" de {@link #tabelaSeguros}. */
    @FXML private TableColumn<SeguroMotorista, String> colunaApolice;
    /** Coluna "Países" de {@link #tabelaSeguros}. */
    @FXML private TableColumn<SeguroMotorista, String> colunaPaises;
    /** Coluna "Validade" de {@link #tabelaSeguros}. */
    @FXML private TableColumn<SeguroMotorista, String> colunaSeguroValidade;
    /** Campo de texto "Seguradora". */
    @FXML private TextField campoSeguradora;
    /** Campo de texto "Nº da apólice". */
    @FXML private TextField campoApolice;
    /** Campo de texto "Brasil". */
    @FXML private TextField campoPaises;
    /** Seletor de data "Validade". */
    @FXML private DatePicker campoSeguroValidade;

    /** Seletor "Tipo". */
    @FXML private ComboBox<TipoOcorrencia> campoOcorrenciaTipo;
    /** Campo de texto "Nº da locação (opcional)". */
    @FXML private TextField campoOcorrenciaLocacao;
    /** Área de texto "Descrição". */
    @FXML private TextArea campoOcorrenciaDescricao;
    /** Área de texto com o histórico do cliente selecionado. */
    @FXML private TextArea textoHistorico;

    /** Cliente em edição; nulo durante um novo cadastro. */
    private Cliente selecionado;

    /**
     * Cria o controlador com os Models e o seletor de visões informados.
     *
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
        coluna(this.colunaNome, Cliente::getNome);
        coluna(this.colunaCpf, c -> c.getCpf() == null ? "" : c.getCpf());
        coluna(this.colunaNascimento, c -> formatar(c.getDataNascimento()));
        coluna(this.colunaHabNumero, Habilitacao::getNumero);
        coluna(this.colunaHabPais, Habilitacao::getPaisEmissor);
        coluna(this.colunaHabPrimeira, h -> formatar(h.getDataPrimeiraHabilitacao()));
        coluna(this.colunaHabValidade, h -> formatar(h.getDataValidade()));
        coluna(this.colunaCartao, CartaoCredito::toString);
        coluna(this.colunaCartaoValidade, c -> String.format("%02d/%d", c.getValidadeMes(), c.getValidadeAno()));
        coluna(this.colunaSeguradora, SeguroMotorista::getSeguradora);
        coluna(this.colunaApolice, SeguroMotorista::getNumeroApolice);
        coluna(this.colunaPaises, SeguroMotorista::getPaisesCobertos);
        coluna(this.colunaSeguroValidade, s -> formatar(s.getDataValidade()));
        this.campoOcorrenciaTipo.setItems(FXCollections.observableArrayList(
                TipoOcorrencia.ACIDENTE, TipoOcorrencia.PAGAMENTO, TipoOcorrencia.OUTRA));
        this.tabelaClientes.getSelectionModel().selectedItemProperty().addListener((obs, antes, cliente) -> this.selecionar(cliente));
        this.model.adicionarObservador(this);
        this.pesquisar();
        this.selecionar(null);
    }

    @Override
    public void aoSair() {
        this.model.removerObservador(this);
    }

    @Override
    public void atualizar(Observavel origem) {
        Long idSelecionado = this.selecionado == null ? null : this.selecionado.getId();
        this.pesquisar();
        if (idSelecionado != null) {
            this.tabelaClientes.getItems().stream()
                    .filter(c -> c.getId().equals(idSelecionado))
                    .findFirst()
                    .ifPresent(c -> this.tabelaClientes.getSelectionModel().select(c));
        }
    }

    /**
     * Filtra a lista de clientes pelo texto digitado.
     */
    @FXML
    private void pesquisar() {
        this.executar(() -> this.tabelaClientes.setItems(FXCollections.observableArrayList(this.model.pesquisar(this.campoPesquisa.getText()))));
    }

    /**
     * Limpa o formulário para o cadastro de um novo cliente.
     */
    @FXML
    private void novo() {
        this.tabelaClientes.getSelectionModel().clearSelection();
        this.selecionar(null);
        this.abas.getSelectionModel().selectFirst();
        this.campoNome.requestFocus();
    }

    /**
     * Cadastra o cliente novo ou atualiza o cliente selecionado.
     */
    @FXML
    private void salvar() {
        Cliente cliente = this.selecionado == null ? new Cliente() : this.selecionado;
        cliente.setNome(this.campoNome.getText());
        cliente.setCpf(this.campoCpf.getText());
        cliente.setDataNascimento(this.campoNascimento.getValue());
        cliente.setEmail(this.campoEmail.getText());
        cliente.setTelefone(this.campoTelefone.getText());
        boolean novo = cliente.getId() == null;
        if (this.executar(() -> {
            if (novo) {
                this.model.cadastrar(cliente);
            } else {
                this.model.atualizar(cliente);
            }
        })) {
            this.informar(novo ? "Cliente cadastrado e disponível para reservas e locações." : "Dados atualizados.");
            this.selecionado = cliente;
            this.atualizar(this.model);
        }
    }

    /**
     * Registra uma habilitação para o cliente selecionado.
     */
    @FXML
    private void adicionarHabilitacao() {
        if (!this.exigirSelecao()) {
            return;
        }
        Habilitacao habilitacao = new Habilitacao();
        habilitacao.setClienteId(this.selecionado.getId());
        habilitacao.setNumero(this.campoHabNumero.getText());
        habilitacao.setCategoria(this.campoHabCategoria.getText());
        habilitacao.setPaisEmissor(this.campoHabPais.getText());
        habilitacao.setDataPrimeiraHabilitacao(this.campoHabPrimeira.getValue());
        habilitacao.setDataValidade(this.campoHabValidade.getValue());
        if (this.executar(() -> this.model.adicionarHabilitacao(habilitacao))) {
            this.campoHabNumero.clear();
            this.campoHabCategoria.clear();
        }
    }

    /**
     * Registra um cartão de crédito para o cliente selecionado.
     */
    @FXML
    private void adicionarCartao() {
        if (!this.exigirSelecao()) {
            return;
        }
        this.executar(() -> {
            CartaoCredito cartao = new CartaoCredito();
            cartao.setClienteId(this.selecionado.getId());
            cartao.setTokenReferencia(this.campoCartaoToken.getText());
            cartao.setUltimosQuatro(this.campoCartaoFinal.getText());
            cartao.setBandeira(this.campoCartaoBandeira.getText());
            cartao.setValidadeMes(this.lerInteiro(this.campoCartaoMes, "mês de validade"));
            cartao.setValidadeAno(this.lerInteiro(this.campoCartaoAno, "ano de validade"));
            this.model.adicionarCartao(cartao);
            this.campoCartaoToken.clear();
            this.campoCartaoFinal.clear();
        });
    }

    /**
     * Registra uma apólice de seguro para o cliente selecionado.
     */
    @FXML
    private void adicionarSeguro() {
        if (!this.exigirSelecao()) {
            return;
        }
        SeguroMotorista seguro = new SeguroMotorista();
        seguro.setClienteId(this.selecionado.getId());
        seguro.setSeguradora(this.campoSeguradora.getText());
        seguro.setNumeroApolice(this.campoApolice.getText());
        seguro.setPaisesCobertos(this.campoPaises.getText());
        seguro.setDataValidade(this.campoSeguroValidade.getValue());
        if (this.executar(() -> this.model.adicionarSeguro(seguro))) {
            this.campoApolice.clear();
        }
    }

    /**
     * Registra uma ocorrência no histórico do cliente selecionado.
     */
    @FXML
    private void registrarOcorrencia() {
        if (!this.exigirSelecao()) {
            return;
        }
        if (this.executar(() -> {
            String locacao = this.campoOcorrenciaLocacao.getText();
            Long locacaoId = locacao == null || locacao.isBlank() ? null : Long.valueOf(this.lerInteiro(this.campoOcorrenciaLocacao, "locação"));
            this.model.registrarOcorrencia(this.selecionado.getId(), locacaoId, this.campoOcorrenciaTipo.getValue(), this.campoOcorrenciaDescricao.getText());
        })) {
            this.campoOcorrenciaDescricao.clear();
            this.campoOcorrenciaLocacao.clear();
            this.informar("Ocorrência registrada no histórico do cliente.");
        }
    }

    /**
     * Verifica se há um cliente cadastrado selecionado; caso contrário avisa o usuário.
     *
     * @return {@code true} se há um cliente cadastrado selecionado; caso contrário avisa o usuário
     */
    private boolean exigirSelecao() {
        if (this.selecionado == null || this.selecionado.getId() == null) {
            this.avisar("Selecione um cliente na lista.");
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
        this.selecionado = cliente;
        this.rotuloSelecionado.setText(cliente == null ? "Novo cliente" : cliente.getNome());
        this.campoNome.setText(cliente == null ? "" : cliente.getNome());
        this.campoCpf.setText(cliente == null || cliente.getCpf() == null ? "" : cliente.getCpf());
        this.campoNascimento.setValue(cliente == null ? null : cliente.getDataNascimento());
        this.campoEmail.setText(cliente == null || cliente.getEmail() == null ? "" : cliente.getEmail());
        this.campoTelefone.setText(cliente == null || cliente.getTelefone() == null ? "" : cliente.getTelefone());
        if (cliente == null) {
            this.tabelaHabilitacoes.getItems().clear();
            this.tabelaCartoes.getItems().clear();
            this.tabelaSeguros.getItems().clear();
            this.textoHistorico.clear();
            return;
        }
        this.executar(() -> {
            this.tabelaHabilitacoes.setItems(FXCollections.observableArrayList(this.model.listarHabilitacoes(cliente.getId())));
            this.tabelaCartoes.setItems(FXCollections.observableArrayList(this.model.listarCartoes(cliente.getId())));
            this.tabelaSeguros.setItems(FXCollections.observableArrayList(this.model.listarSeguros(cliente.getId())));
            this.textoHistorico.setText(this.descrever(this.model.consultarHistorico(cliente.getId())));
        });
    }

    /**
     * Monta o texto do histórico exibido na aba Histórico.
     *
     * @param historico histórico consultado no Model
     * @return texto formatado
     */
    private String descrever(HistoricoCliente historico) {
        StringBuilder texto = new StringBuilder();
        texto.append(historico.isRestrito() ? "SITUAÇÃO: CLIENTE NA LISTA NEGRA\n\n" : "Situação: sem restrições\n\n");
        texto.append("Reservas (").append(historico.getReservas().size()).append(")\n");
        for (Reserva r : historico.getReservas()) {
            texto.append(String.format("  #%d  %s a %s  %s%n", r.getId(), formatar(r.getRetiradaPrevista()),
                    formatar(r.getDevolucaoPrevista()), r.getStatus()));
        }
        texto.append("\nLocações (").append(historico.getLocacoes().size()).append(")\n");
        for (Locacao l : historico.getLocacoes()) {
            texto.append(String.format("  #%d  %s a %s  %s%n", l.getId(), formatar(l.getRetiradaPrevista()),
                    formatar(l.getDevolucaoReal() != null ? l.getDevolucaoReal() : l.getDevolucaoPrevista()), l.getStatus()));
        }
        texto.append("\nOcorrências (").append(historico.getOcorrencias().size()).append(")\n");
        for (OcorrenciaCliente o : historico.getOcorrencias()) {
            texto.append(String.format("  %s  %s: %s%n", formatar(o.getDataHora()), o.getTipo(), o.getDescricao()));
        }
        texto.append("\nLista negra (").append(historico.getListaNegra().size()).append(")\n");
        for (ListaNegra item : historico.getListaNegra()) {
            texto.append(String.format("  %s a %s: %s%n", formatar(item.getDataInclusao()),
                    item.getDataRemocao() == null ? "atual" : formatar(item.getDataRemocao()), item.getMotivo()));
        }
        return texto.toString();
    }
}
