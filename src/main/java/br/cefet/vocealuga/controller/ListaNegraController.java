package br.cefet.vocealuga.controller;

import br.cefet.vocealuga.model.ClienteModel;
import br.cefet.vocealuga.model.Modelos;
import br.cefet.vocealuga.model.dto.customer.Cliente;
import br.cefet.vocealuga.model.dto.customer.ListaNegra;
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
 * Controlador da visão da lista negra, exclusiva do gerente.
 */
public class ListaNegraController extends ControladorTela implements Observador {

    /** Model de clientes, observado por esta visão. */
    private final ClienteModel model;
    /** Nome dos clientes por identificador, para exibir na tabela. */
    private final Map<Long, String> nomes = new HashMap<>();

    /** Tabela de restrições ativas. */
    @FXML private TableView<ListaNegra> tabela;
    /** Coluna "Cliente" de {@link #tabela}. */
    @FXML private TableColumn<ListaNegra, String> colunaCliente;
    /** Coluna "Inclusão" de {@link #tabela}. */
    @FXML private TableColumn<ListaNegra, String> colunaInclusao;
    /** Coluna "Motivo" de {@link #tabela}. */
    @FXML private TableColumn<ListaNegra, String> colunaMotivo;
    /** Seletor "Cliente". */
    @FXML private ComboBox<Cliente> campoCliente;
    /** Área de texto "Motivo". */
    @FXML private TextArea campoMotivo;

    /**
     * Cria o controlador com os Models e o seletor de visões informados.
     *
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
        coluna(this.colunaCliente, item -> this.nomes.getOrDefault(item.getClienteId(), "#" + item.getClienteId()));
        coluna(this.colunaInclusao, item -> formatar(item.getDataInclusao()));
        coluna(this.colunaMotivo, ListaNegra::getMotivo);
        this.model.adicionarObservador(this);
        this.atualizar(this.model);
    }

    @Override
    public void aoSair() {
        this.model.removerObservador(this);
    }

    @Override
    public void atualizar(Observavel origem) {
        this.executar(() -> {
            this.nomes.clear();
            var clientes = this.model.pesquisar("");
            clientes.forEach(c -> this.nomes.put(c.getId(), c.getNome()));
            this.campoCliente.setItems(FXCollections.observableArrayList(clientes));
            this.tabela.setItems(FXCollections.observableArrayList(this.model.listarListaNegraAtiva()));
        });
    }

    /**
     * Inclui o cliente escolhido na lista negra.
     */
    @FXML
    private void incluir() {
        Cliente cliente = this.campoCliente.getValue();
        if (cliente == null) {
            this.avisar("Selecione o cliente.");
            return;
        }
        if (this.executar(() -> this.model.incluirNaListaNegra(cliente.getId(), this.campoMotivo.getText()))) {
            this.campoMotivo.clear();
            this.informar("Cliente incluído na lista negra. Novas reservas e locações serão bloqueadas.");
        }
    }

    /**
     * Encerra a restrição selecionada, após confirmação.
     */
    @FXML
    private void remover() {
        ListaNegra item = this.tabela.getSelectionModel().getSelectedItem();
        if (item == null) {
            this.avisar("Selecione um registro da lista.");
            return;
        }
        if (this.confirmar("Remover a restrição de " + this.nomes.get(item.getClienteId()) + "?")) {
            this.executar(() -> this.model.removerDaListaNegra(item.getId()));
        }
    }
}
