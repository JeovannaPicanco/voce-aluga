package br.cefet.vocealuga.model.data.dao.mysql.finance;

import br.cefet.vocealuga.model.data.dao.finance.ClienteFidelidadeDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.enums.StatusClienteFidelidade;
import br.cefet.vocealuga.model.dto.finance.ClienteFidelidade;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link ClienteFidelidadeDAO} para MySQL.
 */
public class ClienteFidelidadeDAOMySQL extends DAOMySQL implements ClienteFidelidadeDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, cliente_id, programa_fidelidade_id, qualificado_em, status FROM cliente_fidelidade";

    @Override
    public Long inserir(ClienteFidelidade clienteFidelidade) {
        Long id = this.inserirRetornandoId("INSERT INTO cliente_fidelidade (cliente_id, programa_fidelidade_id, qualificado_em, status) VALUES (?, ?, ?, ?)",
                clienteFidelidade.getClienteId(),
                clienteFidelidade.getProgramaFidelidadeId(),
                clienteFidelidade.getQualificadoEm(),
                clienteFidelidade.getStatus());
        clienteFidelidade.setId(id);
        return id;
    }

    @Override
    public void atualizar(ClienteFidelidade clienteFidelidade) {
        this.executar("UPDATE cliente_fidelidade SET cliente_id = ?, programa_fidelidade_id = ?, qualificado_em = ?, status = ? WHERE id = ?",
                clienteFidelidade.getClienteId(),
                clienteFidelidade.getProgramaFidelidadeId(),
                clienteFidelidade.getQualificadoEm(),
                clienteFidelidade.getStatus(),
                clienteFidelidade.getId());
    }

    @Override
    public Optional<ClienteFidelidade> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<ClienteFidelidade> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM cliente_fidelidade WHERE id = ?", id);
    }

    @Override
    public Optional<ClienteFidelidade> buscarAtivaPorCliente(Long clienteId) {
        return this.consultarUm(SELECT + " WHERE cliente_id = ? AND status = 'ATIVO'", this::mapear, clienteId);
    }

    @Override
    public Optional<ClienteFidelidade> buscarPorClienteEPrograma(Long clienteId, Long programaFidelidadeId) {
        return this.consultarUm(SELECT + " WHERE cliente_id = ? AND programa_fidelidade_id = ?", this::mapear, clienteId, programaFidelidadeId);
    }

    /**
     * Converte a linha corrente do resultado em um {@link ClienteFidelidade}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    ClienteFidelidade mapear(ResultSet rs) throws SQLException {
        ClienteFidelidade clienteFidelidade = new ClienteFidelidade();
        clienteFidelidade.setId(lerLong(rs, "id"));
        clienteFidelidade.setClienteId(lerLong(rs, "cliente_id"));
        clienteFidelidade.setProgramaFidelidadeId(lerLong(rs, "programa_fidelidade_id"));
        clienteFidelidade.setQualificadoEm(lerDataHora(rs, "qualificado_em"));
        clienteFidelidade.setStatus(lerEnum(rs, "status", StatusClienteFidelidade.class));
        return clienteFidelidade;
    }
}
