package br.cefet.vocealuga.model.data.dao.mysql.fleet;

import br.cefet.vocealuga.model.data.dao.fleet.AtendimentoSolicitacaoCarroDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.fleet.AtendimentoSolicitacaoCarro;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link AtendimentoSolicitacaoCarroDAO} para MySQL.
 */
public class AtendimentoSolicitacaoCarroDAOMySQL extends DAOMySQL implements AtendimentoSolicitacaoCarroDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT solicitacao_carro_id, transferencia_carro_id FROM atendimento_solicitacao_carro";

    @Override
    public void inserir(AtendimentoSolicitacaoCarro atendimentoSolicitacaoCarro) {
        this.executar("INSERT INTO atendimento_solicitacao_carro (solicitacao_carro_id, transferencia_carro_id) VALUES (?, ?)",
                atendimentoSolicitacaoCarro.getSolicitacaoCarroId(), atendimentoSolicitacaoCarro.getTransferenciaCarroId());
    }

    @Override
    public Optional<AtendimentoSolicitacaoCarro> buscar(Long solicitacaoCarroId, Long transferenciaCarroId) {
        return this.consultarUm(SELECT + " WHERE solicitacao_carro_id = ? AND transferencia_carro_id = ?", this::mapear, solicitacaoCarroId, transferenciaCarroId);
    }

    @Override
    public List<AtendimentoSolicitacaoCarro> listarTodos() {
        return this.consultar(SELECT, this::mapear);
    }

    @Override
    public List<AtendimentoSolicitacaoCarro> listarPorSolicitacaoCarroId(Long solicitacaoCarroId) {
        return this.consultar(SELECT + " WHERE solicitacao_carro_id = ?", this::mapear, solicitacaoCarroId);
    }

    @Override
    public void excluir(Long solicitacaoCarroId, Long transferenciaCarroId) {
        this.executar("DELETE FROM atendimento_solicitacao_carro WHERE solicitacao_carro_id = ? AND transferencia_carro_id = ?", solicitacaoCarroId, transferenciaCarroId);
    }

    /**
     * Converte a linha corrente do resultado em um {@link AtendimentoSolicitacaoCarro}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    AtendimentoSolicitacaoCarro mapear(ResultSet rs) throws SQLException {
        AtendimentoSolicitacaoCarro atendimentoSolicitacaoCarro = new AtendimentoSolicitacaoCarro();
        atendimentoSolicitacaoCarro.setSolicitacaoCarroId(lerLong(rs, "solicitacao_carro_id"));
        atendimentoSolicitacaoCarro.setTransferenciaCarroId(lerLong(rs, "transferencia_carro_id"));
        return atendimentoSolicitacaoCarro;
    }
}
