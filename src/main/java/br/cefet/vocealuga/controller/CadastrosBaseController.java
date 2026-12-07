package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.CadastrosModel;
import br.cefet.vocealuga.model.Modelos;
import br.cefet.vocealuga.model.dto.admin.Filial;
import br.cefet.vocealuga.model.dto.admin.FilialGrupoCota;
import br.cefet.vocealuga.model.dto.admin.Funcionario;
import br.cefet.vocealuga.model.dto.admin.ParametroSistema;
import br.cefet.vocealuga.model.dto.enums.PapelFuncionario;
import br.cefet.vocealuga.model.dto.fleet.EstacaoServico;
import br.cefet.vocealuga.model.dto.fleet.GrupoCarro;
import br.cefet.vocealuga.model.dto.fleet.LocadoraExterna;
import br.cefet.vocealuga.model.dto.fleet.ModeloCarro;
import br.cefet.vocealuga.model.observer.Observador;
import br.cefet.vocealuga.model.observer.Observavel;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * Controlador da visão de cadastros de apoio, exclusiva do gerente:
 * filiais, funcionários, grupos, modelos, cotas, estações de serviço,
 * locadoras externas e parâmetros do sistema.
 */
public class CadastrosBaseController extends ControladorTela implements Observador {

    /** Model dos cadastros de apoio, observado por esta visão. */
    private final CadastrosModel model;

    /** Nome de cada filial pelo identificador, usado nas tabelas. */
    private final Map<Long, String> nomesFiliais = new HashMap<>();
    /** Código de cada grupo pelo identificador, usado nas tabelas. */
    private final Map<Long, String> codigosGrupos = new HashMap<>();

    /** Tabela de filiais. */
    @FXML private TableView<Filial> tabelaFiliais;
    /** Coluna "Nome" de {@link #tabelaFiliais}. */
    @FXML private TableColumn<Filial, String> colunaFilialNome;
    /** Coluna "Cidade" de {@link #tabelaFiliais}. */
    @FXML private TableColumn<Filial, String> colunaFilialCidade;
    /** Coluna "País" de {@link #tabelaFiliais}. */
    @FXML private TableColumn<Filial, String> colunaFilialPais;
    /** Coluna "Ativa" de {@link #tabelaFiliais}. */
    @FXML private TableColumn<Filial, String> colunaFilialAtiva;
    /** Campo de texto "Nome". */
    @FXML private TextField campoFilialNome;
    /** Campo de texto "Cidade". */
    @FXML private TextField campoFilialCidade;
    /** Campo de texto "País". */
    @FXML private TextField campoFilialPais;
    /** Caixa de seleção "Ativa". */
    @FXML private CheckBox campoFilialAtiva;

    /** Tabela de funcionários. */
    @FXML private TableView<Funcionario> tabelaFuncionarios;
    /** Coluna "Nome" de {@link #tabelaFuncionarios}. */
    @FXML private TableColumn<Funcionario, String> colunaFuncionarioNome;
    /** Coluna "Login" de {@link #tabelaFuncionarios}. */
    @FXML private TableColumn<Funcionario, String> colunaFuncionarioLogin;
    /** Coluna "Papel" de {@link #tabelaFuncionarios}. */
    @FXML private TableColumn<Funcionario, String> colunaFuncionarioPapel;
    /** Coluna "Filial" de {@link #tabelaFuncionarios}. */
    @FXML private TableColumn<Funcionario, String> colunaFuncionarioFilial;
    /** Coluna "Ativo" de {@link #tabelaFuncionarios}. */
    @FXML private TableColumn<Funcionario, String> colunaFuncionarioAtivo;
    /** Campo de texto "Nome". */
    @FXML private TextField campoFuncionarioNome;
    /** Campo de texto "Login". */
    @FXML private TextField campoFuncionarioLogin;
    /** Campo de senha "Senha". */
    @FXML private PasswordField campoFuncionarioSenha;
    /** Seletor "Papel". */
    @FXML private ComboBox<PapelFuncionario> campoFuncionarioPapel;
    /** Seletor "Filial". */
    @FXML private ComboBox<Filial> campoFuncionarioFilial;
    /** Caixa de seleção "Ativo". */
    @FXML private CheckBox campoFuncionarioAtivo;

