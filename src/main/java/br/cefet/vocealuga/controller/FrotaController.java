package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.AnaliseCotaGrupo;
import br.cefet.vocealuga.model.AnaliseVendaCarro;
import br.cefet.vocealuga.model.CarroFrota;
import br.cefet.vocealuga.model.FrotaModel;
import br.cefet.vocealuga.model.Modelos;
import br.cefet.vocealuga.model.entity.Filial;
import br.cefet.vocealuga.model.entity.GrupoCarro;
import br.cefet.vocealuga.model.entity.ModeloCarro;
import br.cefet.vocealuga.model.entity.SolicitacaoCarro;
import br.cefet.vocealuga.model.entity.enums.StatusCarro;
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
 * disponibilidade (RF37), solicitação e transferência entre filiais (RF04,
 * RF16), compra (RF52), venda (RF53) e análise de cota (RF54).
 */
public class FrotaController extends ControladorTela implements Observador {

    /** Model de frota. */
    private final FrotaModel model;
    /** Nomes das filiais, por identificador, para exibir nas tabelas. */
    private final Map<Long, String> filiais = new HashMap<>();
    /** Códigos dos grupos, por identificador, para exibir nas tabelas. */
    private final Map<Long, String> grupos = new HashMap<>();

    @FXML private ComboBox<Filial> filtroFilial;
    @FXML private ComboBox<GrupoCarro> filtroGrupo;
    @FXML private ComboBox<StatusCarro> filtroStatus;
    @FXML private TableView<CarroFrota> tabelaCarros;
    @FXML private TableColumn<CarroFrota, String> colunaPlaca;
    @FXML private TableColumn<CarroFrota, String> colunaModelo;
    @FXML private TableColumn<CarroFrota, String> colunaGrupo;
    @FXML private TableColumn<CarroFrota, String> colunaKm;
    @FXML private TableColumn<CarroFrota, String> colunaStatus;
    @FXML private TableColumn<CarroFrota, String> colunaProprietaria;
    @FXML private TableColumn<CarroFrota, String> colunaPresenca;

    @FXML private ComboBox<GrupoCarro> campoSolicitacaoGrupo;
    @FXML private TextField campoSolicitacaoQuantidade;
    @FXML private TextField campoSolicitacaoJustificativa;
    @FXML private TableView<SolicitacaoCarro> tabelaSolicitacoes;
    @FXML private TableColumn<SolicitacaoCarro, String> colunaSolNumero;
    @FXML private TableColumn<SolicitacaoCarro, String> colunaSolFilial;
    @FXML private TableColumn<SolicitacaoCarro, String> colunaSolGrupo;
    @FXML private TableColumn<SolicitacaoCarro, String> colunaSolQuantidade;
    @FXML private TableColumn<SolicitacaoCarro, String> colunaSolStatus;
    @FXML private TableColumn<SolicitacaoCarro, String> colunaSolData;
    @FXML private TableColumn<SolicitacaoCarro, String> colunaSolJustificativa;
    @FXML private ComboBox<Filial> campoTransfFilial;
    @FXML private ComboBox<GrupoCarro> campoTransfGrupo;
    @FXML private DatePicker campoTransfData;
    @FXML private TextField campoTransfHora;
    @FXML private TableView<CarroFrota> tabelaTransferiveis;
    @FXML private TableColumn<CarroFrota, String> colunaTransfPlaca;
    @FXML private TableColumn<CarroFrota, String> colunaTransfModelo;
    @FXML private TableColumn<CarroFrota, String> colunaTransfKm;
    @FXML private TableColumn<CarroFrota, String> colunaTransfFilial;

    @FXML private ComboBox<Filial> campoCompraFilial;
    @FXML private ComboBox<ModeloCarro> campoCompraModelo;
    @FXML private TextField campoCompraPlaca;
    @FXML private TextField campoCompraChassi;
    @FXML private TextField campoCompraValor;
    @FXML private DatePicker campoCompraData;

