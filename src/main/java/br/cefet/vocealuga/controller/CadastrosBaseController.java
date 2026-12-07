package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.CadastrosModel;
import br.cefet.vocealuga.model.Modelos;
import br.cefet.vocealuga.model.entity.EstacaoServico;
import br.cefet.vocealuga.model.entity.Filial;
import br.cefet.vocealuga.model.entity.FilialGrupoCota;
import br.cefet.vocealuga.model.entity.Funcionario;
import br.cefet.vocealuga.model.entity.GrupoCarro;
import br.cefet.vocealuga.model.entity.LocadoraExterna;
import br.cefet.vocealuga.model.entity.ModeloCarro;
import br.cefet.vocealuga.model.entity.ParametroSistema;
import br.cefet.vocealuga.model.entity.enums.PapelFuncionario;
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
 * Controlador da visão de cadastros de apoio, exclusiva do gerente (RNF02):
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

    @FXML private TableView<Filial> tabelaFiliais;
    @FXML private TableColumn<Filial, String> colunaFilialNome;
    @FXML private TableColumn<Filial, String> colunaFilialCidade;
    @FXML private TableColumn<Filial, String> colunaFilialPais;
    @FXML private TableColumn<Filial, String> colunaFilialAtiva;
    @FXML private TextField campoFilialNome;
    @FXML private TextField campoFilialCidade;
    @FXML private TextField campoFilialPais;
    @FXML private CheckBox campoFilialAtiva;

    @FXML private TableView<Funcionario> tabelaFuncionarios;
    @FXML private TableColumn<Funcionario, String> colunaFuncionarioNome;
    @FXML private TableColumn<Funcionario, String> colunaFuncionarioLogin;
    @FXML private TableColumn<Funcionario, String> colunaFuncionarioPapel;
    @FXML private TableColumn<Funcionario, String> colunaFuncionarioFilial;
    @FXML private TableColumn<Funcionario, String> colunaFuncionarioAtivo;
    @FXML private TextField campoFuncionarioNome;
    @FXML private TextField campoFuncionarioLogin;
    @FXML private PasswordField campoFuncionarioSenha;
    @FXML private ComboBox<PapelFuncionario> campoFuncionarioPapel;
    @FXML private ComboBox<Filial> campoFuncionarioFilial;
    @FXML private CheckBox campoFuncionarioAtivo;

    @FXML private TableView<GrupoCarro> tabelaGrupos;
    @FXML private TableColumn<GrupoCarro, String> colunaGrupoCodigo;
    @FXML private TableColumn<GrupoCarro, String> colunaGrupoOrdem;
    @FXML private TableColumn<GrupoCarro, String> colunaGrupoDescricao;
    @FXML private TableColumn<GrupoCarro, String> colunaGrupoDiaria;
    @FXML private TableColumn<GrupoCarro, String> colunaGrupoHora;
    @FXML private TextField campoGrupoCodigo;
    @FXML private TextField campoGrupoOrdem;
    @FXML private TextField campoGrupoDescricao;
    @FXML private TextField campoGrupoDiaria;
    @FXML private TextField campoGrupoHora;

    @FXML private TableView<ModeloCarro> tabelaModelos;
    @FXML private TableColumn<ModeloCarro, String> colunaModeloNome;
    @FXML private TableColumn<ModeloCarro, String> colunaModeloGrupo;
    @FXML private TableColumn<ModeloCarro, String> colunaModeloCompra;
    @FXML private TextField campoModeloNome;
    @FXML private ComboBox<GrupoCarro> campoModeloGrupo;
    @FXML private CheckBox campoModeloCompra;

    @FXML private TableView<FilialGrupoCota> tabelaCotas;
    @FXML private TableColumn<FilialGrupoCota, String> colunaCotaFilial;
    @FXML private TableColumn<FilialGrupoCota, String> colunaCotaGrupo;
    @FXML private TableColumn<FilialGrupoCota, String> colunaCotaValor;
    @FXML private ComboBox<Filial> campoCotaFilial;
    @FXML private ComboBox<GrupoCarro> campoCotaGrupo;
    @FXML private TextField campoCotaValor;

    @FXML private TableView<EstacaoServico> tabelaEstacoes;
    @FXML private TableColumn<EstacaoServico, String> colunaEstacaoNome;
    @FXML private TableColumn<EstacaoServico, String> colunaEstacaoAtiva;
    @FXML private TextField campoEstacaoNome;
    @FXML private CheckBox campoEstacaoAtiva;
    @FXML private ListView<Filial> listaFiliaisEstacao;
    @FXML private ComboBox<Filial> campoEstacaoFilial;

    @FXML private TableView<LocadoraExterna> tabelaLocadoras;
    @FXML private TableColumn<LocadoraExterna, String> colunaLocadoraNome;
    @FXML private TableColumn<LocadoraExterna, String> colunaLocadoraCnpj;
    @FXML private TextField campoLocadoraNome;
    @FXML private TextField campoLocadoraCnpj;

    @FXML private TableView<ParametroSistema> tabelaParametros;
    @FXML private TableColumn<ParametroSistema, String> colunaParametroChave;
    @FXML private TableColumn<ParametroSistema, String> colunaParametroValor;
    @FXML private TableColumn<ParametroSistema, String> colunaParametroDescricao;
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
        coluna(colunaFilialNome, Filial::getNome);
        coluna(colunaFilialCidade, Filial::getCidade);
        coluna(colunaFilialPais, Filial::getPais);
        coluna(colunaFilialAtiva, f -> simNao(f.getAtiva()));
        coluna(colunaFuncionarioNome, Funcionario::getNome);
        coluna(colunaFuncionarioLogin, Funcionario::getLogin);
        coluna(colunaFuncionarioPapel, f -> f.getPapel().name());
        coluna(colunaFuncionarioFilial, f -> nomesFiliais.getOrDefault(f.getFilialId(), ""));
        coluna(colunaFuncionarioAtivo, f -> simNao(f.getAtivo()));
        coluna(colunaGrupoCodigo, GrupoCarro::getCodigo);
        coluna(colunaGrupoOrdem, g -> String.valueOf(g.getOrdemUpgrade()));
        coluna(colunaGrupoDescricao, g -> g.getDescricao() == null ? "" : g.getDescricao());
        coluna(colunaGrupoDiaria, g -> moeda(g.getTarifaDiaria()));
        coluna(colunaGrupoHora, g -> moeda(g.getTarifaHora()));
        coluna(colunaModeloNome, ModeloCarro::getNome);
        coluna(colunaModeloGrupo, m -> codigosGrupos.getOrDefault(m.getGrupoCarroId(), ""));
        coluna(colunaModeloCompra, m -> simNao(m.getCompraAutorizada()));
        coluna(colunaCotaFilial, c -> nomesFiliais.getOrDefault(c.getFilialId(), ""));
        coluna(colunaCotaGrupo, c -> codigosGrupos.getOrDefault(c.getGrupoCarroId(), ""));
        coluna(colunaCotaValor, c -> String.valueOf(c.getCota()));
        coluna(colunaEstacaoNome, EstacaoServico::getNome);
        coluna(colunaEstacaoAtiva, e -> simNao(e.getAtiva()));
        coluna(colunaLocadoraNome, LocadoraExterna::getNome);
        coluna(colunaLocadoraCnpj, l -> l.getCnpj() == null ? "" : l.getCnpj());
        coluna(colunaParametroChave, ParametroSistema::getChave);
        coluna(colunaParametroValor, ParametroSistema::getValor);
        coluna(colunaParametroDescricao, ParametroSistema::getDescricao);
        campoFuncionarioPapel.setItems(FXCollections.observableArrayList(PapelFuncionario.values()));

        tabelaFiliais.getSelectionModel().selectedItemProperty().addListener((obs, antes, f) -> editarFilial(f));
        tabelaFuncionarios.getSelectionModel().selectedItemProperty().addListener((obs, antes, f) -> editarFuncionario(f));
        tabelaGrupos.getSelectionModel().selectedItemProperty().addListener((obs, antes, g) -> editarGrupo(g));
        tabelaModelos.getSelectionModel().selectedItemProperty().addListener((obs, antes, m) -> editarModelo(m));
        tabelaCotas.getSelectionModel().selectedItemProperty().addListener((obs, antes, c) -> editarCota(c));
        tabelaEstacoes.getSelectionModel().selectedItemProperty().addListener((obs, antes, e) -> editarEstacao(e));
        tabelaLocadoras.getSelectionModel().selectedItemProperty().addListener((obs, antes, l) -> editarLocadora(l));
        tabelaParametros.getSelectionModel().selectedItemProperty().addListener((obs, antes, p) ->
                campoParametroValor.setText(p == null ? "" : p.getValor()));
        model.adicionarObservador(this);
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
     * Recarrega todas as tabelas e listas quando algum cadastro muda.
     *
     * @param origem Model que notificou a mudança
     */
    @Override
    public void atualizar(Observavel origem) {
        Long estacaoId = estacaoEditada == null ? null : estacaoEditada.getId();
        executar(() -> {
            List<Filial> filiais = model.listarFiliais();
            List<GrupoCarro> grupos = model.listarGrupos();
            nomesFiliais.clear();
            filiais.forEach(f -> nomesFiliais.put(f.getId(), f.getNome()));
            codigosGrupos.clear();
            grupos.forEach(g -> codigosGrupos.put(g.getId(), g.getCodigo()));
            tabelaFiliais.setItems(FXCollections.observableArrayList(filiais));
            tabelaFuncionarios.setItems(FXCollections.observableArrayList(model.listarFuncionarios()));
            tabelaGrupos.setItems(FXCollections.observableArrayList(grupos));
            tabelaModelos.setItems(FXCollections.observableArrayList(model.listarModelos()));
            tabelaCotas.setItems(FXCollections.observableArrayList(model.listarCotas()));
            tabelaEstacoes.setItems(FXCollections.observableArrayList(model.listarEstacoes()));
            tabelaLocadoras.setItems(FXCollections.observableArrayList(model.listarLocadoras()));
            tabelaParametros.setItems(FXCollections.observableArrayList(model.listarParametros()));
            campoFuncionarioFilial.setItems(FXCollections.observableArrayList(filiais));
            campoCotaFilial.setItems(FXCollections.observableArrayList(filiais));
            campoEstacaoFilial.setItems(FXCollections.observableArrayList(filiais));
            campoModeloGrupo.setItems(FXCollections.observableArrayList(grupos));
            campoCotaGrupo.setItems(FXCollections.observableArrayList(grupos));
            tabelaEstacoes.getItems().stream()
                    .filter(e -> Objects.equals(e.getId(), estacaoId))
                    .findFirst()
                    .ifPresent(e -> tabelaEstacoes.getSelectionModel().select(e));
        });
    }

    /**
     * Limpa o formulário para incluir uma nova filial.
     */
    @FXML
    private void novaFilial() {
        tabelaFiliais.getSelectionModel().clearSelection();
        editarFilial(null);
    }

    /**
     * Grava a filial do formulário.
     */
    @FXML
    private void salvarFilial() {
        Filial filial = filialEditada == null ? new Filial() : filialEditada;
        filial.setNome(campoFilialNome.getText());
        filial.setCidade(campoFilialCidade.getText());
        filial.setPais(campoFilialPais.getText());
        filial.setAtiva(campoFilialAtiva.isSelected());
        if (executar(() -> model.salvarFilial(filial))) {
            informar("Filial gravada.");
            novaFilial();
        }
    }

    /**
     * Exclui a filial selecionada, se não tiver dependências.
     */
    @FXML
    private void excluirFilial() {
        if (filialEditada != null && confirmar("Excluir a filial " + filialEditada.getNome() + "?")) {
            executar(() -> model.excluirFilial(filialEditada.getId()));
        }
    }

    /**
     * Limpa o formulário para incluir um novo funcionário.
     */
    @FXML
    private void novoFuncionario() {
        tabelaFuncionarios.getSelectionModel().clearSelection();
        editarFuncionario(null);
    }

    /**
     * Grava o funcionário do formulário; senha em branco mantém a atual na edição.
     */
    @FXML
    private void salvarFuncionario() {
        Funcionario funcionario = funcionarioEditado == null ? new Funcionario() : funcionarioEditado;
        funcionario.setNome(campoFuncionarioNome.getText());
        funcionario.setLogin(campoFuncionarioLogin.getText());
        funcionario.setPapel(campoFuncionarioPapel.getValue());
        funcionario.setFilialId(campoFuncionarioFilial.getValue() == null ? null : campoFuncionarioFilial.getValue().getId());
        funcionario.setAtivo(campoFuncionarioAtivo.isSelected());
        if (executar(() -> model.salvarFuncionario(funcionario, campoFuncionarioSenha.getText()))) {
            informar("Funcionário gravado.");
            novoFuncionario();
        }
    }

    /**
     * Exclui o funcionário selecionado, se não tiver registros associados.
     */
    @FXML
    private void excluirFuncionario() {
        if (funcionarioEditado != null && confirmar("Excluir o funcionário " + funcionarioEditado.getNome() + "?")) {
            executar(() -> model.excluirFuncionario(funcionarioEditado.getId()));
        }
    }

    /**
     * Limpa o formulário para incluir um novo grupo.
     */
    @FXML
    private void novoGrupo() {
        tabelaGrupos.getSelectionModel().clearSelection();
        editarGrupo(null);
    }

    /**
     * Grava o grupo de carro do formulário.
     */
    @FXML
    private void salvarGrupo() {
        GrupoCarro grupo = grupoEditado == null ? new GrupoCarro() : grupoEditado;
        if (executar(() -> {
            grupo.setCodigo(campoGrupoCodigo.getText());
            grupo.setOrdemUpgrade(lerInteiro(campoGrupoOrdem, "ordem de upgrade"));
            grupo.setDescricao(campoGrupoDescricao.getText());
            grupo.setTarifaDiaria(lerValor(campoGrupoDiaria, "tarifa diária"));
            grupo.setTarifaHora(lerValor(campoGrupoHora, "tarifa horária"));
            model.salvarGrupo(grupo);
        })) {
            informar("Grupo gravado.");
            novoGrupo();
        }
    }

    /**
     * Exclui o grupo selecionado, se não tiver dependências.
     */
    @FXML
    private void excluirGrupo() {
        if (grupoEditado != null && confirmar("Excluir o grupo " + grupoEditado.getCodigo() + "?")) {
            executar(() -> model.excluirGrupo(grupoEditado.getId()));
        }
    }

    /**
     * Limpa o formulário para incluir um novo modelo.
     */
    @FXML
    private void novoModelo() {
        tabelaModelos.getSelectionModel().clearSelection();
        editarModelo(null);
    }

    /**
     * Grava o modelo de carro do formulário (RN31).
     */
    @FXML
    private void salvarModelo() {
        ModeloCarro modelo = modeloEditado == null ? new ModeloCarro() : modeloEditado;
        modelo.setNome(campoModeloNome.getText());
        modelo.setGrupoCarroId(campoModeloGrupo.getValue() == null ? null : campoModeloGrupo.getValue().getId());
        modelo.setCompraAutorizada(campoModeloCompra.isSelected());
        if (executar(() -> model.salvarModelo(modelo))) {
            informar("Modelo gravado.");
            novoModelo();
        }
    }

    /**
     * Exclui o modelo selecionado, se não tiver dependências.
     */
    @FXML
    private void excluirModelo() {
        if (modeloEditado != null && confirmar("Excluir o modelo " + modeloEditado.getNome() + "?")) {
            executar(() -> model.excluirModelo(modeloEditado.getId()));
        }
    }

    /**
     * Grava a cota da filial e do grupo escolhidos.
     */
    @FXML
    private void salvarCota() {
        Filial filial = campoCotaFilial.getValue();
        GrupoCarro grupo = campoCotaGrupo.getValue();
        if (executar(() -> model.salvarCota(filial == null ? null : filial.getId(), grupo == null ? null : grupo.getId(),
                lerInteiro(campoCotaValor, "cota")))) {
            informar("Cota gravada.");
        }
    }

    /**
     * Exclui a cota da filial e do grupo escolhidos.
     */
    @FXML
    private void excluirCota() {
        Filial filial = campoCotaFilial.getValue();
        GrupoCarro grupo = campoCotaGrupo.getValue();
        if (filial != null && grupo != null && confirmar("Excluir a cota do grupo " + grupo.getCodigo() + " em " + filial.getNome() + "?")) {
            executar(() -> model.excluirCota(filial.getId(), grupo.getId()));
        }
    }

    /**
     * Limpa o formulário para incluir uma nova estação.
     */
    @FXML
    private void novaEstacao() {
        tabelaEstacoes.getSelectionModel().clearSelection();
        editarEstacao(null);
    }

    /**
     * Grava a estação de serviço do formulário.
     */
    @FXML
    private void salvarEstacao() {
        EstacaoServico estacao = estacaoEditada == null ? new EstacaoServico() : estacaoEditada;
        estacao.setNome(campoEstacaoNome.getText());
        estacao.setAtiva(campoEstacaoAtiva.isSelected());
        if (executar(() -> model.salvarEstacao(estacao))) {
            informar("Estação gravada.");
        }
    }

    /**
     * Exclui a estação selecionada, se não tiver dependências.
     */
    @FXML
    private void excluirEstacao() {
        if (estacaoEditada != null && confirmar("Excluir a estação " + estacaoEditada.getNome() + "?")) {
            executar(() -> model.excluirEstacao(estacaoEditada.getId()));
        }
    }

    /**
     * Associa a filial escolhida à estação selecionada.
     */
    @FXML
    private void vincularFilial() {
        if (estacaoEditada == null || estacaoEditada.getId() == null || campoEstacaoFilial.getValue() == null) {
            avisar("Selecione a estação e a filial.");
            return;
        }
        executar(() -> model.vincularFilialAEstacao(estacaoEditada.getId(), campoEstacaoFilial.getValue().getId()));
    }

    /**
     * Remove a associação entre a estação selecionada e a filial marcada na lista.
     */
    @FXML
    private void desvincularFilial() {
        Filial filial = listaFiliaisEstacao.getSelectionModel().getSelectedItem();
        if (estacaoEditada == null || filial == null) {
            avisar("Selecione a filial atendida na lista.");
            return;
        }
        executar(() -> model.desvincularFilialDaEstacao(estacaoEditada.getId(), filial.getId()));
    }

    /**
     * Limpa o formulário para incluir uma nova locadora.
     */
    @FXML
    private void novaLocadora() {
        tabelaLocadoras.getSelectionModel().clearSelection();
        editarLocadora(null);
    }

    /**
     * Grava a locadora externa do formulário.
     */
    @FXML
    private void salvarLocadora() {
        LocadoraExterna locadora = locadoraEditada == null ? new LocadoraExterna() : locadoraEditada;
        locadora.setNome(campoLocadoraNome.getText());
        locadora.setCnpj(campoLocadoraCnpj.getText());
        if (executar(() -> model.salvarLocadora(locadora))) {
            informar("Locadora gravada.");
            novaLocadora();
        }
    }

    /**
     * Exclui a locadora selecionada, se não tiver dependências.
     */
    @FXML
    private void excluirLocadora() {
        if (locadoraEditada != null && confirmar("Excluir a locadora " + locadoraEditada.getNome() + "?")) {
            executar(() -> model.excluirLocadora(locadoraEditada.getId()));
        }
    }

    /**
     * Altera o valor do parâmetro selecionado.
     */
    @FXML
    private void alterarParametro() {
        ParametroSistema parametro = tabelaParametros.getSelectionModel().getSelectedItem();
        if (parametro == null) {
            avisar("Selecione o parâmetro.");
            return;
        }
        if (executar(() -> model.alterarParametro(parametro.getChave(), campoParametroValor.getText()))) {
            informar("Parâmetro " + parametro.getChave() + " alterado.");
        }
    }

    /**
     * @param filial filial a editar; nula limpa o formulário
     */
    private void editarFilial(Filial filial) {
        filialEditada = filial;
        campoFilialNome.setText(filial == null ? "" : filial.getNome());
        campoFilialCidade.setText(filial == null ? "" : filial.getCidade());
        campoFilialPais.setText(filial == null ? "Brasil" : filial.getPais());
        campoFilialAtiva.setSelected(filial == null || Boolean.TRUE.equals(filial.getAtiva()));
    }

    /**
     * @param funcionario funcionário a editar; nulo limpa o formulário
     */
    private void editarFuncionario(Funcionario funcionario) {
        funcionarioEditado = funcionario;
        campoFuncionarioNome.setText(funcionario == null ? "" : funcionario.getNome());
        campoFuncionarioLogin.setText(funcionario == null ? "" : funcionario.getLogin());
        campoFuncionarioSenha.clear();
        campoFuncionarioPapel.setValue(funcionario == null ? PapelFuncionario.AGENTE : funcionario.getPapel());
        campoFuncionarioFilial.setValue(funcionario == null ? null : campoFuncionarioFilial.getItems().stream()
                .filter(f -> Objects.equals(f.getId(), funcionario.getFilialId())).findFirst().orElse(null));
        campoFuncionarioAtivo.setSelected(funcionario == null || Boolean.TRUE.equals(funcionario.getAtivo()));
    }

    /**
     * @param grupo grupo a editar; nulo limpa o formulário
     */
    private void editarGrupo(GrupoCarro grupo) {
        grupoEditado = grupo;
        campoGrupoCodigo.setText(grupo == null ? "" : grupo.getCodigo());
        campoGrupoOrdem.setText(grupo == null ? "" : String.valueOf(grupo.getOrdemUpgrade()));
        campoGrupoDescricao.setText(grupo == null || grupo.getDescricao() == null ? "" : grupo.getDescricao());
        campoGrupoDiaria.setText(grupo == null ? "" : grupo.getTarifaDiaria().toPlainString());
        campoGrupoHora.setText(grupo == null ? "" : grupo.getTarifaHora().toPlainString());
    }

    /**
     * @param modelo modelo a editar; nulo limpa o formulário
     */
    private void editarModelo(ModeloCarro modelo) {
        modeloEditado = modelo;
        campoModeloNome.setText(modelo == null ? "" : modelo.getNome());
        campoModeloGrupo.setValue(modelo == null ? null : campoModeloGrupo.getItems().stream()
                .filter(g -> Objects.equals(g.getId(), modelo.getGrupoCarroId())).findFirst().orElse(null));
        campoModeloCompra.setSelected(modelo != null && Boolean.TRUE.equals(modelo.getCompraAutorizada()));
    }

    /**
     * @param cota cota a editar; nula mantém o formulário
     */
    private void editarCota(FilialGrupoCota cota) {
        if (cota == null) {
            return;
        }
        campoCotaFilial.setValue(campoCotaFilial.getItems().stream()
                .filter(f -> Objects.equals(f.getId(), cota.getFilialId())).findFirst().orElse(null));
        campoCotaGrupo.setValue(campoCotaGrupo.getItems().stream()
                .filter(g -> Objects.equals(g.getId(), cota.getGrupoCarroId())).findFirst().orElse(null));
        campoCotaValor.setText(String.valueOf(cota.getCota()));
    }

    /**
     * @param estacao estação a editar; nula limpa o formulário
     */
    private void editarEstacao(EstacaoServico estacao) {
        estacaoEditada = estacao;
        campoEstacaoNome.setText(estacao == null ? "" : estacao.getNome());
        campoEstacaoAtiva.setSelected(estacao == null || Boolean.TRUE.equals(estacao.getAtiva()));
        executar(this::carregarFiliaisDaEstacao);
    }

    /**
     * Exibe as filiais atendidas pela estação em edição.
     */
    private void carregarFiliaisDaEstacao() {
        listaFiliaisEstacao.setItems(FXCollections.observableArrayList(
                estacaoEditada == null || estacaoEditada.getId() == null ? List.of() : model.listarFiliaisDaEstacao(estacaoEditada.getId())));
    }

    /**
     * @param locadora locadora a editar; nula limpa o formulário
     */
    private void editarLocadora(LocadoraExterna locadora) {
        locadoraEditada = locadora;
        campoLocadoraNome.setText(locadora == null ? "" : locadora.getNome());
        campoLocadoraCnpj.setText(locadora == null || locadora.getCnpj() == null ? "" : locadora.getCnpj());
    }

    /**
     * @param valor indicador lógico
     * @return "Sim" ou "Não"
     */
    private static String simNao(Boolean valor) {
        return Boolean.TRUE.equals(valor) ? "Sim" : "Não";
    }
}