    /** Tabela de grupos de carro. */
    @FXML private TableView<GrupoCarro> tabelaGrupos;
    /** Coluna "Código" de {@link #tabelaGrupos}. */
    @FXML private TableColumn<GrupoCarro, String> colunaGrupoCodigo;
    /** Coluna "Ordem" de {@link #tabelaGrupos}. */
    @FXML private TableColumn<GrupoCarro, String> colunaGrupoOrdem;
    /** Coluna "Descrição" de {@link #tabelaGrupos}. */
    @FXML private TableColumn<GrupoCarro, String> colunaGrupoDescricao;
    /** Coluna "Diária" de {@link #tabelaGrupos}. */
    @FXML private TableColumn<GrupoCarro, String> colunaGrupoDiaria;
    /** Coluna "Hora" de {@link #tabelaGrupos}. */
    @FXML private TableColumn<GrupoCarro, String> colunaGrupoHora;
    /** Campo de texto "Código". */
    @FXML private TextField campoGrupoCodigo;
    /** Campo de texto "Ordem upgrade". */
    @FXML private TextField campoGrupoOrdem;
    /** Campo de texto "Descrição". */
    @FXML private TextField campoGrupoDescricao;
    /** Campo de texto "Tarifa diária". */
    @FXML private TextField campoGrupoDiaria;
    /** Campo de texto "Tarifa horária". */
    @FXML private TextField campoGrupoHora;

    /** Tabela de modelos de carro. */
    @FXML private TableView<ModeloCarro> tabelaModelos;
    /** Coluna "Modelo" de {@link #tabelaModelos}. */
    @FXML private TableColumn<ModeloCarro, String> colunaModeloNome;
    /** Coluna "Grupo" de {@link #tabelaModelos}. */
    @FXML private TableColumn<ModeloCarro, String> colunaModeloGrupo;
    /** Coluna "Compra autorizada" de {@link #tabelaModelos}. */
    @FXML private TableColumn<ModeloCarro, String> colunaModeloCompra;
    /** Campo de texto "Nome". */
    @FXML private TextField campoModeloNome;
    /** Seletor "Grupo". */
    @FXML private ComboBox<GrupoCarro> campoModeloGrupo;
    /** Caixa de seleção "Consta da lista de compra autorizada". */
    @FXML private CheckBox campoModeloCompra;

    /** Tabela de cotas de carros por filial e grupo. */
    @FXML private TableView<FilialGrupoCota> tabelaCotas;
    /** Coluna "Filial" de {@link #tabelaCotas}. */
    @FXML private TableColumn<FilialGrupoCota, String> colunaCotaFilial;
    /** Coluna "Grupo" de {@link #tabelaCotas}. */
    @FXML private TableColumn<FilialGrupoCota, String> colunaCotaGrupo;
    /** Coluna "Cota" de {@link #tabelaCotas}. */
    @FXML private TableColumn<FilialGrupoCota, String> colunaCotaValor;
    /** Seletor "Filial". */
    @FXML private ComboBox<Filial> campoCotaFilial;
    /** Seletor "Grupo". */
    @FXML private ComboBox<GrupoCarro> campoCotaGrupo;
    /** Campo de texto "Cota". */
    @FXML private TextField campoCotaValor;

    /** Tabela de estações de serviço. */
    @FXML private TableView<EstacaoServico> tabelaEstacoes;
    /** Coluna "Nome" de {@link #tabelaEstacoes}. */
    @FXML private TableColumn<EstacaoServico, String> colunaEstacaoNome;
    /** Coluna "Ativa" de {@link #tabelaEstacoes}. */
    @FXML private TableColumn<EstacaoServico, String> colunaEstacaoAtiva;
    /** Campo de texto "Nome". */
    @FXML private TextField campoEstacaoNome;
    /** Caixa de seleção "Ativa". */
    @FXML private CheckBox campoEstacaoAtiva;
    /** Lista de filiais atendidas. */
    @FXML private ListView<Filial> listaFiliaisEstacao;
    /** Seletor "Filial". */
    @FXML private ComboBox<Filial> campoEstacaoFilial;