    @FXML private TableView<AnaliseVendaCarro> tabelaVenda;
    @FXML private TableColumn<AnaliseVendaCarro, String> colunaVendaPlaca;
    @FXML private TableColumn<AnaliseVendaCarro, String> colunaVendaCompra;
    @FXML private TableColumn<AnaliseVendaCarro, String> colunaVendaMeses;
    @FXML private TableColumn<AnaliseVendaCarro, String> colunaVendaKm;
    @FXML private TableColumn<AnaliseVendaCarro, String> colunaVendaStatus;
    @FXML private TextField campoVendaValor;
    @FXML private DatePicker campoVendaData;

    @FXML private ComboBox<Filial> campoCotaFilial;
    @FXML private TableView<AnaliseCotaGrupo> tabelaCotas;
    @FXML private TableColumn<AnaliseCotaGrupo, String> colunaCotaGrupo;
    @FXML private TableColumn<AnaliseCotaGrupo, String> colunaCotaCota;
    @FXML private TableColumn<AnaliseCotaGrupo, String> colunaCotaEstoque;
    @FXML private TableColumn<AnaliseCotaGrupo, String> colunaCotaAjuste;
    @FXML private TableColumn<AnaliseCotaGrupo, String> colunaCotaRecomendacao;

    /**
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
        coluna(colunaPlaca, l -> l.carro().toString());
        coluna(colunaModelo, l -> l.modelo() == null ? "" : l.modelo().getNome());
        coluna(colunaGrupo, l -> l.grupo() == null ? "" : l.grupo().getCodigo());
        coluna(colunaKm, l -> String.valueOf(l.carro().getQuilometragemAtual()));
        coluna(colunaStatus, l -> l.carro().getStatus().toString());
        coluna(colunaProprietaria, CarroFrota::filialProprietaria);
        coluna(colunaPresenca, CarroFrota::filialPresenca);
        coluna(colunaSolNumero, s -> String.valueOf(s.getId()));
        coluna(colunaSolFilial, s -> filiais.getOrDefault(s.getFilialSolicitanteId(), ""));
        coluna(colunaSolGrupo, s -> grupos.getOrDefault(s.getGrupoCarroId(), ""));
        coluna(colunaSolQuantidade, s -> String.valueOf(s.getQuantidade()));
        coluna(colunaSolStatus, s -> s.getStatus().toString());
        coluna(colunaSolData, s -> formatar(s.getSolicitadaEm()));
        coluna(colunaSolJustificativa, s -> s.getJustificativa() == null ? "" : s.getJustificativa());
        coluna(colunaTransfPlaca, l -> l.carro().toString());
        coluna(colunaTransfModelo, l -> l.modelo() == null ? "" : l.modelo().getNome());
        coluna(colunaTransfKm, l -> String.valueOf(l.carro().getQuilometragemAtual()));
        coluna(colunaTransfFilial, CarroFrota::filialPresenca);
        coluna(colunaVendaPlaca, a -> a.carro().toString());
        coluna(colunaVendaCompra, a -> formatar(a.compradoEm()));
        coluna(colunaVendaMeses, a -> a.mesesUso() == null ? "" : String.valueOf(a.mesesUso()));
        coluna(colunaVendaKm, a -> String.valueOf(a.carro().getQuilometragemAtual()));
        coluna(colunaVendaStatus, a -> a.carro().getStatus().toString());
        coluna(colunaCotaGrupo, a -> a.grupo().toString());
        coluna(colunaCotaCota, a -> String.valueOf(a.cota()));
        coluna(colunaCotaEstoque, a -> String.valueOf(a.estoque()));
        coluna(colunaCotaAjuste, a -> a.ajuste() > 0 ? "+" + a.ajuste() : String.valueOf(a.ajuste()));
        coluna(colunaCotaRecomendacao, AnaliseCotaGrupo::recomendacao);
        filtroStatus.setItems(FXCollections.observableArrayList(StatusCarro.values()));
        tabelaSolicitacoes.getSelectionModel().selectedItemProperty()
                .addListener((obs, antes, solicitacao) -> preencherBusca(solicitacao));
        executar(() -> {
            List<Filial> listaFiliais = model.listarFiliais();
            List<GrupoCarro> listaGrupos = model.listarGrupos();
            listaFiliais.forEach(f -> filiais.put(f.getId(), f.getNome()));
            listaGrupos.forEach(g -> grupos.put(g.getId(), g.getCodigo()));
            for (ComboBox<Filial> campo : List.of(filtroFilial, campoTransfFilial, campoCompraFilial, campoCotaFilial)) {
                campo.setItems(FXCollections.observableArrayList(listaFiliais));
            }
            for (ComboBox<GrupoCarro> campo : List.of(filtroGrupo, campoSolicitacaoGrupo, campoTransfGrupo)) {
                campo.setItems(FXCollections.observableArrayList(listaGrupos));
            }
            campoCompraModelo.setItems(FXCollections.observableArrayList(model.listarModelosAutorizados()));
        });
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
     * Recarrega a frota, as solicitações, os carros elegíveis para venda e a
     * análise de cota da filial escolhida.
     *
     * @param origem Model que mudou
     */
    @Override
    public void atualizar(Observavel origem) {
        executar(() -> {
            pesquisar();
            tabelaSolicitacoes.setItems(FXCollections.observableArrayList(model.listarSolicitacoes(false)));
            tabelaVenda.setItems(FXCollections.observableArrayList(model.listarElegiveisVenda()));
            tabelaTransferiveis.getItems().clear();
            if (campoCotaFilial.getValue() != null) {
                analisarCotas();
            }
        });
    }

