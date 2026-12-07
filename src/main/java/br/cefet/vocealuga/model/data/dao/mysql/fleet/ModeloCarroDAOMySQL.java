package br.cefet.vocealuga.model.data.dao.mysql.fleet;

import br.cefet.vocealuga.model.data.dao.fleet.ModeloCarroDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.fleet.ModeloCarro;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link ModeloCarroDAO} para MySQL.
 */
public class ModeloCarroDAOMySQL extends DAOMySQL implements ModeloCarroDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, grupo_carro_id, nome, compra_autorizada FROM modelo_carro";

    @Override
    public Long inserir(ModeloCarro modeloCarro) {
        Long id = this.inserirRetornandoId("INSERT INTO modelo_carro (grupo_carro_id, nome, compra_autorizada) VALUES (?, ?, ?)",
                modeloCarro.getGrupoCarroId(),
                modeloCarro.getNome(),
                modeloCarro.getCompraAutorizada());
        modeloCarro.setId(id);
        return id;
    }

    @Override
    public void atualizar(ModeloCarro modeloCarro) {
        this.executar("UPDATE modelo_carro SET grupo_carro_id = ?, nome = ?, compra_autorizada = ? WHERE id = ?",
                modeloCarro.getGrupoCarroId(),
                modeloCarro.getNome(),
                modeloCarro.getCompraAutorizada(),
                modeloCarro.getId());
    }

    @Override
    public Optional<ModeloCarro> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<ModeloCarro> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM modelo_carro WHERE id = ?", id);
    }

    @Override
    public List<ModeloCarro> listarPorGrupo(Long grupoCarroId) {
        return this.consultar(SELECT + " WHERE grupo_carro_id = ? ORDER BY nome", this::mapear, grupoCarroId);
    }

    /**
     * Converte a linha corrente do resultado em um {@link ModeloCarro}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    ModeloCarro mapear(ResultSet rs) throws SQLException {
        ModeloCarro modeloCarro = new ModeloCarro();
        modeloCarro.setId(lerLong(rs, "id"));
        modeloCarro.setGrupoCarroId(lerLong(rs, "grupo_carro_id"));
        modeloCarro.setNome(rs.getString("nome"));
        modeloCarro.setCompraAutorizada(lerBoolean(rs, "compra_autorizada"));
        return modeloCarro;
    }
}
