package br.cefet.vocealuga.model.data.dao.mysql.customer;

import br.cefet.vocealuga.model.data.dao.customer.ListaNegraDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.customer.ListaNegra;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link ListaNegraDAO} para MySQL.
 */
public class ListaNegraDAOMySQL extends DAOMySQL implements ListaNegraDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, cliente_id, motivo, data_inclusao, data_remocao FROM lista_negra";

    @Override
    public Long inserir(ListaNegra listaNegra) {
        Long id = this.inserirRetornandoId("INSERT INTO lista_negra (cliente_id, motivo, data_inclusao, data_remocao) VALUES (?, ?, ?, ?)",
                listaNegra.getClienteId(),
                listaNegra.getMotivo(),
                listaNegra.getDataInclusao(),
                listaNegra.getDataRemocao());
        listaNegra.setId(id);
        return id;
    }

    @Override
    public void atualizar(ListaNegra listaNegra) {
        this.executar("UPDATE lista_negra SET cliente_id = ?, motivo = ?, data_inclusao = ?, data_remocao = ? WHERE id = ?",
                listaNegra.getClienteId(),
                listaNegra.getMotivo(),
                listaNegra.getDataInclusao(),
                listaNegra.getDataRemocao(),
                listaNegra.getId());
    }

    @Override
    public Optional<ListaNegra> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<ListaNegra> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM lista_negra WHERE id = ?", id);
    }

    @Override
    public List<ListaNegra> listarPorCliente(Long clienteId) {
        return this.consultar(SELECT + " WHERE cliente_id = ? ORDER BY data_inclusao DESC", this::mapear, clienteId);
    }

    @Override
    public Optional<ListaNegra> buscarAtivaPorCliente(Long clienteId) {
        return this.consultarUm(SELECT + " WHERE cliente_id = ? AND data_remocao IS NULL", this::mapear, clienteId);
    }

    @Override
    public List<ListaNegra> listarAtivas() {
        return this.consultar(SELECT + " WHERE data_remocao IS NULL ORDER BY data_inclusao DESC", this::mapear);
    }

    /**
     * Converte a linha corrente do resultado em um {@link ListaNegra}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    ListaNegra mapear(ResultSet rs) throws SQLException {
        ListaNegra listaNegra = new ListaNegra();
        listaNegra.setId(lerLong(rs, "id"));
        listaNegra.setClienteId(lerLong(rs, "cliente_id"));
        listaNegra.setMotivo(rs.getString("motivo"));
        listaNegra.setDataInclusao(lerDataHora(rs, "data_inclusao"));
        listaNegra.setDataRemocao(lerDataHora(rs, "data_remocao"));
        return listaNegra;
    }
}
