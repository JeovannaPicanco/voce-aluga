package br.cefet.vocealuga.model.data.dao.mysql.rental;

import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.data.dao.rental.AssinaturaAutorizacaoLocacaoDAO;
import br.cefet.vocealuga.model.dto.enums.TipoAssinatura;
import br.cefet.vocealuga.model.dto.rental.AssinaturaAutorizacaoLocacao;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link AssinaturaAutorizacaoLocacaoDAO} para MySQL.
 */
public class AssinaturaAutorizacaoLocacaoDAOMySQL extends DAOMySQL implements AssinaturaAutorizacaoLocacaoDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, locacao_id, cliente_id, assinado_em, tipo FROM assinatura_autorizacao_locacao";

    @Override
    public Long inserir(AssinaturaAutorizacaoLocacao assinaturaAutorizacaoLocacao) {
        Long id = this.inserirRetornandoId("INSERT INTO assinatura_autorizacao_locacao (locacao_id, cliente_id, assinado_em, tipo) VALUES (?, ?, ?, ?)",
                assinaturaAutorizacaoLocacao.getLocacaoId(),
                assinaturaAutorizacaoLocacao.getClienteId(),
                assinaturaAutorizacaoLocacao.getAssinadoEm(),
                assinaturaAutorizacaoLocacao.getTipo());
        assinaturaAutorizacaoLocacao.setId(id);
        return id;
    }

    @Override
    public void atualizar(AssinaturaAutorizacaoLocacao assinaturaAutorizacaoLocacao) {
        this.executar("UPDATE assinatura_autorizacao_locacao SET locacao_id = ?, cliente_id = ?, assinado_em = ?, tipo = ? WHERE id = ?",
                assinaturaAutorizacaoLocacao.getLocacaoId(),
                assinaturaAutorizacaoLocacao.getClienteId(),
                assinaturaAutorizacaoLocacao.getAssinadoEm(),
                assinaturaAutorizacaoLocacao.getTipo(),
                assinaturaAutorizacaoLocacao.getId());
    }

    @Override
    public Optional<AssinaturaAutorizacaoLocacao> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<AssinaturaAutorizacaoLocacao> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM assinatura_autorizacao_locacao WHERE id = ?", id);
    }

    @Override
    public List<AssinaturaAutorizacaoLocacao> listarPorLocacao(Long locacaoId) {
        return this.consultar(SELECT + " WHERE locacao_id = ? ORDER BY tipo DESC, id", this::mapear, locacaoId);
    }

    /**
     * Converte a linha corrente do resultado em um {@link AssinaturaAutorizacaoLocacao}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    AssinaturaAutorizacaoLocacao mapear(ResultSet rs) throws SQLException {
        AssinaturaAutorizacaoLocacao assinaturaAutorizacaoLocacao = new AssinaturaAutorizacaoLocacao();
        assinaturaAutorizacaoLocacao.setId(lerLong(rs, "id"));
        assinaturaAutorizacaoLocacao.setLocacaoId(lerLong(rs, "locacao_id"));
        assinaturaAutorizacaoLocacao.setClienteId(lerLong(rs, "cliente_id"));
        assinaturaAutorizacaoLocacao.setAssinadoEm(lerDataHora(rs, "assinado_em"));
        assinaturaAutorizacaoLocacao.setTipo(lerEnum(rs, "tipo", TipoAssinatura.class));
        return assinaturaAutorizacaoLocacao;
    }
}
