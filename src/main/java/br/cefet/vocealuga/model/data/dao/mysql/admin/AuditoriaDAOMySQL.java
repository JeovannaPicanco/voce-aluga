package br.cefet.vocealuga.model.data.dao.mysql.admin;

import br.cefet.vocealuga.model.data.dao.admin.AuditoriaDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.admin.Auditoria;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link AuditoriaDAO} para MySQL.
 */
public class AuditoriaDAOMySQL extends DAOMySQL implements AuditoriaDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, funcionario_id, operacao, entidade, entidade_id, detalhe, realizada_em FROM auditoria";

    @Override
    public Long inserir(Auditoria auditoria) {
        Long id = this.inserirRetornandoId("INSERT INTO auditoria (funcionario_id, operacao, entidade, entidade_id, detalhe, realizada_em) VALUES (?, ?, ?, ?, ?, ?)",
                auditoria.getFuncionarioId(),
                auditoria.getOperacao(),
                auditoria.getEntidade(),
                auditoria.getEntidadeId(),
                auditoria.getDetalhe(),
                auditoria.getRealizadaEm());
        auditoria.setId(id);
        return id;
    }

    @Override
    public void atualizar(Auditoria auditoria) {
        this.executar("UPDATE auditoria SET funcionario_id = ?, operacao = ?, entidade = ?, entidade_id = ?, detalhe = ?, realizada_em = ? WHERE id = ?",
                auditoria.getFuncionarioId(),
                auditoria.getOperacao(),
                auditoria.getEntidade(),
                auditoria.getEntidadeId(),
                auditoria.getDetalhe(),
                auditoria.getRealizadaEm(),
                auditoria.getId());
    }

    @Override
    public Optional<Auditoria> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<Auditoria> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM auditoria WHERE id = ?", id);
    }

    /**
     * Converte a linha corrente do resultado em um {@link Auditoria}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    Auditoria mapear(ResultSet rs) throws SQLException {
        Auditoria auditoria = new Auditoria();
        auditoria.setId(lerLong(rs, "id"));
        auditoria.setFuncionarioId(lerLong(rs, "funcionario_id"));
        auditoria.setOperacao(rs.getString("operacao"));
        auditoria.setEntidade(rs.getString("entidade"));
        auditoria.setEntidadeId(lerLong(rs, "entidade_id"));
        auditoria.setDetalhe(rs.getString("detalhe"));
        auditoria.setRealizadaEm(lerDataHora(rs, "realizada_em"));
        return auditoria;
    }
}
