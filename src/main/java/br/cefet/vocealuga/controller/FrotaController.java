package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.FrotaModel;
import br.cefet.vocealuga.model.Modelos;
import br.cefet.vocealuga.model.dto.admin.Filial;
import br.cefet.vocealuga.model.dto.enums.StatusCarro;
import br.cefet.vocealuga.model.dto.fleet.GrupoCarro;
import br.cefet.vocealuga.model.dto.fleet.ModeloCarro;
import br.cefet.vocealuga.model.dto.fleet.SolicitacaoCarro;
import br.cefet.vocealuga.model.dto.operation.AnaliseCotaGrupo;
import br.cefet.vocealuga.model.dto.operation.AnaliseVendaCarro;
import br.cefet.vocealuga.model.dto.operation.CarroFrota;
import br.cefet.vocealuga.model.observer.Observador;
import br.cefet.vocealuga.model.observer.Observavel;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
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
 * Controlador da visão de frota, exclusiva do gerente: consulta e
 * disponibilidade, solicitação e transferência entre filiais, compra, venda e análise de cota.
 */
public class FrotaController extends ControladorTela implements Observador {

    /** Model de frota. */
    private final FrotaModel model;
    /** Nomes das filiais, por identificador, para exibir nas tabelas. */
    private final Map<Long, String> filiais = new HashMap<>();
    /** Códigos dos grupos, por identificador, para exibir nas tabelas. */
    private final Map<Long, String> grupos = new HashMap<>();

    /** Seletor "Filial". */
    @FXML private ComboBox<Filial> filtroFilial;
    /** Seletor "Grupo". */
    @FXML private ComboBox<GrupoCarro> filtroGrupo;
    /** Seletor "Situação". */
    @FXML private ComboBox<StatusCarro> filtroStatus;
    /** Tabela de carros da frota. */
    @FXML private TableView<CarroFrota> tabelaCarros;
    /** Coluna "Placa" de {@link #tabelaCarros}. */
    @FXML private TableColumn<CarroFrota, String> colunaPlaca;
    /** Coluna "Modelo" de {@link #tabelaCarros}. */
    @FXML private TableColumn<CarroFrota, String> colunaModelo;
    /** Coluna "Grupo" de {@link #tabelaCarros}. */
    @FXML private TableColumn<CarroFrota, String> colunaGrupo;
    /** Coluna "Km" de {@link #tabelaCarros}. */
    @FXML private TableColumn<CarroFrota, String> colunaKm;
    /** Coluna "Situação" de {@link #tabelaCarros}. */
    @FXML private TableColumn<CarroFrota, String> colunaStatus;
    /** Coluna "Filial proprietária" de {@link #tabelaCarros}. */
    @FXML private TableColumn<CarroFrota, String> colunaProprietaria;
    /** Coluna "Filial de presença" de {@link #tabelaCarros}. */
    @FXML private TableColumn<CarroFrota, String> colunaPresenca;

