package br.cefet.vocealuga.model.data.dao.mysql.finance;

import br.cefet.vocealuga.model.data.dao.finance.NotaFiscalItemDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.enums.TipoItemNotaFiscal;
import br.cefet.vocealuga.model.dto.finance.NotaFiscalItem;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link NotaFiscalItemDAO} para MySQL.
 */
public class NotaFiscalItemDAOMySQL extends DAOMySQL implements NotaFiscalItemDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, nota_fiscal_id, tipo, descricao, valor, elegivel_pontos FROM nota_fiscal_item";

    @Override
    public Long inserir(NotaFiscalItem notaFiscalItem) {
        Long id = this.inserirRetornandoId("INSERT INTO nota_fiscal_item (nota_fiscal_id, tipo, descricao, valor, elegivel_pontos) VALUES (?, ?, ?, ?, ?)",
                notaFiscalItem.getNotaFiscalId(),
                notaFiscalItem.getTipo(),
                notaFiscalItem.getDescricao(),
                notaFiscalItem.getValor(),
                notaFiscalItem.getElegivelPontos());
        notaFiscalItem.setId(id);
        return id;
    }

    @Override
    public void atualizar(NotaFiscalItem notaFiscalItem) {
        this.executar("UPDATE nota_fiscal_item SET nota_fiscal_id = ?, tipo = ?, descricao = ?, valor = ?, elegivel_pontos = ? WHERE id = ?",
                notaFiscalItem.getNotaFiscalId(),
                notaFiscalItem.getTipo(),
                notaFiscalItem.getDescricao(),
                notaFiscalItem.getValor(),
                notaFiscalItem.getElegivelPontos(),
                notaFiscalItem.getId());
    }

    @Override
    public Optional<NotaFiscalItem> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<NotaFiscalItem> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM nota_fiscal_item WHERE id = ?", id);
    }

    @Override
    public List<NotaFiscalItem> listarPorNotaFiscal(Long notaFiscalId) {
        return this.consultar(SELECT + " WHERE nota_fiscal_id = ? ORDER BY id", this::mapear, notaFiscalId);
    }

    /**
     * Converte a linha corrente do resultado em um {@link NotaFiscalItem}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    NotaFiscalItem mapear(ResultSet rs) throws SQLException {
        NotaFiscalItem notaFiscalItem = new NotaFiscalItem();
        notaFiscalItem.setId(lerLong(rs, "id"));
        notaFiscalItem.setNotaFiscalId(lerLong(rs, "nota_fiscal_id"));
        notaFiscalItem.setTipo(lerEnum(rs, "tipo", TipoItemNotaFiscal.class));
        notaFiscalItem.setDescricao(rs.getString("descricao"));
        notaFiscalItem.setValor(rs.getBigDecimal("valor"));
        notaFiscalItem.setElegivelPontos(lerBoolean(rs, "elegivel_pontos"));
        return notaFiscalItem;
    }
}
