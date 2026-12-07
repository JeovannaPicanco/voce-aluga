package br.cefet.vocealuga.model.data.dao.mysql.admin;

import br.cefet.vocealuga.model.data.dao.admin.FilialGrupoCotaDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.admin.FilialGrupoCota;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link FilialGrupoCotaDAO} para MySQL.
 */
public class FilialGrupoCotaDAOMySQL extends DAOMySQL implements FilialGrupoCotaDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT filial_id, grupo_carro_id, cota FROM filial_grupo_cota";

    @Override
    public void inserir(FilialGrupoCota filialGrupoCota) {
        this.executar("INSERT INTO filial_grupo_cota (filial_id, grupo_carro_id, cota) VALUES (?, ?, ?)",
                filialGrupoCota.getFilialId(), filialGrupoCota.getGrupoCarroId(), filialGrupoCota.getCota());
    }

    @Override
    public Optional<FilialGrupoCota> buscar(Long filialId, Long grupoCarroId) {
        return this.consultarUm(SELECT + " WHERE filial_id = ? AND grupo_carro_id = ?", this::mapear, filialId, grupoCarroId);
    }

    @Override
    public List<FilialGrupoCota> listarTodos() {
        return this.consultar(SELECT, this::mapear);
    }

    @Override
    public List<FilialGrupoCota> listarPorFilialId(Long filialId) {
        return this.consultar(SELECT + " WHERE filial_id = ?", this::mapear, filialId);
    }

    @Override
    public void excluir(Long filialId, Long grupoCarroId) {
        this.executar("DELETE FROM filial_grupo_cota WHERE filial_id = ? AND grupo_carro_id = ?", filialId, grupoCarroId);
    }

    @Override
    public void atualizar(FilialGrupoCota filialGrupoCota) {
        this.executar("UPDATE filial_grupo_cota SET cota = ? WHERE filial_id = ? AND grupo_carro_id = ?",
                filialGrupoCota.getCota(), filialGrupoCota.getFilialId(), filialGrupoCota.getGrupoCarroId());
    }

    /**
     * Converte a linha corrente do resultado em um {@link FilialGrupoCota}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    FilialGrupoCota mapear(ResultSet rs) throws SQLException {
        FilialGrupoCota filialGrupoCota = new FilialGrupoCota();
        filialGrupoCota.setFilialId(lerLong(rs, "filial_id"));
        filialGrupoCota.setGrupoCarroId(lerLong(rs, "grupo_carro_id"));
        filialGrupoCota.setCota(lerInteger(rs, "cota"));
        return filialGrupoCota;
    }
}