    /** Seletor "Grupo". */
    @FXML private ComboBox<GrupoCarro> campoSolicitacaoGrupo;
    /** Campo de texto "Quantidade". */
    @FXML private TextField campoSolicitacaoQuantidade;
    /** Campo de texto "Justificativa". */
    @FXML private TextField campoSolicitacaoJustificativa;
    /** Tabela de solicitações de carros. */
    @FXML private TableView<SolicitacaoCarro> tabelaSolicitacoes;
    /** Coluna "Nº" de {@link #tabelaSolicitacoes}. */
    @FXML private TableColumn<SolicitacaoCarro, String> colunaSolNumero;
    /** Coluna "Filial" de {@link #tabelaSolicitacoes}. */
    @FXML private TableColumn<SolicitacaoCarro, String> colunaSolFilial;
    /** Coluna "Grupo" de {@link #tabelaSolicitacoes}. */
    @FXML private TableColumn<SolicitacaoCarro, String> colunaSolGrupo;
    /** Coluna "Qtd." de {@link #tabelaSolicitacoes}. */
    @FXML private TableColumn<SolicitacaoCarro, String> colunaSolQuantidade;
    /** Coluna "Situação" de {@link #tabelaSolicitacoes}. */
    @FXML private TableColumn<SolicitacaoCarro, String> colunaSolStatus;
    /** Coluna "Solicitada em" de {@link #tabelaSolicitacoes}. */
    @FXML private TableColumn<SolicitacaoCarro, String> colunaSolData;
    /** Coluna "Justificativa" de {@link #tabelaSolicitacoes}. */
    @FXML private TableColumn<SolicitacaoCarro, String> colunaSolJustificativa;
    /** Seletor "Filial solicitante". */
    @FXML private ComboBox<Filial> campoTransfFilial;
    /** Seletor "Grupo". */
    @FXML private ComboBox<GrupoCarro> campoTransfGrupo;
    /** Seletor de data "Retirada esperada". */
    @FXML private DatePicker campoTransfData;
    /** Campo de texto da hora (HH:mm). */
    @FXML private TextField campoTransfHora;
    /** Tabela de carros transferíveis de outras filiais. */
    @FXML private TableView<CarroFrota> tabelaTransferiveis;
    /** Coluna "Placa" de {@link #tabelaTransferiveis}. */
    @FXML private TableColumn<CarroFrota, String> colunaTransfPlaca;
    /** Coluna "Modelo" de {@link #tabelaTransferiveis}. */
    @FXML private TableColumn<CarroFrota, String> colunaTransfModelo;
    /** Coluna "Km" de {@link #tabelaTransferiveis}. */
    @FXML private TableColumn<CarroFrota, String> colunaTransfKm;
    /** Coluna "Filial de origem" de {@link #tabelaTransferiveis}. */
    @FXML private TableColumn<CarroFrota, String> colunaTransfFilial;

    /** Seletor "Filial". */
    @FXML private ComboBox<Filial> campoCompraFilial;
    /** Seletor "Modelo". */
    @FXML private ComboBox<ModeloCarro> campoCompraModelo;
    /** Campo de texto "Placa". */
    @FXML private TextField campoCompraPlaca;
    /** Campo de texto "Chassi". */
    @FXML private TextField campoCompraChassi;
    /** Campo de texto "Valor". */
    @FXML private TextField campoCompraValor;
    /** Seletor de data "Data da compra". */
    @FXML private DatePicker campoCompraData;

    /** Tabela de carros com 1 ano de uso ou 40 mil km. */
    @FXML private TableView<AnaliseVendaCarro> tabelaVenda;
    /** Coluna "Placa" de {@link #tabelaVenda}. */
    @FXML private TableColumn<AnaliseVendaCarro, String> colunaVendaPlaca;
    /** Coluna "Comprado em" de {@link #tabelaVenda}. */
    @FXML private TableColumn<AnaliseVendaCarro, String> colunaVendaCompra;
    /** Coluna "Meses de uso" de {@link #tabelaVenda}. */
    @FXML private TableColumn<AnaliseVendaCarro, String> colunaVendaMeses;
    /** Coluna "Km" de {@link #tabelaVenda}. */
    @FXML private TableColumn<AnaliseVendaCarro, String> colunaVendaKm;
    /** Coluna "Situação" de {@link #tabelaVenda}. */
    @FXML private TableColumn<AnaliseVendaCarro, String> colunaVendaStatus;
    /** Campo de texto "Valor da venda". */
    @FXML private TextField campoVendaValor;
    /** Seletor de data "Data (hoje)". */
    @FXML private DatePicker campoVendaData;

    /** Seletor "Filial". */
    @FXML private ComboBox<Filial> campoCotaFilial;
    /** Tabela de comparação entre estoque e cota dos grupos da filial. */
    @FXML private TableView<AnaliseCotaGrupo> tabelaCotas;
    /** Coluna "Grupo" de {@link #tabelaCotas}. */
    @FXML private TableColumn<AnaliseCotaGrupo, String> colunaCotaGrupo;
    /** Coluna "Cota" de {@link #tabelaCotas}. */
    @FXML private TableColumn<AnaliseCotaGrupo, String> colunaCotaCota;
    /** Coluna "Estoque" de {@link #tabelaCotas}. */
    @FXML private TableColumn<AnaliseCotaGrupo, String> colunaCotaEstoque;
    /** Coluna "Ajuste" de {@link #tabelaCotas}. */
    @FXML private TableColumn<AnaliseCotaGrupo, String> colunaCotaAjuste;
    /** Coluna "Recomendação" de {@link #tabelaCotas}. */
    @FXML private TableColumn<AnaliseCotaGrupo, String> colunaCotaRecomendacao;

