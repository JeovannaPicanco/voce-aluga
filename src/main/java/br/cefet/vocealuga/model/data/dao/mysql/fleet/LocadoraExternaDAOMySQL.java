package br.cefet.vocealuga.model.data.dao.mysql.fleet;

import br.cefet.vocealuga.model.data.dao.fleet.LocadoraExternaDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.fleet.LocadoraExterna;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link LocadoraExternaDAO} para MySQL.
 */
public class LocadoraExternaDAOMySQL extends DAOMySQL implements LocadoraExternaDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, nome, cnpj FROM locadora_externa";

    @Override
    public Long inserir(LocadoraExterna locadoraExterna) {
        Long id = this.inserirRetornandoId("INSERT INTO locadora_externa (nome, cnpj) VALUES (?, ?)",
                locadoraExterna.getNome(),
                locadoraExterna.getCnpj());
        locadoraExterna.setId(id);
        return id;
    }

    @Override
    public void atualizar(LocadoraExterna locadoraExterna) {
        this.executar("UPDATE locadora_externa SET nome = ?, cnpj = ? WHERE id = ?",
                locadoraExterna.getNome(),
                locadoraExterna.getCnpj(),
                locadoraExterna.getId());
    }

    @Override
    public Optional<LocadoraExterna> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<LocadoraExterna> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM locadora_externa WHERE id = ?", id);
    }

    /**
     * Converte a linha corrente do resultado em um {@link LocadoraExterna}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    LocadoraExterna mapear(ResultSet rs) throws SQLException {
        LocadoraExterna locadoraExterna = new LocadoraExterna();
        locadoraExterna.setId(lerLong(rs, "id"));
        locadoraExterna.setNome(rs.getString("nome"));
        locadoraExterna.setCnpj(rs.getString("cnpj"));
        return locadoraExterna;
    }
}