    /**
     * Consulta a frota com os filtros escolhidos (RF37).
     */
    @FXML
    private void pesquisar() {
        executar(() -> tabelaCarros.setItems(FXCollections.observableArrayList(model.consultarFrota(
                filtroFilial.getValue() == null ? null : filtroFilial.getValue().getId(),
                filtroGrupo.getValue() == null ? null : filtroGrupo.getValue().getId(),
                filtroStatus.getValue()))));
    }

    /**
     * Remove os filtros da consulta de frota.
     */
    @FXML
    private void limparFiltros() {
        filtroFilial.setValue(null);
        filtroGrupo.setValue(null);
        filtroStatus.setValue(null);
        pesquisar();
    }

    /**
     * Marca o carro selecionado como disponível.
     */
    @FXML
    private void tornarDisponivel() {
        carroSelecionado().ifPresent(l -> executar(() -> model.alterarDisponibilidade(l.carro().getId(), StatusCarro.DISPONIVEL)));
    }

    /**
     * Marca o carro selecionado como indisponível.
     */
    @FXML
    private void tornarIndisponivel() {
        carroSelecionado().ifPresent(l -> executar(() -> model.alterarDisponibilidade(l.carro().getId(), StatusCarro.INDISPONIVEL)));
    }

    /**
     * Exibe a análise de venda do carro selecionado (RN32).
     */
    @FXML
    private void analisarVenda() {
        carroSelecionado().ifPresent(l -> executar(() -> informar(model.analisarVenda(l.carro().getId()).motivo())));
    }

    /**
     * Registra a solicitação de carros da filial do gerente (RF16).
     */
    @FXML
    private void solicitar() {
        GrupoCarro grupo = campoSolicitacaoGrupo.getValue();
        if (grupo == null) {
            avisar("Selecione o grupo.");
            return;
        }
        if (executar(() -> model.solicitarCarros(grupo.getId(),
                lerInteiro(campoSolicitacaoQuantidade, "quantidade"), campoSolicitacaoJustificativa.getText()))) {
            campoSolicitacaoQuantidade.clear();
            campoSolicitacaoJustificativa.clear();
            informar("Solicitação registrada.");
        }
    }

    /**
     * Cancela a solicitação selecionada.
     */
    @FXML
    private void cancelarSolicitacao() {
        SolicitacaoCarro solicitacao = tabelaSolicitacoes.getSelectionModel().getSelectedItem();
        if (solicitacao == null) {
            avisar("Selecione uma solicitação.");
            return;
        }
        if (confirmar("Cancelar a solicitação nº " + solicitacao.getId() + "?")) {
            executar(() -> model.cancelarSolicitacao(solicitacao.getId()));
        }
    }

