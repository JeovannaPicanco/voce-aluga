package br.cefet.vocealuga.model.data.dao.mysql.finance;

import br.cefet.vocealuga.model.data.dao.finance.ProgramaFidelidadeDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.finance.ProgramaFidelidade;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link ProgramaFidelidadeDAO} para MySQL.
 */
public class ProgramaFidelidadeDAOMySQL extends DAOMySQL implements ProgramaFidelidadeDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, nome, locacoes_qualificacao, pontos_por_real, ativo FROM programa_fidelidade";

    @Override
    public Long inserir(ProgramaFidelidade programaFidelidade) {
        Long id = this.inserirRetornandoId("INSERT INTO programa_fidelidade (nome, locacoes_qualificacao, pontos_por_real, ativo) VALUES (?, ?, ?, ?)",
                programaFidelidade.getNome(),
                programaFidelidade.getLocacoesQualificacao(),
                programaFidelidade.getPontosPorReal(),
                programaFidelidade.getAtivo());
        programaFidelidade.setId(id);
        return id;
    }

    @Override
    public void atualizar(ProgramaFidelidade programaFidelidade) {
        this.executar("UPDATE programa_fidelidade SET nome = ?, locacoes_qualificacao = ?, pontos_por_real = ?, ativo = ? WHERE id = ?",
                programaFidelidade.getNome(),
                programaFidelidade.getLocacoesQualificacao(),
                programaFidelidade.getPontosPorReal(),
                programaFidelidade.getAtivo(),
                programaFidelidade.getId());
    }

    @Override
    public Optional<ProgramaFidelidade> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<ProgramaFidelidade> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM programa_fidelidade WHERE id = ?", id);
    }

    /**
     * Converte a linha corrente do resultado em um {@link ProgramaFidelidade}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    ProgramaFidelidade mapear(ResultSet rs) throws SQLException {
        ProgramaFidelidade programaFidelidade = new ProgramaFidelidade();
        programaFidelidade.setId(lerLong(rs, "id"));
        programaFidelidade.setNome(rs.getString("nome"));
        programaFidelidade.setLocacoesQualificacao(lerInteger(rs, "locacoes_qualificacao"));
        programaFidelidade.setPontosPorReal(rs.getBigDecimal("pontos_por_real"));
        programaFidelidade.setAtivo(lerBoolean(rs, "ativo"));
        return programaFidelidade;
    }
}