    /** Tabela de filiais atendidas. */
    @FXML private TableView<LocadoraExterna> tabelaLocadoras;
    /** Coluna "Nome" de {@link #tabelaLocadoras}. */
    @FXML private TableColumn<LocadoraExterna, String> colunaLocadoraNome;
    /** Coluna "CNPJ" de {@link #tabelaLocadoras}. */
    @FXML private TableColumn<LocadoraExterna, String> colunaLocadoraCnpj;
    /** Campo de texto "Nome". */
    @FXML private TextField campoLocadoraNome;
    /** Campo de texto "CNPJ". */
    @FXML private TextField campoLocadoraCnpj;

    /** Tabela de parâmetros do sistema. */
    @FXML private TableView<ParametroSistema> tabelaParametros;
    /** Coluna "Parâmetro" de {@link #tabelaParametros}. */
    @FXML private TableColumn<ParametroSistema, String> colunaParametroChave;
    /** Coluna "Valor" de {@link #tabelaParametros}. */
    @FXML private TableColumn<ParametroSistema, String> colunaParametroValor;
    /** Coluna "Finalidade" de {@link #tabelaParametros}. */
    @FXML private TableColumn<ParametroSistema, String> colunaParametroDescricao;
    /** Campo de texto "Novo valor". */
    @FXML private TextField campoParametroValor;

    /** Filial em edição; nula para inclusão. */
    private Filial filialEditada;
    /** Funcionário em edição; nulo para inclusão. */
    private Funcionario funcionarioEditado;
    /** Grupo em edição; nulo para inclusão. */
    private GrupoCarro grupoEditado;
    /** Modelo em edição; nulo para inclusão. */
    private ModeloCarro modeloEditado;
    /** Estação em edição; nula para inclusão. */
    private EstacaoServico estacaoEditada;
    /** Locadora em edição; nula para inclusão. */
    private LocadoraExterna locadoraEditada;

    /**
     * Cria o controlador com os Models e o seletor de visões informados.
     *
     * @param modelos   Models da aplicação
     * @param navegador seletor de visões
     */
    public CadastrosBaseController(Modelos modelos, Navegador navegador) {
        this.model = modelos.getCadastros();
    }

