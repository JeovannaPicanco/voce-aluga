package br.cefet.vocealuga.model.data.dao.mysql.customer;

import br.cefet.vocealuga.model.data.dao.customer.SeguroMotoristaDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.customer.SeguroMotorista;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link SeguroMotoristaDAO} para MySQL.
 */
public class SeguroMotoristaDAOMySQL extends DAOMySQL implements SeguroMotoristaDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, cliente_id, seguradora, numero_apolice, paises_cobertos, data_validade FROM seguro_motorista";

    @Override
    public Long inserir(SeguroMotorista seguroMotorista) {
        Long id = this.inserirRetornandoId("INSERT INTO seguro_motorista (cliente_id, seguradora, numero_apolice, paises_cobertos, data_validade) VALUES (?, ?, ?, ?, ?)",
                seguroMotorista.getClienteId(),
                seguroMotorista.getSeguradora(),
                seguroMotorista.getNumeroApolice(),
                seguroMotorista.getPaisesCobertos(),
                seguroMotorista.getDataValidade());
        seguroMotorista.setId(id);
        return id;
    }

    @Override
    public void atualizar(SeguroMotorista seguroMotorista) {
        this.executar("UPDATE seguro_motorista SET cliente_id = ?, seguradora = ?, numero_apolice = ?, paises_cobertos = ?, data_validade = ? WHERE id = ?",
                seguroMotorista.getClienteId(),
                seguroMotorista.getSeguradora(),
                seguroMotorista.getNumeroApolice(),
                seguroMotorista.getPaisesCobertos(),
                seguroMotorista.getDataValidade(),
                seguroMotorista.getId());
    }

    @Override
    public Optional<SeguroMotorista> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<SeguroMotorista> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM seguro_motorista WHERE id = ?", id);
    }

    @Override
    public List<SeguroMotorista> listarPorCliente(Long clienteId) {
        return this.consultar(SELECT + " WHERE cliente_id = ? ORDER BY id", this::mapear, clienteId);
    }

    /**
     * Converte a linha corrente do resultado em um {@link SeguroMotorista}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    SeguroMotorista mapear(ResultSet rs) throws SQLException {
        SeguroMotorista seguroMotorista = new SeguroMotorista();
        seguroMotorista.setId(lerLong(rs, "id"));
        seguroMotorista.setClienteId(lerLong(rs, "cliente_id"));
        seguroMotorista.setSeguradora(rs.getString("seguradora"));
        seguroMotorista.setNumeroApolice(rs.getString("numero_apolice"));
        seguroMotorista.setPaisesCobertos(rs.getString("paises_cobertos"));
        seguroMotorista.setDataValidade(lerData(rs, "data_validade"));
        return seguroMotorista;
    }
}
