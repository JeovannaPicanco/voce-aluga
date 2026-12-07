package br.cefet.vocealuga.model.data.dao.mysql.fleet;

import br.cefet.vocealuga.model.data.dao.fleet.EstacaoServicoDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.fleet.EstacaoServico;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link EstacaoServicoDAO} para MySQL.
 */
public class EstacaoServicoDAOMySQL extends DAOMySQL implements EstacaoServicoDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, nome, ativa FROM estacao_servico";

    @Override
    public Long inserir(EstacaoServico estacaoServico) {
        Long id = this.inserirRetornandoId("INSERT INTO estacao_servico (nome, ativa) VALUES (?, ?)",
                estacaoServico.getNome(),
                estacaoServico.getAtiva());
        estacaoServico.setId(id);
        return id;
    }

    @Override
    public void atualizar(EstacaoServico estacaoServico) {
        this.executar("UPDATE estacao_servico SET nome = ?, ativa = ? WHERE id = ?",
                estacaoServico.getNome(),
                estacaoServico.getAtiva(),
                estacaoServico.getId());
    }

    @Override
    public Optional<EstacaoServico> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<EstacaoServico> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM estacao_servico WHERE id = ?", id);
    }

    @Override
    public List<EstacaoServico> listarAtivasQueAtendemFilial(Long filialId) {
        return this.consultar(SELECT + " WHERE ativa = TRUE AND id IN (SELECT estacao_servico_id FROM estacao_servico_filial WHERE filial_id = ?)"
                + " ORDER BY nome", this::mapear, filialId);
    }

    /**
     * Converte a linha corrente do resultado em um {@link EstacaoServico}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    EstacaoServico mapear(ResultSet rs) throws SQLException {
        EstacaoServico estacaoServico = new EstacaoServico();
        estacaoServico.setId(lerLong(rs, "id"));
        estacaoServico.setNome(rs.getString("nome"));
        estacaoServico.setAtiva(lerBoolean(rs, "ativa"));
        return estacaoServico;
    }
}