    /**
     * Configura tabelas e formulários, registra a visão no Model e carrega os cadastros.
     */
    @FXML
    private void initialize() {
        coluna(this.colunaFilialNome, Filial::getNome);
        coluna(this.colunaFilialCidade, Filial::getCidade);
        coluna(this.colunaFilialPais, Filial::getPais);
        coluna(this.colunaFilialAtiva, f -> simNao(f.getAtiva()));
        coluna(this.colunaFuncionarioNome, Funcionario::getNome);
        coluna(this.colunaFuncionarioLogin, Funcionario::getLogin);
        coluna(this.colunaFuncionarioPapel, f -> f.getPapel().name());
        coluna(this.colunaFuncionarioFilial, f -> this.nomesFiliais.getOrDefault(f.getFilialId(), ""));
        coluna(this.colunaFuncionarioAtivo, f -> simNao(f.getAtivo()));
        coluna(this.colunaGrupoCodigo, GrupoCarro::getCodigo);
        coluna(this.colunaGrupoOrdem, g -> String.valueOf(g.getOrdemUpgrade()));
        coluna(this.colunaGrupoDescricao, g -> g.getDescricao() == null ? "" : g.getDescricao());
        coluna(this.colunaGrupoDiaria, g -> moeda(g.getTarifaDiaria()));
        coluna(this.colunaGrupoHora, g -> moeda(g.getTarifaHora()));
        coluna(this.colunaModeloNome, ModeloCarro::getNome);
        coluna(this.colunaModeloGrupo, m -> this.codigosGrupos.getOrDefault(m.getGrupoCarroId(), ""));
        coluna(this.colunaModeloCompra, m -> simNao(m.getCompraAutorizada()));
        coluna(this.colunaCotaFilial, c -> this.nomesFiliais.getOrDefault(c.getFilialId(), ""));
        coluna(this.colunaCotaGrupo, c -> this.codigosGrupos.getOrDefault(c.getGrupoCarroId(), ""));
        coluna(this.colunaCotaValor, c -> String.valueOf(c.getCota()));
        coluna(this.colunaEstacaoNome, EstacaoServico::getNome);
        coluna(this.colunaEstacaoAtiva, e -> simNao(e.getAtiva()));
        coluna(this.colunaLocadoraNome, LocadoraExterna::getNome);
        coluna(this.colunaLocadoraCnpj, l -> l.getCnpj() == null ? "" : l.getCnpj());
        coluna(this.colunaParametroChave, ParametroSistema::getChave);
        coluna(this.colunaParametroValor, ParametroSistema::getValor);
        coluna(this.colunaParametroDescricao, ParametroSistema::getDescricao);
        this.campoFuncionarioPapel.setItems(FXCollections.observableArrayList(PapelFuncionario.values()));

        this.tabelaFiliais.getSelectionModel().selectedItemProperty().addListener((obs, antes, f) -> this.editarFilial(f));
        this.tabelaFuncionarios.getSelectionModel().selectedItemProperty().addListener((obs, antes, f) -> this.editarFuncionario(f));
        this.tabelaGrupos.getSelectionModel().selectedItemProperty().addListener((obs, antes, g) -> this.editarGrupo(g));
        this.tabelaModelos.getSelectionModel().selectedItemProperty().addListener((obs, antes, m) -> this.editarModelo(m));
        this.tabelaCotas.getSelectionModel().selectedItemProperty().addListener((obs, antes, c) -> this.editarCota(c));
        this.tabelaEstacoes.getSelectionModel().selectedItemProperty().addListener((obs, antes, e) -> this.editarEstacao(e));
        this.tabelaLocadoras.getSelectionModel().selectedItemProperty().addListener((obs, antes, l) -> this.editarLocadora(l));
        this.tabelaParametros.getSelectionModel().selectedItemProperty().addListener((obs, antes, p) ->
                this.campoParametroValor.setText(p == null ? "" : p.getValor()));
        this.model.adicionarObservador(this);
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
     * Recarrega todas as tabelas e listas quando algum cadastro muda.
     *
     * @param origem Model que notificou a mudança
     */
    @Override
    public void atualizar(Observavel origem) {
        Long estacaoId = this.estacaoEditada == null ? null : this.estacaoEditada.getId();
        this.executar(() -> {
            List<Filial> filiais = this.model.listarFiliais();
            List<GrupoCarro> grupos = this.model.listarGrupos();
            this.nomesFiliais.clear();
            filiais.forEach(f -> this.nomesFiliais.put(f.getId(), f.getNome()));
            this.codigosGrupos.clear();
            grupos.forEach(g -> this.codigosGrupos.put(g.getId(), g.getCodigo()));
            this.tabelaFiliais.setItems(FXCollections.observableArrayList(filiais));
            this.tabelaFuncionarios.setItems(FXCollections.observableArrayList(this.model.listarFuncionarios()));
            this.tabelaGrupos.setItems(FXCollections.observableArrayList(grupos));
            this.tabelaModelos.setItems(FXCollections.observableArrayList(this.model.listarModelos()));
            this.tabelaCotas.setItems(FXCollections.observableArrayList(this.model.listarCotas()));
            this.tabelaEstacoes.setItems(FXCollections.observableArrayList(this.model.listarEstacoes()));
            this.tabelaLocadoras.setItems(FXCollections.observableArrayList(this.model.listarLocadoras()));
            this.tabelaParametros.setItems(FXCollections.observableArrayList(this.model.listarParametros()));
            this.campoFuncionarioFilial.setItems(FXCollections.observableArrayList(filiais));
            this.campoCotaFilial.setItems(FXCollections.observableArrayList(filiais));
            this.campoEstacaoFilial.setItems(FXCollections.observableArrayList(filiais));
            this.campoModeloGrupo.setItems(FXCollections.observableArrayList(grupos));
            this.campoCotaGrupo.setItems(FXCollections.observableArrayList(grupos));
            this.tabelaEstacoes.getItems().stream()
                    .filter(e -> Objects.equals(e.getId(), estacaoId))
                    .findFirst()
                    .ifPresent(e -> this.tabelaEstacoes.getSelectionModel().select(e));
        });
    }

    /**
     * Limpa o formulário para incluir uma nova filial.
     */
    @FXML
    private void novaFilial() {
        this.tabelaFiliais.getSelectionModel().clearSelection();
        this.editarFilial(null);
    }

    /**
     * Grava a filial do formulário.
     */
    @FXML
    private void salvarFilial() {
        Filial filial = this.filialEditada == null ? new Filial() : this.filialEditada;
        filial.setNome(this.campoFilialNome.getText());
        filial.setCidade(this.campoFilialCidade.getText());
        filial.setPais(this.campoFilialPais.getText());
        filial.setAtiva(this.campoFilialAtiva.isSelected());
        if (this.executar(() -> this.model.salvarFilial(filial))) {
            this.informar("Filial gravada.");
            this.novaFilial();
        }
    }

    /**
     * Exclui a filial selecionada, se não tiver dependências.
     */
    @FXML
    private void excluirFilial() {
        if (this.filialEditada != null && this.confirmar("Excluir a filial " + this.filialEditada.getNome() + "?")) {
            this.executar(() -> this.model.excluirFilial(this.filialEditada.getId()));
        }
    }

    /**
     * Limpa o formulário para incluir um novo funcionário.
     */
    @FXML
    private void novoFuncionario() {
        this.tabelaFuncionarios.getSelectionModel().clearSelection();
        this.editarFuncionario(null);
    }

    /**
     * Grava o funcionário do formulário; senha em branco mantém a atual na edição.
     */
    @FXML
    private void salvarFuncionario() {
        Funcionario funcionario = this.funcionarioEditado == null ? new Funcionario() : this.funcionarioEditado;
        funcionario.setNome(this.campoFuncionarioNome.getText());
        funcionario.setLogin(this.campoFuncionarioLogin.getText());
        funcionario.setPapel(this.campoFuncionarioPapel.getValue());
        funcionario.setFilialId(this.campoFuncionarioFilial.getValue() == null ? null : this.campoFuncionarioFilial.getValue().getId());
        funcionario.setAtivo(this.campoFuncionarioAtivo.isSelected());
        if (this.executar(() -> this.model.salvarFuncionario(funcionario, this.campoFuncionarioSenha.getText()))) {
            this.informar("Funcionário gravado.");
            this.novoFuncionario();
        }
    }

    /**
     * Exclui o funcionário selecionado, se não tiver registros associados.
     */
    @FXML
    private void excluirFuncionario() {
        if (this.funcionarioEditado != null && this.confirmar("Excluir o funcionário " + this.funcionarioEditado.getNome() + "?")) {
            this.executar(() -> this.model.excluirFuncionario(this.funcionarioEditado.getId()));
        }
    }

    /**
     * Limpa o formulário para incluir um novo grupo.
     */
    @FXML
    private void novoGrupo() {
        this.tabelaGrupos.getSelectionModel().clearSelection();
        this.editarGrupo(null);
    }

    /**
     * Grava o grupo de carro do formulário.
     */
    @FXML
    private void salvarGrupo() {
        GrupoCarro grupo = this.grupoEditado == null ? new GrupoCarro() : this.grupoEditado;
        if (this.executar(() -> {
            grupo.setCodigo(this.campoGrupoCodigo.getText());
            grupo.setOrdemUpgrade(this.lerInteiro(this.campoGrupoOrdem, "ordem de upgrade"));
            grupo.setDescricao(this.campoGrupoDescricao.getText());
            grupo.setTarifaDiaria(this.lerValor(this.campoGrupoDiaria, "tarifa diária"));
            grupo.setTarifaHora(this.lerValor(this.campoGrupoHora, "tarifa horária"));
            this.model.salvarGrupo(grupo);
        })) {
            this.informar("Grupo gravado.");
            this.novoGrupo();
        }
    }

    /**
     * Exclui o grupo selecionado, se não tiver dependências.
     */
    @FXML
    private void excluirGrupo() {
        if (this.grupoEditado != null && this.confirmar("Excluir o grupo " + this.grupoEditado.getCodigo() + "?")) {
            this.executar(() -> this.model.excluirGrupo(this.grupoEditado.getId()));
        }
    }

    /**
     * Limpa o formulário para incluir um novo modelo.
     */
    @FXML
    private void novoModelo() {
        this.tabelaModelos.getSelectionModel().clearSelection();
        this.editarModelo(null);
    }

    /**
     * Grava o modelo de carro do formulário.
     */
    @FXML
    private void salvarModelo() {
        ModeloCarro modelo = this.modeloEditado == null ? new ModeloCarro() : this.modeloEditado;
        modelo.setNome(this.campoModeloNome.getText());
        modelo.setGrupoCarroId(this.campoModeloGrupo.getValue() == null ? null : this.campoModeloGrupo.getValue().getId());
        modelo.setCompraAutorizada(this.campoModeloCompra.isSelected());
        if (this.executar(() -> this.model.salvarModelo(modelo))) {
            this.informar("Modelo gravado.");
            this.novoModelo();
        }
    }

    /**
     * Exclui o modelo selecionado, se não tiver dependências.
     */
    @FXML
    private void excluirModelo() {
        if (this.modeloEditado != null && this.confirmar("Excluir o modelo " + this.modeloEditado.getNome() + "?")) {
            this.executar(() -> this.model.excluirModelo(this.modeloEditado.getId()));
        }
    }

    /**
     * Grava a cota da filial e do grupo escolhidos.
     */
    @FXML
    private void salvarCota() {
        Filial filial = this.campoCotaFilial.getValue();
        GrupoCarro grupo = this.campoCotaGrupo.getValue();
        if (this.executar(() -> this.model.salvarCota(filial == null ? null : filial.getId(), grupo == null ? null : grupo.getId(),
                this.lerInteiro(this.campoCotaValor, "cota")))) {
            this.informar("Cota gravada.");
        }
    }

    /**
     * Exclui a cota da filial e do grupo escolhidos.
     */
    @FXML
    private void excluirCota() {
        Filial filial = this.campoCotaFilial.getValue();
        GrupoCarro grupo = this.campoCotaGrupo.getValue();
        if (filial != null && grupo != null && this.confirmar("Excluir a cota do grupo " + grupo.getCodigo() + " em " + filial.getNome() + "?")) {
            this.executar(() -> this.model.excluirCota(filial.getId(), grupo.getId()));
        }
    }

    /**
     * Limpa o formulário para incluir uma nova estação.
     */
    @FXML
    private void novaEstacao() {
        this.tabelaEstacoes.getSelectionModel().clearSelection();
        this.editarEstacao(null);
    }

    /**
     * Grava a estação de serviço do formulário.
     */
    @FXML
    private void salvarEstacao() {
        EstacaoServico estacao = this.estacaoEditada == null ? new EstacaoServico() : this.estacaoEditada;
        estacao.setNome(this.campoEstacaoNome.getText());
        estacao.setAtiva(this.campoEstacaoAtiva.isSelected());
        if (this.executar(() -> this.model.salvarEstacao(estacao))) {
            this.informar("Estação gravada.");
        }
    }

    /**
     * Exclui a estação selecionada, se não tiver dependências.
     */
    @FXML
    private void excluirEstacao() {
        if (this.estacaoEditada != null && this.confirmar("Excluir a estação " + this.estacaoEditada.getNome() + "?")) {
            this.executar(() -> this.model.excluirEstacao(this.estacaoEditada.getId()));
        }
    }

    /**
     * Associa a filial escolhida à estação selecionada.
     */
    @FXML
    private void vincularFilial() {
        if (this.estacaoEditada == null || this.estacaoEditada.getId() == null || this.campoEstacaoFilial.getValue() == null) {
            this.avisar("Selecione a estação e a filial.");
            return;
        }
        this.executar(() -> this.model.vincularFilialAEstacao(this.estacaoEditada.getId(), this.campoEstacaoFilial.getValue().getId()));
    }

    /**
     * Remove a associação entre a estação selecionada e a filial marcada na lista.
     */
    @FXML
    private void desvincularFilial() {
        Filial filial = this.listaFiliaisEstacao.getSelectionModel().getSelectedItem();
        if (this.estacaoEditada == null || filial == null) {
            this.avisar("Selecione a filial atendida na lista.");
            return;
        }
        this.executar(() -> this.model.desvincularFilialDaEstacao(this.estacaoEditada.getId(), filial.getId()));
    }

    /**
     * Limpa o formulário para incluir uma nova locadora.
     */
    @FXML
    private void novaLocadora() {
        this.tabelaLocadoras.getSelectionModel().clearSelection();
        this.editarLocadora(null);
    }

    /**
     * Grava a locadora externa do formulário.
     */
    @FXML
    private void salvarLocadora() {
        LocadoraExterna locadora = this.locadoraEditada == null ? new LocadoraExterna() : this.locadoraEditada;
        locadora.setNome(this.campoLocadoraNome.getText());
        locadora.setCnpj(this.campoLocadoraCnpj.getText());
        if (this.executar(() -> this.model.salvarLocadora(locadora))) {
            this.informar("Locadora gravada.");
            this.novaLocadora();
        }
    }

    /**
     * Exclui a locadora selecionada, se não tiver dependências.
     */
    @FXML
    private void excluirLocadora() {
        if (this.locadoraEditada != null && this.confirmar("Excluir a locadora " + this.locadoraEditada.getNome() + "?")) {
            this.executar(() -> this.model.excluirLocadora(this.locadoraEditada.getId()));
        }
    }

    /**
     * Altera o valor do parâmetro selecionado.
     */
    @FXML
    private void alterarParametro() {
        ParametroSistema parametro = this.tabelaParametros.getSelectionModel().getSelectedItem();
        if (parametro == null) {
            this.avisar("Selecione o parâmetro.");
            return;
        }
        if (this.executar(() -> this.model.alterarParametro(parametro.getChave(), this.campoParametroValor.getText()))) {
            this.informar("Parâmetro " + parametro.getChave() + " alterado.");
        }
    }

    /**
     * Carrega a filial no formulário, ou o limpa quando não há filial.
     *
     * @param filial filial a editar; nula limpa o formulário
     */
    private void editarFilial(Filial filial) {
        this.filialEditada = filial;
        this.campoFilialNome.setText(filial == null ? "" : filial.getNome());
        this.campoFilialCidade.setText(filial == null ? "" : filial.getCidade());
        this.campoFilialPais.setText(filial == null ? "Brasil" : filial.getPais());
        this.campoFilialAtiva.setSelected(filial == null || Boolean.TRUE.equals(filial.getAtiva()));
    }

    /**
     * Carrega o funcionário no formulário, ou o limpa quando não há funcionário.
     *
     * @param funcionario funcionário a editar; nulo limpa o formulário
     */
    private void editarFuncionario(Funcionario funcionario) {
        this.funcionarioEditado = funcionario;
        this.campoFuncionarioNome.setText(funcionario == null ? "" : funcionario.getNome());
        this.campoFuncionarioLogin.setText(funcionario == null ? "" : funcionario.getLogin());
        this.campoFuncionarioSenha.clear();
        this.campoFuncionarioPapel.setValue(funcionario == null ? PapelFuncionario.AGENTE : funcionario.getPapel());
        this.campoFuncionarioFilial.setValue(funcionario == null ? null : this.campoFuncionarioFilial.getItems().stream()
                .filter(f -> Objects.equals(f.getId(), funcionario.getFilialId())).findFirst().orElse(null));
        this.campoFuncionarioAtivo.setSelected(funcionario == null || Boolean.TRUE.equals(funcionario.getAtivo()));
    }

    /**
     * Carrega o grupo no formulário, ou o limpa quando não há grupo.
     *
     * @param grupo grupo a editar; nulo limpa o formulário
     */
    private void editarGrupo(GrupoCarro grupo) {
        this.grupoEditado = grupo;
        this.campoGrupoCodigo.setText(grupo == null ? "" : grupo.getCodigo());
        this.campoGrupoOrdem.setText(grupo == null ? "" : String.valueOf(grupo.getOrdemUpgrade()));
        this.campoGrupoDescricao.setText(grupo == null || grupo.getDescricao() == null ? "" : grupo.getDescricao());
        this.campoGrupoDiaria.setText(grupo == null ? "" : grupo.getTarifaDiaria().toPlainString());
        this.campoGrupoHora.setText(grupo == null ? "" : grupo.getTarifaHora().toPlainString());
    }

    /**
     * Carrega o modelo no formulário, ou o limpa quando não há modelo.
     *
     * @param modelo modelo a editar; nulo limpa o formulário
     */
    private void editarModelo(ModeloCarro modelo) {
        this.modeloEditado = modelo;
        this.campoModeloNome.setText(modelo == null ? "" : modelo.getNome());
        this.campoModeloGrupo.setValue(modelo == null ? null : this.campoModeloGrupo.getItems().stream()
                .filter(g -> Objects.equals(g.getId(), modelo.getGrupoCarroId())).findFirst().orElse(null));
        this.campoModeloCompra.setSelected(modelo != null && Boolean.TRUE.equals(modelo.getCompraAutorizada()));
    }

    /**
     * Carrega a cota no formulário, ou o mantém quando não há cota.
     *
     * @param cota cota a editar; nula mantém o formulário
     */
    private void editarCota(FilialGrupoCota cota) {
        if (cota == null) {
            return;
        }
        this.campoCotaFilial.setValue(this.campoCotaFilial.getItems().stream()
                .filter(f -> Objects.equals(f.getId(), cota.getFilialId())).findFirst().orElse(null));
        this.campoCotaGrupo.setValue(this.campoCotaGrupo.getItems().stream()
                .filter(g -> Objects.equals(g.getId(), cota.getGrupoCarroId())).findFirst().orElse(null));
        this.campoCotaValor.setText(String.valueOf(cota.getCota()));
    }

    /**
     * Carrega a estação no formulário, ou o limpa quando não há estação.
     *
     * @param estacao estação a editar; nula limpa o formulário
     */
    private void editarEstacao(EstacaoServico estacao) {
        this.estacaoEditada = estacao;
        this.campoEstacaoNome.setText(estacao == null ? "" : estacao.getNome());
        this.campoEstacaoAtiva.setSelected(estacao == null || Boolean.TRUE.equals(estacao.getAtiva()));
        this.executar(this::carregarFiliaisDaEstacao);
    }

    /**
     * Exibe as filiais atendidas pela estação em edição.
     */
    private void carregarFiliaisDaEstacao() {
        this.listaFiliaisEstacao.setItems(FXCollections.observableArrayList(
                this.estacaoEditada == null || this.estacaoEditada.getId() == null ? List.of() : this.model.listarFiliaisDaEstacao(this.estacaoEditada.getId())));
    }

    /**
     * Carrega a locadora no formulário, ou o limpa quando não há locadora.
     *
     * @param locadora locadora a editar; nula limpa o formulário
     */
    private void editarLocadora(LocadoraExterna locadora) {
        this.locadoraEditada = locadora;
        this.campoLocadoraNome.setText(locadora == null ? "" : locadora.getNome());
        this.campoLocadoraCnpj.setText(locadora == null || locadora.getCnpj() == null ? "" : locadora.getCnpj());
    }

    /**
     * Converte o indicador lógico em texto.
     *
     * @param valor indicador lógico
     * @return "Sim" ou "Não"
     */
    private static String simNao(Boolean valor) {
        return Boolean.TRUE.equals(valor) ? "Sim" : "Não";
    }
}
