package br.cefet.vocealuga.model.data.dao.mysql.fleet;

import br.cefet.vocealuga.model.data.dao.fleet.EstacaoServicoFilialDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.fleet.EstacaoServicoFilial;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link EstacaoServicoFilialDAO} para MySQL.
 */
public class EstacaoServicoFilialDAOMySQL extends DAOMySQL implements EstacaoServicoFilialDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT estacao_servico_id, filial_id FROM estacao_servico_filial";

    @Override
    public void inserir(EstacaoServicoFilial estacaoServicoFilial) {
        this.executar("INSERT INTO estacao_servico_filial (estacao_servico_id, filial_id) VALUES (?, ?)",
                estacaoServicoFilial.getEstacaoServicoId(), estacaoServicoFilial.getFilialId());
    }

    @Override
    public Optional<EstacaoServicoFilial> buscar(Long estacaoServicoId, Long filialId) {
        return this.consultarUm(SELECT + " WHERE estacao_servico_id = ? AND filial_id = ?", this::mapear, estacaoServicoId, filialId);
    }

    @Override
    public List<EstacaoServicoFilial> listarTodos() {
        return this.consultar(SELECT, this::mapear);
    }

    @Override
    public List<EstacaoServicoFilial> listarPorEstacaoServicoId(Long estacaoServicoId) {
        return this.consultar(SELECT + " WHERE estacao_servico_id = ?", this::mapear, estacaoServicoId);
    }

    @Override
    public void excluir(Long estacaoServicoId, Long filialId) {
        this.executar("DELETE FROM estacao_servico_filial WHERE estacao_servico_id = ? AND filial_id = ?", estacaoServicoId, filialId);
    }

    /**
     * Converte a linha corrente do resultado em um {@link EstacaoServicoFilial}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    EstacaoServicoFilial mapear(ResultSet rs) throws SQLException {
        EstacaoServicoFilial estacaoServicoFilial = new EstacaoServicoFilial();
        estacaoServicoFilial.setEstacaoServicoId(lerLong(rs, "estacao_servico_id"));
        estacaoServicoFilial.setFilialId(lerLong(rs, "filial_id"));
        return estacaoServicoFilial;
    }
}