    /**
     * Cria o controlador com os Models e o seletor de visões informados.
     *
     * @param modelos   Models da aplicação
     * @param navegador seletor de visões
     */
    public FrotaController(Modelos modelos, Navegador navegador) {
        this.model = modelos.getFrota();
    }

    /**
     * Configura tabelas e campos, registra a visão no Model e carrega os dados.
     */
    @FXML
    private void initialize() {
        coluna(this.colunaPlaca, l -> l.getCarro().toString());
        coluna(this.colunaModelo, l -> l.getModelo() == null ? "" : l.getModelo().getNome());
        coluna(this.colunaGrupo, l -> l.getGrupo() == null ? "" : l.getGrupo().getCodigo());
        coluna(this.colunaKm, l -> String.valueOf(l.getCarro().getQuilometragemAtual()));
        coluna(this.colunaStatus, l -> l.getCarro().getStatus().toString());
        coluna(this.colunaProprietaria, CarroFrota::getFilialProprietaria);
        coluna(this.colunaPresenca, CarroFrota::getFilialPresenca);
        coluna(this.colunaSolNumero, s -> String.valueOf(s.getId()));
        coluna(this.colunaSolFilial, s -> this.filiais.getOrDefault(s.getFilialSolicitanteId(), ""));
        coluna(this.colunaSolGrupo, s -> this.grupos.getOrDefault(s.getGrupoCarroId(), ""));
        coluna(this.colunaSolQuantidade, s -> String.valueOf(s.getQuantidade()));
        coluna(this.colunaSolStatus, s -> s.getStatus().toString());
        coluna(this.colunaSolData, s -> formatar(s.getSolicitadaEm()));
        coluna(this.colunaSolJustificativa, s -> s.getJustificativa() == null ? "" : s.getJustificativa());
        coluna(this.colunaTransfPlaca, l -> l.getCarro().toString());
        coluna(this.colunaTransfModelo, l -> l.getModelo() == null ? "" : l.getModelo().getNome());
        coluna(this.colunaTransfKm, l -> String.valueOf(l.getCarro().getQuilometragemAtual()));
        coluna(this.colunaTransfFilial, CarroFrota::getFilialPresenca);
        coluna(this.colunaVendaPlaca, a -> a.getCarro().toString());
        coluna(this.colunaVendaCompra, a -> formatar(a.getCompradoEm()));
        coluna(this.colunaVendaMeses, a -> a.getMesesUso() == null ? "" : String.valueOf(a.getMesesUso()));
        coluna(this.colunaVendaKm, a -> String.valueOf(a.getCarro().getQuilometragemAtual()));
        coluna(this.colunaVendaStatus, a -> a.getCarro().getStatus().toString());
        coluna(this.colunaCotaGrupo, a -> a.getGrupo().toString());
        coluna(this.colunaCotaCota, a -> String.valueOf(a.getCota()));
        coluna(this.colunaCotaEstoque, a -> String.valueOf(a.getEstoque()));
        coluna(this.colunaCotaAjuste, a -> a.getAjuste() > 0 ? "+" + a.getAjuste() : String.valueOf(a.getAjuste()));
        coluna(this.colunaCotaRecomendacao, AnaliseCotaGrupo::getRecomendacao);
        this.filtroStatus.setItems(FXCollections.observableArrayList(StatusCarro.values()));
        this.tabelaSolicitacoes.getSelectionModel().selectedItemProperty()
                .addListener((obs, antes, solicitacao) -> this.preencherBusca(solicitacao));
        this.executar(() -> {
            List<Filial> listaFiliais = this.model.listarFiliais();
            List<GrupoCarro> listaGrupos = this.model.listarGrupos();
            listaFiliais.forEach(f -> this.filiais.put(f.getId(), f.getNome()));
            listaGrupos.forEach(g -> this.grupos.put(g.getId(), g.getCodigo()));
            for (ComboBox<Filial> campo : List.of(this.filtroFilial, this.campoTransfFilial, this.campoCompraFilial, this.campoCotaFilial)) {
                campo.setItems(FXCollections.observableArrayList(listaFiliais));
            }
            for (ComboBox<GrupoCarro> campo : List.of(this.filtroGrupo, this.campoSolicitacaoGrupo, this.campoTransfGrupo)) {
                campo.setItems(FXCollections.observableArrayList(listaGrupos));
            }
            this.campoCompraModelo.setItems(FXCollections.observableArrayList(this.model.listarModelosAutorizados()));
        });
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
     * Recarrega a frota, as solicitações, os carros elegíveis para venda e a
     * análise de cota da filial escolhida.
     *
     * @param origem Model que mudou
     */
    @Override
    public void atualizar(Observavel origem) {
        this.executar(() -> {
            this.pesquisar();
            this.tabelaSolicitacoes.setItems(FXCollections.observableArrayList(this.model.listarSolicitacoes(false)));
            this.tabelaVenda.setItems(FXCollections.observableArrayList(this.model.listarElegiveisVenda()));
            this.tabelaTransferiveis.getItems().clear();
            if (this.campoCotaFilial.getValue() != null) {
                this.analisarCotas();
            }
        });
    }

    /**
     * Consulta a frota com os filtros escolhidos.
     */
    @FXML
    private void pesquisar() {
        this.executar(() -> this.tabelaCarros.setItems(FXCollections.observableArrayList(this.model.consultarFrota(
                this.filtroFilial.getValue() == null ? null : this.filtroFilial.getValue().getId(),
                this.filtroGrupo.getValue() == null ? null : this.filtroGrupo.getValue().getId(),
                this.filtroStatus.getValue()))));
    }

    /**
     * Remove os filtros da consulta de frota.
     */
    @FXML
    private void limparFiltros() {
        this.filtroFilial.setValue(null);
        this.filtroGrupo.setValue(null);
        this.filtroStatus.setValue(null);
        this.pesquisar();
    }

    /**
     * Marca o carro selecionado como disponível.
     */
    @FXML
    private void tornarDisponivel() {
        this.carroSelecionado().ifPresent(l -> this.executar(() -> this.model.alterarDisponibilidade(l.getCarro().getId(), StatusCarro.DISPONIVEL)));
    }

    /**
     * Marca o carro selecionado como indisponível.
     */
    @FXML
    private void tornarIndisponivel() {
        this.carroSelecionado().ifPresent(l -> this.executar(() -> this.model.alterarDisponibilidade(l.getCarro().getId(), StatusCarro.INDISPONIVEL)));
    }

    /**
     * Exibe a análise de venda do carro selecionado.
     */
    @FXML
    private void analisarVenda() {
        this.carroSelecionado().ifPresent(l -> this.executar(() -> this.informar(this.model.analisarVenda(l.getCarro().getId()).getMotivo())));
    }

    /**
     * Registra a solicitação de carros da filial do gerente.
     */
    @FXML
    private void solicitar() {
        GrupoCarro grupo = this.campoSolicitacaoGrupo.getValue();
        if (grupo == null) {
            this.avisar("Selecione o grupo.");
            return;
        }
        if (this.executar(() -> this.model.solicitarCarros(grupo.getId(),
                this.lerInteiro(this.campoSolicitacaoQuantidade, "quantidade"), this.campoSolicitacaoJustificativa.getText()))) {
            this.campoSolicitacaoQuantidade.clear();
            this.campoSolicitacaoJustificativa.clear();
            this.informar("Solicitação registrada.");
        }
    }

    /**
     * Cancela a solicitação selecionada.
     */
    @FXML
    private void cancelarSolicitacao() {
        SolicitacaoCarro solicitacao = this.tabelaSolicitacoes.getSelectionModel().getSelectedItem();
        if (solicitacao == null) {
            this.avisar("Selecione uma solicitação.");
            return;
        }
        if (this.confirmar("Cancelar a solicitação nº " + solicitacao.getId() + "?")) {
            this.executar(() -> this.model.cancelarSolicitacao(solicitacao.getId()));
        }
    }

    /**
     * Procura carros de outras filiais que podem ser transferidos.
     */
    @FXML
    private void buscarTransferiveis() {
        Filial filial = this.campoTransfFilial.getValue();
        GrupoCarro grupo = this.campoTransfGrupo.getValue();
        if (filial == null || grupo == null) {
            this.avisar("Selecione a filial solicitante e o grupo.");
            return;
        }
        this.executar(() -> {
            LocalDateTime retirada = this.lerDataHora(this.campoTransfData, this.campoTransfHora, "retirada esperada");
            List<CarroFrota> carros = this.model.consultarCarrosTransferiveis(filial.getId(), grupo.getId(), retirada);
            this.tabelaTransferiveis.setItems(FXCollections.observableArrayList(carros));
            if (carros.isEmpty()) {
                this.informar("Nenhum carro transferível encontrado: a transferência não é possível.");
            }
        });
    }

    /**
     * Transfere o carro escolhido para a filial solicitante, associando a
     * solicitação selecionada, se houver.
     */
    @FXML
    private void transferir() {
        CarroFrota linha = this.tabelaTransferiveis.getSelectionModel().getSelectedItem();
        Filial destino = this.campoTransfFilial.getValue();
        if (linha == null || destino == null) {
            this.avisar("Selecione o carro transferível e a filial recebedora.");
            return;
        }
        SolicitacaoCarro solicitacao = this.tabelaSolicitacoes.getSelectionModel().getSelectedItem();
        Long solicitacaoId = solicitacao != null && solicitacao.getFilialSolicitanteId().equals(destino.getId())
                ? solicitacao.getId() : null;
        if (this.confirmar("Transferir o carro " + linha.getCarro() + " para a filial " + destino.getNome() + "?")
                && this.executar(() -> this.model.transferirCarro(linha.getCarro().getId(), destino.getId(), solicitacaoId))) {
            this.informar("Transferência registrada. O carro passa a pertencer à filial " + destino.getNome() + ".");
        }
    }

    /**
     * Compra um carro de modelo autorizado.
     */
    @FXML
    private void comprar() {
        Filial filial = this.campoCompraFilial.getValue();
        ModeloCarro modelo = this.campoCompraModelo.getValue();
        if (filial == null || modelo == null) {
            this.avisar("Selecione a filial e o modelo.");
            return;
        }
        if (this.executar(() -> this.model.comprarCarro(filial.getId(), modelo.getId(), this.campoCompraPlaca.getText(),
                this.campoCompraChassi.getText(), this.lerValor(this.campoCompraValor, "valor"), this.campoCompraData.getValue()))) {
            this.campoCompraPlaca.clear();
            this.campoCompraChassi.clear();
            this.campoCompraValor.clear();
            this.informar("Carro incluído na frota da filial " + filial.getNome() + ".");
        }
    }

    /**
     * Vende o carro elegível selecionado.
     */
    @FXML
    private void vender() {
        AnaliseVendaCarro analise = this.tabelaVenda.getSelectionModel().getSelectedItem();
        if (analise == null) {
            this.avisar("Selecione um carro elegível para venda.");
            return;
        }
        if (this.confirmar("Vender o carro " + analise.getCarro() + "? Ele será removido da frota ativa.")
                && this.executar(() -> this.model.venderCarro(analise.getCarro().getId(), this.lerValor(this.campoVendaValor, "valor"),
                this.campoVendaData.getValue()))) {
            this.campoVendaValor.clear();
            this.informar("Venda registrada.");
        }
    }

    /**
     * Compara estoque e cota dos grupos da filial escolhida.
     */
    @FXML
    private void analisarCotas() {
        Filial filial = this.campoCotaFilial.getValue();
        if (filial == null) {
            this.avisar("Selecione a filial.");
            return;
        }
        this.executar(() -> this.tabelaCotas.setItems(FXCollections.observableArrayList(this.model.analisarCotas(filial.getId()))));
    }

    /**
     * Preenche a busca de transferíveis com a filial e o grupo da solicitação.
     *
     * @param solicitacao solicitação selecionada; nula não altera os campos
     */
    private void preencherBusca(SolicitacaoCarro solicitacao) {
        if (solicitacao == null) {
            return;
        }
        this.campoTransfFilial.getItems().stream().filter(f -> f.getId().equals(solicitacao.getFilialSolicitanteId()))
                .findFirst().ifPresent(this.campoTransfFilial::setValue);
        this.campoTransfGrupo.getItems().stream().filter(g -> g.getId().equals(solicitacao.getGrupoCarroId()))
                .findFirst().ifPresent(this.campoTransfGrupo::setValue);
    }

    /**
     * Obtém linha selecionada na consulta de frota, avisando se não houver.
     *
     * @return linha selecionada na consulta de frota, avisando se não houver
     */
    private Optional<CarroFrota> carroSelecionado() {
        CarroFrota linha = this.tabelaCarros.getSelectionModel().getSelectedItem();
        if (linha == null) {
            this.avisar("Selecione um carro na tabela.");
        }
        return Optional.ofNullable(linha);
    }
}
