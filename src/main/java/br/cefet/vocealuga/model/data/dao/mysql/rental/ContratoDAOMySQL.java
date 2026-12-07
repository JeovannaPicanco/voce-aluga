package br.cefet.vocealuga.model.data.dao.mysql.rental;

import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.data.dao.rental.ContratoDAO;
import br.cefet.vocealuga.model.dto.enums.StatusContrato;
import br.cefet.vocealuga.model.dto.rental.Contrato;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link ContratoDAO} para MySQL.
 */
public class ContratoDAOMySQL extends DAOMySQL implements ContratoDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, locacao_id, cliente_principal_id, cartao_garantia_id, assinado_em, valor_estimado, status FROM contrato";

    @Override
    public Long inserir(Contrato contrato) {
        Long id = this.inserirRetornandoId("INSERT INTO contrato (locacao_id, cliente_principal_id, cartao_garantia_id, assinado_em, valor_estimado, status) VALUES (?, ?, ?, ?, ?, ?)",
                contrato.getLocacaoId(),
                contrato.getClientePrincipalId(),
                contrato.getCartaoGarantiaId(),
                contrato.getAssinadoEm(),
                contrato.getValorEstimado(),
                contrato.getStatus());
        contrato.setId(id);
        return id;
    }

    @Override
    public void atualizar(Contrato contrato) {
        this.executar("UPDATE contrato SET locacao_id = ?, cliente_principal_id = ?, cartao_garantia_id = ?, assinado_em = ?, valor_estimado = ?, status = ? WHERE id = ?",
                contrato.getLocacaoId(),
                contrato.getClientePrincipalId(),
                contrato.getCartaoGarantiaId(),
                contrato.getAssinadoEm(),
                contrato.getValorEstimado(),
                contrato.getStatus(),
                contrato.getId());
    }

    @Override
    public Optional<Contrato> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<Contrato> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM contrato WHERE id = ?", id);
    }

    @Override
    public Optional<Contrato> buscarPorLocacao(Long locacaoId) {
        return this.consultarUm(SELECT + " WHERE locacao_id = ?", this::mapear, locacaoId);
    }

    /**
     * Converte a linha corrente do resultado em um {@link Contrato}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    Contrato mapear(ResultSet rs) throws SQLException {
        Contrato contrato = new Contrato();
        contrato.setId(lerLong(rs, "id"));
        contrato.setLocacaoId(lerLong(rs, "locacao_id"));
        contrato.setClientePrincipalId(lerLong(rs, "cliente_principal_id"));
        contrato.setCartaoGarantiaId(lerLong(rs, "cartao_garantia_id"));
        contrato.setAssinadoEm(lerDataHora(rs, "assinado_em"));
        contrato.setValorEstimado(rs.getBigDecimal("valor_estimado"));
        contrato.setStatus(lerEnum(rs, "status", StatusContrato.class));
        return contrato;
    }
}
