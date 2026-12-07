package br.cefet.vocealuga.model.data.dao.mysql.fleet;

import br.cefet.vocealuga.model.data.dao.fleet.GrupoCarroDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.fleet.GrupoCarro;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link GrupoCarroDAO} para MySQL.
 */
public class GrupoCarroDAOMySQL extends DAOMySQL implements GrupoCarroDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, codigo, ordem_upgrade, descricao, tarifa_diaria, tarifa_hora FROM grupo_carro";

    @Override
    public Long inserir(GrupoCarro grupoCarro) {
        Long id = this.inserirRetornandoId("INSERT INTO grupo_carro (codigo, ordem_upgrade, descricao, tarifa_diaria, tarifa_hora) VALUES (?, ?, ?, ?, ?)",
                grupoCarro.getCodigo(),
                grupoCarro.getOrdemUpgrade(),
                grupoCarro.getDescricao(),
                grupoCarro.getTarifaDiaria(),
                grupoCarro.getTarifaHora());
        grupoCarro.setId(id);
        return id;
    }

    @Override
    public void atualizar(GrupoCarro grupoCarro) {
        this.executar("UPDATE grupo_carro SET codigo = ?, ordem_upgrade = ?, descricao = ?, tarifa_diaria = ?, tarifa_hora = ? WHERE id = ?",
                grupoCarro.getCodigo(),
                grupoCarro.getOrdemUpgrade(),
                grupoCarro.getDescricao(),
                grupoCarro.getTarifaDiaria(),
                grupoCarro.getTarifaHora(),
                grupoCarro.getId());
    }

    @Override
    public Optional<GrupoCarro> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<GrupoCarro> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM grupo_carro WHERE id = ?", id);
    }

    @Override
    public Optional<GrupoCarro> buscarPorCodigo(String codigo) {
        return this.consultarUm(SELECT + " WHERE codigo = ?", this::mapear, codigo);
    }

    @Override
    public List<GrupoCarro> listarPorOrdemUpgrade() {
        return this.consultar(SELECT + " ORDER BY ordem_upgrade", this::mapear);
    }

    /**
     * Converte a linha corrente do resultado em um {@link GrupoCarro}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    GrupoCarro mapear(ResultSet rs) throws SQLException {
        GrupoCarro grupoCarro = new GrupoCarro();
        grupoCarro.setId(lerLong(rs, "id"));
        grupoCarro.setCodigo(rs.getString("codigo"));
        grupoCarro.setOrdemUpgrade(lerInteger(rs, "ordem_upgrade"));
        grupoCarro.setDescricao(rs.getString("descricao"));
        grupoCarro.setTarifaDiaria(rs.getBigDecimal("tarifa_diaria"));
        grupoCarro.setTarifaHora(rs.getBigDecimal("tarifa_hora"));
        return grupoCarro;
    }
}
