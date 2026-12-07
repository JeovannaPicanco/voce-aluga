package br.cefet.vocealuga.model.data.dao.mysql.finance;

import br.cefet.vocealuga.model.data.dao.finance.PreAutorizacaoCreditoDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.enums.StatusPreAutorizacao;
import br.cefet.vocealuga.model.dto.finance.PreAutorizacaoCredito;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link PreAutorizacaoCreditoDAO} para MySQL.
 */
public class PreAutorizacaoCreditoDAOMySQL extends DAOMySQL implements PreAutorizacaoCreditoDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, contrato_id, cartao_credito_id, valor, status, solicitada_em, codigo_referencia FROM pre_autorizacao_credito";

    @Override
    public Long inserir(PreAutorizacaoCredito preAutorizacaoCredito) {
        Long id = this.inserirRetornandoId("INSERT INTO pre_autorizacao_credito (contrato_id, cartao_credito_id, valor, status, solicitada_em, codigo_referencia) VALUES (?, ?, ?, ?, ?, ?)",
                preAutorizacaoCredito.getContratoId(),
                preAutorizacaoCredito.getCartaoCreditoId(),
                preAutorizacaoCredito.getValor(),
                preAutorizacaoCredito.getStatus(),
                preAutorizacaoCredito.getSolicitadaEm(),
                preAutorizacaoCredito.getCodigoReferencia());
        preAutorizacaoCredito.setId(id);
        return id;
    }

    @Override
    public void atualizar(PreAutorizacaoCredito preAutorizacaoCredito) {
        this.executar("UPDATE pre_autorizacao_credito SET contrato_id = ?, cartao_credito_id = ?, valor = ?, status = ?, solicitada_em = ?, codigo_referencia = ? WHERE id = ?",
                preAutorizacaoCredito.getContratoId(),
                preAutorizacaoCredito.getCartaoCreditoId(),
                preAutorizacaoCredito.getValor(),
                preAutorizacaoCredito.getStatus(),
                preAutorizacaoCredito.getSolicitadaEm(),
                preAutorizacaoCredito.getCodigoReferencia(),
                preAutorizacaoCredito.getId());
    }

    @Override
    public Optional<PreAutorizacaoCredito> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<PreAutorizacaoCredito> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM pre_autorizacao_credito WHERE id = ?", id);
    }

    @Override
    public List<PreAutorizacaoCredito> listarPorContrato(Long contratoId) {
        return this.consultar(SELECT + " WHERE contrato_id = ? ORDER BY solicitada_em DESC, id DESC", this::mapear, contratoId);
    }

    /**
     * Converte a linha corrente do resultado em um {@link PreAutorizacaoCredito}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    PreAutorizacaoCredito mapear(ResultSet rs) throws SQLException {
        PreAutorizacaoCredito preAutorizacaoCredito = new PreAutorizacaoCredito();
        preAutorizacaoCredito.setId(lerLong(rs, "id"));
        preAutorizacaoCredito.setContratoId(lerLong(rs, "contrato_id"));
        preAutorizacaoCredito.setCartaoCreditoId(lerLong(rs, "cartao_credito_id"));
        preAutorizacaoCredito.setValor(rs.getBigDecimal("valor"));
        preAutorizacaoCredito.setStatus(lerEnum(rs, "status", StatusPreAutorizacao.class));
        preAutorizacaoCredito.setSolicitadaEm(lerDataHora(rs, "solicitada_em"));
        preAutorizacaoCredito.setCodigoReferencia(rs.getString("codigo_referencia"));
        return preAutorizacaoCredito;
    }
}
