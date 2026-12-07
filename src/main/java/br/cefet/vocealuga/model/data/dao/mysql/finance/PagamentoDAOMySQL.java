package br.cefet.vocealuga.model.data.dao.mysql.finance;

import br.cefet.vocealuga.model.data.dao.finance.PagamentoDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.enums.FormaPagamento;
import br.cefet.vocealuga.model.dto.enums.StatusPagamento;
import br.cefet.vocealuga.model.dto.finance.Pagamento;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link PagamentoDAO} para MySQL.
 */
public class PagamentoDAOMySQL extends DAOMySQL implements PagamentoDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, nota_fiscal_id, cliente_id, cartao_credito_id, forma, valor, pago_em, status FROM pagamento";

    @Override
    public Long inserir(Pagamento pagamento) {
        Long id = this.inserirRetornandoId("INSERT INTO pagamento (nota_fiscal_id, cliente_id, cartao_credito_id, forma, valor, pago_em, status) VALUES (?, ?, ?, ?, ?, ?, ?)",
                pagamento.getNotaFiscalId(),
                pagamento.getClienteId(),
                pagamento.getCartaoCreditoId(),
                pagamento.getForma(),
                pagamento.getValor(),
                pagamento.getPagoEm(),
                pagamento.getStatus());
        pagamento.setId(id);
        return id;
    }

    @Override
    public void atualizar(Pagamento pagamento) {
        this.executar("UPDATE pagamento SET nota_fiscal_id = ?, cliente_id = ?, cartao_credito_id = ?, forma = ?, valor = ?, pago_em = ?, status = ? WHERE id = ?",
                pagamento.getNotaFiscalId(),
                pagamento.getClienteId(),
                pagamento.getCartaoCreditoId(),
                pagamento.getForma(),
                pagamento.getValor(),
                pagamento.getPagoEm(),
                pagamento.getStatus(),
                pagamento.getId());
    }

    @Override
    public Optional<Pagamento> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<Pagamento> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM pagamento WHERE id = ?", id);
    }

    @Override
    public List<Pagamento> listarPorNotaFiscal(Long notaFiscalId) {
        return this.consultar(SELECT + " WHERE nota_fiscal_id = ? ORDER BY id", this::mapear, notaFiscalId);
    }

    /**
     * Converte a linha corrente do resultado em um {@link Pagamento}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    Pagamento mapear(ResultSet rs) throws SQLException {
        Pagamento pagamento = new Pagamento();
        pagamento.setId(lerLong(rs, "id"));
        pagamento.setNotaFiscalId(lerLong(rs, "nota_fiscal_id"));
        pagamento.setClienteId(lerLong(rs, "cliente_id"));
        pagamento.setCartaoCreditoId(lerLong(rs, "cartao_credito_id"));
        pagamento.setForma(lerEnum(rs, "forma", FormaPagamento.class));
        pagamento.setValor(rs.getBigDecimal("valor"));
        pagamento.setPagoEm(lerDataHora(rs, "pago_em"));
        pagamento.setStatus(lerEnum(rs, "status", StatusPagamento.class));
        return pagamento;
    }
}
