package br.cefet.vocealuga.model.data.dao.mysql.customer;

import br.cefet.vocealuga.model.data.dao.customer.HabilitacaoDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.customer.Habilitacao;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link HabilitacaoDAO} para MySQL.
 */
public class HabilitacaoDAOMySQL extends DAOMySQL implements HabilitacaoDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, cliente_id, numero, categoria, data_primeira_habilitacao, data_validade, pais_emissor FROM habilitacao";

    @Override
    public Long inserir(Habilitacao habilitacao) {
        Long id = this.inserirRetornandoId("INSERT INTO habilitacao (cliente_id, numero, categoria, data_primeira_habilitacao, data_validade, pais_emissor) VALUES (?, ?, ?, ?, ?, ?)",
                habilitacao.getClienteId(),
                habilitacao.getNumero(),
                habilitacao.getCategoria(),
                habilitacao.getDataPrimeiraHabilitacao(),
                habilitacao.getDataValidade(),
                habilitacao.getPaisEmissor());
        habilitacao.setId(id);
        return id;
    }

    @Override
    public void atualizar(Habilitacao habilitacao) {
        this.executar("UPDATE habilitacao SET cliente_id = ?, numero = ?, categoria = ?, data_primeira_habilitacao = ?, data_validade = ?, pais_emissor = ? WHERE id = ?",
                habilitacao.getClienteId(),
                habilitacao.getNumero(),
                habilitacao.getCategoria(),
                habilitacao.getDataPrimeiraHabilitacao(),
                habilitacao.getDataValidade(),
                habilitacao.getPaisEmissor(),
                habilitacao.getId());
    }

    @Override
    public Optional<Habilitacao> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<Habilitacao> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM habilitacao WHERE id = ?", id);
    }

    @Override
    public List<Habilitacao> listarPorCliente(Long clienteId) {
        return this.consultar(SELECT + " WHERE cliente_id = ? ORDER BY id", this::mapear, clienteId);
    }

    @Override
    public Optional<Habilitacao> buscarPorPaisNumero(String paisEmissor, String numero) {
        return this.consultarUm(SELECT + " WHERE pais_emissor = ? AND numero = ?", this::mapear, paisEmissor, numero);
    }

    /**
     * Converte a linha corrente do resultado em um {@link Habilitacao}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    Habilitacao mapear(ResultSet rs) throws SQLException {
        Habilitacao habilitacao = new Habilitacao();
        habilitacao.setId(lerLong(rs, "id"));
        habilitacao.setClienteId(lerLong(rs, "cliente_id"));
        habilitacao.setNumero(rs.getString("numero"));
        habilitacao.setCategoria(rs.getString("categoria"));
        habilitacao.setDataPrimeiraHabilitacao(lerData(rs, "data_primeira_habilitacao"));
        habilitacao.setDataValidade(lerData(rs, "data_validade"));
        habilitacao.setPaisEmissor(rs.getString("pais_emissor"));
        return habilitacao;
    }
}
