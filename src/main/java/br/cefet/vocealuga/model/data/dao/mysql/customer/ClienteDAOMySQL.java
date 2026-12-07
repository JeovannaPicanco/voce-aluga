package br.cefet.vocealuga.model.data.dao.mysql.customer;

import br.cefet.vocealuga.model.data.dao.customer.ClienteDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.customer.Cliente;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link ClienteDAO} para MySQL.
 */
public class ClienteDAOMySQL extends DAOMySQL implements ClienteDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, nome, cpf, data_nascimento, email, telefone FROM cliente";

    @Override
    public Long inserir(Cliente cliente) {
        Long id = this.inserirRetornandoId("INSERT INTO cliente (nome, cpf, data_nascimento, email, telefone) VALUES (?, ?, ?, ?, ?)",
                cliente.getNome(),
                cliente.getCpf(),
                cliente.getDataNascimento(),
                cliente.getEmail(),
                cliente.getTelefone());
        cliente.setId(id);
        return id;
    }

    @Override
    public void atualizar(Cliente cliente) {
        this.executar("UPDATE cliente SET nome = ?, cpf = ?, data_nascimento = ?, email = ?, telefone = ? WHERE id = ?",
                cliente.getNome(),
                cliente.getCpf(),
                cliente.getDataNascimento(),
                cliente.getEmail(),
                cliente.getTelefone(),
                cliente.getId());
    }

    @Override
    public Optional<Cliente> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<Cliente> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM cliente WHERE id = ?", id);
    }

    @Override
    public Optional<Cliente> buscarPorCpf(String cpf) {
        return this.consultarUm(SELECT + " WHERE cpf = ?", this::mapear, cpf);
    }

    @Override
    public List<Cliente> pesquisar(String texto) {
        String filtro = "%" + (texto == null ? "" : texto.trim()) + "%";
        return this.consultar(SELECT + " WHERE nome LIKE ? OR cpf LIKE ? ORDER BY nome", this::mapear, filtro, filtro);
    }

    /**
     * Converte a linha corrente do resultado em um {@link Cliente}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    Cliente mapear(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente();
        cliente.setId(lerLong(rs, "id"));
        cliente.setNome(rs.getString("nome"));
        cliente.setCpf(rs.getString("cpf"));
        cliente.setDataNascimento(lerData(rs, "data_nascimento"));
        cliente.setEmail(rs.getString("email"));
        cliente.setTelefone(rs.getString("telefone"));
        return cliente;
    }
}
