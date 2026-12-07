package br.cefet.vocealuga.model.data.dao.mysql.admin;

import br.cefet.vocealuga.model.data.dao.admin.FuncionarioDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.admin.Funcionario;
import br.cefet.vocealuga.model.dto.enums.PapelFuncionario;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link FuncionarioDAO} para MySQL.
 */
public class FuncionarioDAOMySQL extends DAOMySQL implements FuncionarioDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, filial_id, nome, papel, ativo, login, senha_hash FROM funcionario";

    @Override
    public Long inserir(Funcionario funcionario) {
        Long id = this.inserirRetornandoId("INSERT INTO funcionario (filial_id, nome, papel, ativo, login, senha_hash) VALUES (?, ?, ?, ?, ?, ?)",
                funcionario.getFilialId(),
                funcionario.getNome(),
                funcionario.getPapel(),
                funcionario.getAtivo(),
                funcionario.getLogin(),
                funcionario.getSenhaHash());
        funcionario.setId(id);
        return id;
    }

    @Override
    public void atualizar(Funcionario funcionario) {
        this.executar("UPDATE funcionario SET filial_id = ?, nome = ?, papel = ?, ativo = ?, login = ?, senha_hash = ? WHERE id = ?",
                funcionario.getFilialId(),
                funcionario.getNome(),
                funcionario.getPapel(),
                funcionario.getAtivo(),
                funcionario.getLogin(),
                funcionario.getSenhaHash(),
                funcionario.getId());
    }

    @Override
    public Optional<Funcionario> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<Funcionario> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM funcionario WHERE id = ?", id);
    }

    @Override
    public Optional<Funcionario> buscarPorLogin(String login) {
        return this.consultarUm(SELECT + " WHERE login = ?", this::mapear, login);
    }

    /**
     * Converte a linha corrente do resultado em um {@link Funcionario}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    Funcionario mapear(ResultSet rs) throws SQLException {
        Funcionario funcionario = new Funcionario();
        funcionario.setId(lerLong(rs, "id"));
        funcionario.setFilialId(lerLong(rs, "filial_id"));
        funcionario.setNome(rs.getString("nome"));
        funcionario.setPapel(lerEnum(rs, "papel", PapelFuncionario.class));
        funcionario.setAtivo(lerBoolean(rs, "ativo"));
        funcionario.setLogin(rs.getString("login"));
        funcionario.setSenhaHash(rs.getString("senha_hash"));
        return funcionario;
    }
}