    /**
     * Procura carros de outras filiais que podem ser transferidos (diagrama 11).
     */
    @FXML
    private void buscarTransferiveis() {
        Filial filial = campoTransfFilial.getValue();
        GrupoCarro grupo = campoTransfGrupo.getValue();
        if (filial == null || grupo == null) {
            avisar("Selecione a filial solicitante e o grupo.");
            return;
        }
        executar(() -> {
            LocalDateTime retirada = lerDataHora(campoTransfData, campoTransfHora, "retirada esperada");
            List<CarroFrota> carros = model.consultarCarrosTransferiveis(filial.getId(), grupo.getId(), retirada);
            tabelaTransferiveis.setItems(FXCollections.observableArrayList(carros));
            if (carros.isEmpty()) {
                informar("Nenhum carro transferível encontrado: a transferência não é possível.");
            }
        });
    }

    /**
     * Transfere o carro escolhido para a filial solicitante, associando a
     * solicitação selecionada, se houver (RF04, RN13).
     */
    @FXML
    private void transferir() {
        CarroFrota linha = tabelaTransferiveis.getSelectionModel().getSelectedItem();
        Filial destino = campoTransfFilial.getValue();
        if (linha == null || destino == null) {
            avisar("Selecione o carro transferível e a filial recebedora.");
            return;
        }
        SolicitacaoCarro solicitacao = tabelaSolicitacoes.getSelectionModel().getSelectedItem();
        Long solicitacaoId = solicitacao != null && solicitacao.getFilialSolicitanteId().equals(destino.getId())
                ? solicitacao.getId() : null;
        if (confirmar("Transferir o carro " + linha.carro() + " para a filial " + destino.getNome() + "?")
                && executar(() -> model.transferirCarro(linha.carro().getId(), destino.getId(), solicitacaoId))) {
            informar("Transferência registrada. O carro passa a pertencer à filial " + destino.getNome() + ".");
        }
    }

    /**
     * Compra um carro de modelo autorizado (RF52, RN31).
     */
    @FXML
    private void comprar() {
        Filial filial = campoCompraFilial.getValue();
        ModeloCarro modelo = campoCompraModelo.getValue();
        if (filial == null || modelo == null) {
            avisar("Selecione a filial e o modelo.");
            return;
        }
        if (executar(() -> model.comprarCarro(filial.getId(), modelo.getId(), campoCompraPlaca.getText(),
                campoCompraChassi.getText(), lerValor(campoCompraValor, "valor"), campoCompraData.getValue()))) {
            campoCompraPlaca.clear();
            campoCompraChassi.clear();
            campoCompraValor.clear();
            informar("Carro incluído na frota da filial " + filial.getNome() + ".");
        }
    }

    /**
     * Vende o carro elegível selecionado (RF53, RN32).
     */
    @FXML
    private void vender() {
        AnaliseVendaCarro analise = tabelaVenda.getSelectionModel().getSelectedItem();
        if (analise == null) {
            avisar("Selecione um carro elegível para venda.");
            return;
        }
        if (confirmar("Vender o carro " + analise.carro() + "? Ele será removido da frota ativa.")
                && executar(() -> model.venderCarro(analise.carro().getId(), lerValor(campoVendaValor, "valor"),
                campoVendaData.getValue()))) {
            campoVendaValor.clear();
            informar("Venda registrada.");
        }
    }

    /**
     * Compara estoque e cota dos grupos da filial escolhida (RF54, RN33).
     */
    @FXML
    private void analisarCotas() {
        Filial filial = campoCotaFilial.getValue();
        if (filial == null) {
            avisar("Selecione a filial.");
            return;
        }
        executar(() -> tabelaCotas.setItems(FXCollections.observableArrayList(model.analisarCotas(filial.getId()))));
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
        campoTransfFilial.getItems().stream().filter(f -> f.getId().equals(solicitacao.getFilialSolicitanteId()))
                .findFirst().ifPresent(campoTransfFilial::setValue);
        campoTransfGrupo.getItems().stream().filter(g -> g.getId().equals(solicitacao.getGrupoCarroId()))
                .findFirst().ifPresent(campoTransfGrupo::setValue);
    }

    /**
     * @return linha selecionada na consulta de frota, avisando se não houver
     */
    private Optional<CarroFrota> carroSelecionado() {
        CarroFrota linha = tabelaCarros.getSelectionModel().getSelectedItem();
        if (linha == null) {
            avisar("Selecione um carro na tabela.");
        }
        return Optional.ofNullable(linha);
    }
}
