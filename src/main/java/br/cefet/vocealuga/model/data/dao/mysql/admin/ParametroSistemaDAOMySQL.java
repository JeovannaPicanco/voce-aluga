package br.cefet.vocealuga.model.data.dao.mysql.admin;

import br.cefet.vocealuga.model.data.dao.admin.ParametroSistemaDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.admin.ParametroSistema;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link ParametroSistemaDAO} para MySQL.
 */
public class ParametroSistemaDAOMySQL extends DAOMySQL implements ParametroSistemaDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT chave, valor, descricao FROM parametro_sistema";

    @Override
    public void inserir(ParametroSistema parametroSistema) {
        this.executar("INSERT INTO parametro_sistema (chave, valor, descricao) VALUES (?, ?, ?)",
                parametroSistema.getChave(),
                parametroSistema.getValor(),
                parametroSistema.getDescricao());
    }

    @Override
    public void atualizar(ParametroSistema parametroSistema) {
        this.executar("UPDATE parametro_sistema SET valor = ?, descricao = ? WHERE chave = ?",
                parametroSistema.getValor(),
                parametroSistema.getDescricao(),
                parametroSistema.getChave());
    }

    @Override
    public Optional<ParametroSistema> buscarPorChave(String chave) {
        return this.consultarUm(SELECT + " WHERE chave = ?", this::mapear, chave);
    }

    @Override
    public List<ParametroSistema> listarTodos() {
        return this.consultar(SELECT + " ORDER BY chave", this::mapear);
    }

    @Override
    public void excluir(String chave) {
        this.executar("DELETE FROM parametro_sistema WHERE chave = ?", chave);
    }

    /**
     * Converte a linha corrente do resultado em um {@link ParametroSistema}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    ParametroSistema mapear(ResultSet rs) throws SQLException {
        ParametroSistema parametroSistema = new ParametroSistema();
        parametroSistema.setChave(rs.getString("chave"));
        parametroSistema.setValor(rs.getString("valor"));
        parametroSistema.setDescricao(rs.getString("descricao"));
        return parametroSistema;
    }
}
