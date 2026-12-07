package br.cefet.vocealuga.model.data.dao.mysql.customer;

import br.cefet.vocealuga.model.data.dao.customer.CartaoCreditoDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.customer.CartaoCredito;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link CartaoCreditoDAO} para MySQL.
 */
public class CartaoCreditoDAOMySQL extends DAOMySQL implements CartaoCreditoDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, cliente_id, token_referencia, ultimos_quatro, bandeira, validade_mes, validade_ano FROM cartao_credito";

    @Override
    public Long inserir(CartaoCredito cartaoCredito) {
        Long id = this.inserirRetornandoId("INSERT INTO cartao_credito (cliente_id, token_referencia, ultimos_quatro, bandeira, validade_mes, validade_ano) VALUES (?, ?, ?, ?, ?, ?)",
                cartaoCredito.getClienteId(),
                cartaoCredito.getTokenReferencia(),
                cartaoCredito.getUltimosQuatro(),
                cartaoCredito.getBandeira(),
                cartaoCredito.getValidadeMes(),
                cartaoCredito.getValidadeAno());
        cartaoCredito.setId(id);
        return id;
    }

    @Override
    public void atualizar(CartaoCredito cartaoCredito) {
        this.executar("UPDATE cartao_credito SET cliente_id = ?, token_referencia = ?, ultimos_quatro = ?, bandeira = ?, validade_mes = ?, validade_ano = ? WHERE id = ?",
                cartaoCredito.getClienteId(),
                cartaoCredito.getTokenReferencia(),
                cartaoCredito.getUltimosQuatro(),
                cartaoCredito.getBandeira(),
                cartaoCredito.getValidadeMes(),
                cartaoCredito.getValidadeAno(),
                cartaoCredito.getId());
    }

    @Override
    public Optional<CartaoCredito> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<CartaoCredito> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM cartao_credito WHERE id = ?", id);
    }

    @Override
    public List<CartaoCredito> listarPorCliente(Long clienteId) {
        return this.consultar(SELECT + " WHERE cliente_id = ? ORDER BY id", this::mapear, clienteId);
    }

    @Override
    public Optional<CartaoCredito> buscarPorToken(String token) {
        return this.consultarUm(SELECT + " WHERE token_referencia = ?", this::mapear, token);
    }

    /**
     * Converte a linha corrente do resultado em um {@link CartaoCredito}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    CartaoCredito mapear(ResultSet rs) throws SQLException {
        CartaoCredito cartaoCredito = new CartaoCredito();
        cartaoCredito.setId(lerLong(rs, "id"));
        cartaoCredito.setClienteId(lerLong(rs, "cliente_id"));
        cartaoCredito.setTokenReferencia(rs.getString("token_referencia"));
        cartaoCredito.setUltimosQuatro(rs.getString("ultimos_quatro"));
        cartaoCredito.setBandeira(rs.getString("bandeira"));
        cartaoCredito.setValidadeMes(lerInteger(rs, "validade_mes"));
        cartaoCredito.setValidadeAno(lerInteger(rs, "validade_ano"));
        return cartaoCredito;
    }
}
