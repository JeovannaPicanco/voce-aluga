package br.cefet.vocealuga.model.data.dao.mysql.finance;

import br.cefet.vocealuga.model.data.dao.finance.NotaFiscalDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.enums.StatusNotaFiscal;
import br.cefet.vocealuga.model.dto.finance.NotaFiscal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link NotaFiscalDAO} para MySQL.
 */
public class NotaFiscalDAOMySQL extends DAOMySQL implements NotaFiscalDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, locacao_id, numero, emitida_em, valor_total, status FROM nota_fiscal";

    @Override
    public Long inserir(NotaFiscal notaFiscal) {
        Long id = this.inserirRetornandoId("INSERT INTO nota_fiscal (locacao_id, numero, emitida_em, valor_total, status) VALUES (?, ?, ?, ?, ?)",
                notaFiscal.getLocacaoId(),
                notaFiscal.getNumero(),
                notaFiscal.getEmitidaEm(),
                notaFiscal.getValorTotal(),
                notaFiscal.getStatus());
        notaFiscal.setId(id);
        return id;
    }

    @Override
    public void atualizar(NotaFiscal notaFiscal) {
        this.executar("UPDATE nota_fiscal SET locacao_id = ?, numero = ?, emitida_em = ?, valor_total = ?, status = ? WHERE id = ?",
                notaFiscal.getLocacaoId(),
                notaFiscal.getNumero(),
                notaFiscal.getEmitidaEm(),
                notaFiscal.getValorTotal(),
                notaFiscal.getStatus(),
                notaFiscal.getId());
    }

    @Override
    public Optional<NotaFiscal> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<NotaFiscal> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM nota_fiscal WHERE id = ?", id);
    }

    @Override
    public Optional<NotaFiscal> buscarPorLocacao(Long locacaoId) {
        return this.consultarUm(SELECT + " WHERE locacao_id = ?", this::mapear, locacaoId);
    }

    /**
     * Converte a linha corrente do resultado em um {@link NotaFiscal}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    NotaFiscal mapear(ResultSet rs) throws SQLException {
        NotaFiscal notaFiscal = new NotaFiscal();
        notaFiscal.setId(lerLong(rs, "id"));
        notaFiscal.setLocacaoId(lerLong(rs, "locacao_id"));
        notaFiscal.setNumero(rs.getString("numero"));
        notaFiscal.setEmitidaEm(lerDataHora(rs, "emitida_em"));
        notaFiscal.setValorTotal(rs.getBigDecimal("valor_total"));
        notaFiscal.setStatus(lerEnum(rs, "status", StatusNotaFiscal.class));
        return notaFiscal;
    }
}
