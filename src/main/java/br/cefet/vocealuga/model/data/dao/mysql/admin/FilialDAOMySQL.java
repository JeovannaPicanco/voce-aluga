package br.cefet.vocealuga.model.data.dao.mysql.admin;

import br.cefet.vocealuga.model.data.dao.admin.FilialDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.admin.Filial;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link FilialDAO} para MySQL.
 */
public class FilialDAOMySQL extends DAOMySQL implements FilialDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, nome, cidade, pais, ativa FROM filial";

    @Override
    public Long inserir(Filial filial) {
        Long id = this.inserirRetornandoId("INSERT INTO filial (nome, cidade, pais, ativa) VALUES (?, ?, ?, ?)",
                filial.getNome(),
                filial.getCidade(),
                filial.getPais(),
                filial.getAtiva());
        filial.setId(id);
        return id;
    }

    @Override
    public void atualizar(Filial filial) {
        this.executar("UPDATE filial SET nome = ?, cidade = ?, pais = ?, ativa = ? WHERE id = ?",
                filial.getNome(),
                filial.getCidade(),
                filial.getPais(),
                filial.getAtiva(),
                filial.getId());
    }

    @Override
    public Optional<Filial> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<Filial> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM filial WHERE id = ?", id);
    }

    /**
     * Converte a linha corrente do resultado em um {@link Filial}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    Filial mapear(ResultSet rs) throws SQLException {
        Filial filial = new Filial();
        filial.setId(lerLong(rs, "id"));
        filial.setNome(rs.getString("nome"));
        filial.setCidade(rs.getString("cidade"));
        filial.setPais(rs.getString("pais"));
        filial.setAtiva(lerBoolean(rs, "ativa"));
        return filial;
    }
}
