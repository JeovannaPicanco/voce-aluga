package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.ClienteModel;
import br.cefet.vocealuga.model.Modelos;
import br.cefet.vocealuga.model.entity.Cliente;
import br.cefet.vocealuga.model.entity.ListaNegra;
import br.cefet.vocealuga.model.observer.Observador;
import br.cefet.vocealuga.model.observer.Observavel;
import java.util.HashMap;
import java.util.Map;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;

/**
 * Controlador da visão da lista negra, exclusiva do gerente (RF26).
 */
public class ListaNegraController extends ControladorTela implements Observador {

    /** Model de clientes, observado por esta visão. */
    private final ClienteModel model;
    /** Nome dos clientes por identificador, para exibir na tabela. */
    private final Map<Long, String> nomes = new HashMap<>();

    @FXML private TableView<ListaNegra> tabela;
    @FXML private TableColumn<ListaNegra, String> colunaCliente;
    @FXML private TableColumn<ListaNegra, String> colunaInclusao;
    @FXML private TableColumn<ListaNegra, String> colunaMotivo;
    @FXML private ComboBox<Cliente> campoCliente;
    @FXML private TextArea campoMotivo;

    /**
     * @param modelos   Models da aplicação
     * @param navegador seletor de visões
     */
    public ListaNegraController(Modelos modelos, Navegador navegador) {
        this.model = modelos.getCliente();
    }

    /**
     * Configura a tabela, registra a visão no Model e carrega os dados.
     */
    @FXML
    private void initialize() {
        coluna(colunaCliente, item -> nomes.getOrDefault(item.getClienteId(), "#" + item.getClienteId()));
        coluna(colunaInclusao, item -> formatar(item.getDataInclusao()));
        coluna(colunaMotivo, ListaNegra::getMotivo);
        model.adicionarObservador(this);
        atualizar(model);
    }

    @Override
    public void aoSair() {
        model.removerObservador(this);
    }

    @Override
    public void atualizar(Observavel origem) {
        executar(() -> {
            nomes.clear();
            var clientes = model.pesquisar("");
            clientes.forEach(c -> nomes.put(c.getId(), c.getNome()));
            campoCliente.setItems(FXCollections.observableArrayList(clientes));
            tabela.setItems(FXCollections.observableArrayList(model.listarListaNegraAtiva()));
        });
    }

    /**
     * Inclui o cliente escolhido na lista negra (RF26).
     */
    @FXML
    private void incluir() {
        Cliente cliente = campoCliente.getValue();
        if (cliente == null) {
            avisar("Selecione o cliente.");
            return;
        }
        if (executar(() -> model.incluirNaListaNegra(cliente.getId(), campoMotivo.getText()))) {
            campoMotivo.clear();
            informar("Cliente incluído na lista negra. Novas reservas e locações serão bloqueadas.");
        }
    }

    /**
     * Encerra a restrição selecionada, após confirmação.
     */
    @FXML
    private void remover() {
        ListaNegra item = tabela.getSelectionModel().getSelectedItem();
        if (item == null) {
            avisar("Selecione um registro da lista.");
            return;
        }
        if (confirmar("Remover a restrição de " + nomes.get(item.getClienteId()) + "?")) {
            executar(() -> model.removerDaListaNegra(item.getId()));
        }
    }
}
