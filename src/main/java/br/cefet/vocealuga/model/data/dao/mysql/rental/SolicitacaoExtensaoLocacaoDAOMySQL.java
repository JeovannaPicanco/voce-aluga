package br.cefet.vocealuga.model.data.dao.mysql.rental;

import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.data.dao.rental.SolicitacaoExtensaoLocacaoDAO;
import br.cefet.vocealuga.model.dto.enums.StatusExtensao;
import br.cefet.vocealuga.model.dto.rental.SolicitacaoExtensaoLocacao;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link SolicitacaoExtensaoLocacaoDAO} para MySQL.
 */
public class SolicitacaoExtensaoLocacaoDAOMySQL extends DAOMySQL implements SolicitacaoExtensaoLocacaoDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, locacao_id, devolucao_anterior, devolucao_solicitada, solicitada_em, decidida_em, status, motivo_recusa FROM solicitacao_extensao_locacao";

    @Override
    public Long inserir(SolicitacaoExtensaoLocacao solicitacaoExtensaoLocacao) {
        Long id = this.inserirRetornandoId("INSERT INTO solicitacao_extensao_locacao (locacao_id, devolucao_anterior, devolucao_solicitada, solicitada_em, decidida_em, status, motivo_recusa) VALUES (?, ?, ?, ?, ?, ?, ?)",
                solicitacaoExtensaoLocacao.getLocacaoId(),
                solicitacaoExtensaoLocacao.getDevolucaoAnterior(),
                solicitacaoExtensaoLocacao.getDevolucaoSolicitada(),
                solicitacaoExtensaoLocacao.getSolicitadaEm(),
                solicitacaoExtensaoLocacao.getDecididaEm(),
                solicitacaoExtensaoLocacao.getStatus(),
                solicitacaoExtensaoLocacao.getMotivoRecusa());
        solicitacaoExtensaoLocacao.setId(id);
        return id;
    }

    @Override
    public void atualizar(SolicitacaoExtensaoLocacao solicitacaoExtensaoLocacao) {
        this.executar("UPDATE solicitacao_extensao_locacao SET locacao_id = ?, devolucao_anterior = ?, devolucao_solicitada = ?, solicitada_em = ?, decidida_em = ?, status = ?, motivo_recusa = ? WHERE id = ?",
                solicitacaoExtensaoLocacao.getLocacaoId(),
                solicitacaoExtensaoLocacao.getDevolucaoAnterior(),
                solicitacaoExtensaoLocacao.getDevolucaoSolicitada(),
                solicitacaoExtensaoLocacao.getSolicitadaEm(),
                solicitacaoExtensaoLocacao.getDecididaEm(),
                solicitacaoExtensaoLocacao.getStatus(),
                solicitacaoExtensaoLocacao.getMotivoRecusa(),
                solicitacaoExtensaoLocacao.getId());
    }

    @Override
    public Optional<SolicitacaoExtensaoLocacao> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<SolicitacaoExtensaoLocacao> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM solicitacao_extensao_locacao WHERE id = ?", id);
    }

    @Override
    public List<SolicitacaoExtensaoLocacao> listarPorLocacao(Long locacaoId) {
        return this.consultar(SELECT + " WHERE locacao_id = ? ORDER BY solicitada_em DESC, id DESC", this::mapear, locacaoId);
    }

    /**
     * Converte a linha corrente do resultado em um {@link SolicitacaoExtensaoLocacao}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    SolicitacaoExtensaoLocacao mapear(ResultSet rs) throws SQLException {
        SolicitacaoExtensaoLocacao solicitacaoExtensaoLocacao = new SolicitacaoExtensaoLocacao();
        solicitacaoExtensaoLocacao.setId(lerLong(rs, "id"));
        solicitacaoExtensaoLocacao.setLocacaoId(lerLong(rs, "locacao_id"));
        solicitacaoExtensaoLocacao.setDevolucaoAnterior(lerDataHora(rs, "devolucao_anterior"));
        solicitacaoExtensaoLocacao.setDevolucaoSolicitada(lerDataHora(rs, "devolucao_solicitada"));
        solicitacaoExtensaoLocacao.setSolicitadaEm(lerDataHora(rs, "solicitada_em"));
        solicitacaoExtensaoLocacao.setDecididaEm(lerDataHora(rs, "decidida_em"));
        solicitacaoExtensaoLocacao.setStatus(lerEnum(rs, "status", StatusExtensao.class));
        solicitacaoExtensaoLocacao.setMotivoRecusa(rs.getString("motivo_recusa"));
        return solicitacaoExtensaoLocacao;
    }
}
