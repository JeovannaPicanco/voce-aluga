package br.cefet.vocealuga.model.data.dao.mysql.fleet;

import br.cefet.vocealuga.model.data.dao.fleet.SolicitacaoCarroDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.enums.StatusSolicitacaoCarro;
import br.cefet.vocealuga.model.dto.fleet.SolicitacaoCarro;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link SolicitacaoCarroDAO} para MySQL.
 */
public class SolicitacaoCarroDAOMySQL extends DAOMySQL implements SolicitacaoCarroDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, filial_solicitante_id, grupo_carro_id, gerente_id, quantidade, solicitada_em, status, justificativa FROM solicitacao_carro";

    @Override
    public Long inserir(SolicitacaoCarro solicitacaoCarro) {
        Long id = this.inserirRetornandoId("INSERT INTO solicitacao_carro (filial_solicitante_id, grupo_carro_id, gerente_id, quantidade, solicitada_em, status, justificativa) VALUES (?, ?, ?, ?, ?, ?, ?)",
                solicitacaoCarro.getFilialSolicitanteId(),
                solicitacaoCarro.getGrupoCarroId(),
                solicitacaoCarro.getGerenteId(),
                solicitacaoCarro.getQuantidade(),
                solicitacaoCarro.getSolicitadaEm(),
                solicitacaoCarro.getStatus(),
                solicitacaoCarro.getJustificativa());
        solicitacaoCarro.setId(id);
        return id;
    }

    @Override
    public void atualizar(SolicitacaoCarro solicitacaoCarro) {
        this.executar("UPDATE solicitacao_carro SET filial_solicitante_id = ?, grupo_carro_id = ?, gerente_id = ?, quantidade = ?, solicitada_em = ?, status = ?, justificativa = ? WHERE id = ?",
                solicitacaoCarro.getFilialSolicitanteId(),
                solicitacaoCarro.getGrupoCarroId(),
                solicitacaoCarro.getGerenteId(),
                solicitacaoCarro.getQuantidade(),
                solicitacaoCarro.getSolicitadaEm(),
                solicitacaoCarro.getStatus(),
                solicitacaoCarro.getJustificativa(),
                solicitacaoCarro.getId());
    }

    @Override
    public Optional<SolicitacaoCarro> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<SolicitacaoCarro> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM solicitacao_carro WHERE id = ?", id);
    }

    /**
     * Converte a linha corrente do resultado em um {@link SolicitacaoCarro}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    SolicitacaoCarro mapear(ResultSet rs) throws SQLException {
        SolicitacaoCarro solicitacaoCarro = new SolicitacaoCarro();
        solicitacaoCarro.setId(lerLong(rs, "id"));
        solicitacaoCarro.setFilialSolicitanteId(lerLong(rs, "filial_solicitante_id"));
        solicitacaoCarro.setGrupoCarroId(lerLong(rs, "grupo_carro_id"));
        solicitacaoCarro.setGerenteId(lerLong(rs, "gerente_id"));
        solicitacaoCarro.setQuantidade(lerInteger(rs, "quantidade"));
        solicitacaoCarro.setSolicitadaEm(lerDataHora(rs, "solicitada_em"));
        solicitacaoCarro.setStatus(lerEnum(rs, "status", StatusSolicitacaoCarro.class));
        solicitacaoCarro.setJustificativa(rs.getString("justificativa"));
        return solicitacaoCarro;
    }
}
