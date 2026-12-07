package br.cefet.vocealuga.model.data.dao.mysql.customer;

import br.cefet.vocealuga.model.data.dao.customer.OcorrenciaClienteDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.customer.OcorrenciaCliente;
import br.cefet.vocealuga.model.dto.enums.TipoOcorrencia;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link OcorrenciaClienteDAO} para MySQL.
 */
public class OcorrenciaClienteDAOMySQL extends DAOMySQL implements OcorrenciaClienteDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, cliente_id, locacao_id, tipo, descricao, data_hora FROM ocorrencia_cliente";

    @Override
    public Long inserir(OcorrenciaCliente ocorrenciaCliente) {
        Long id = this.inserirRetornandoId("INSERT INTO ocorrencia_cliente (cliente_id, locacao_id, tipo, descricao, data_hora) VALUES (?, ?, ?, ?, ?)",
                ocorrenciaCliente.getClienteId(),
                ocorrenciaCliente.getLocacaoId(),
                ocorrenciaCliente.getTipo(),
                ocorrenciaCliente.getDescricao(),
                ocorrenciaCliente.getDataHora());
        ocorrenciaCliente.setId(id);
        return id;
    }

    @Override
    public void atualizar(OcorrenciaCliente ocorrenciaCliente) {
        this.executar("UPDATE ocorrencia_cliente SET cliente_id = ?, locacao_id = ?, tipo = ?, descricao = ?, data_hora = ? WHERE id = ?",
                ocorrenciaCliente.getClienteId(),
                ocorrenciaCliente.getLocacaoId(),
                ocorrenciaCliente.getTipo(),
                ocorrenciaCliente.getDescricao(),
                ocorrenciaCliente.getDataHora(),
                ocorrenciaCliente.getId());
    }

    @Override
    public Optional<OcorrenciaCliente> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<OcorrenciaCliente> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM ocorrencia_cliente WHERE id = ?", id);
    }

    @Override
    public List<OcorrenciaCliente> listarPorCliente(Long clienteId) {
        return this.consultar(SELECT + " WHERE cliente_id = ? ORDER BY data_hora DESC", this::mapear, clienteId);
    }

    @Override
    public long contarNegativasPorCliente(Long clienteId) {
        return this.consultarNumero("SELECT COUNT(*) FROM ocorrencia_cliente WHERE cliente_id = ? AND tipo IN ('ACIDENTE', 'PAGAMENTO')", clienteId);
    }

    @Override
    public List<OcorrenciaCliente> listarPorLocacaoETipo(Long locacaoId, TipoOcorrencia tipo) {
        return this.consultar(SELECT + " WHERE locacao_id = ? AND tipo = ? ORDER BY data_hora DESC, id DESC", this::mapear, locacaoId, tipo);
    }

    /**
     * Converte a linha corrente do resultado em um {@link OcorrenciaCliente}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    OcorrenciaCliente mapear(ResultSet rs) throws SQLException {
        OcorrenciaCliente ocorrenciaCliente = new OcorrenciaCliente();
        ocorrenciaCliente.setId(lerLong(rs, "id"));
        ocorrenciaCliente.setClienteId(lerLong(rs, "cliente_id"));
        ocorrenciaCliente.setLocacaoId(lerLong(rs, "locacao_id"));
        ocorrenciaCliente.setTipo(lerEnum(rs, "tipo", TipoOcorrencia.class));
        ocorrenciaCliente.setDescricao(rs.getString("descricao"));
        ocorrenciaCliente.setDataHora(lerDataHora(rs, "data_hora"));
        return ocorrenciaCliente;
    }
}
