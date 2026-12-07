package br.cefet.vocealuga.model.data.dao.mysql.fleet;

import br.cefet.vocealuga.model.data.dao.fleet.VendaCarroDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.fleet.VendaCarro;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link VendaCarroDAO} para MySQL.
 */
public class VendaCarroDAOMySQL extends DAOMySQL implements VendaCarroDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, carro_id, filial_id, vendido_em, quilometragem, valor FROM venda_carro";

    @Override
    public Long inserir(VendaCarro vendaCarro) {
        Long id = this.inserirRetornandoId("INSERT INTO venda_carro (carro_id, filial_id, vendido_em, quilometragem, valor) VALUES (?, ?, ?, ?, ?)",
                vendaCarro.getCarroId(),
                vendaCarro.getFilialId(),
                vendaCarro.getVendidoEm(),
                vendaCarro.getQuilometragem(),
                vendaCarro.getValor());
        vendaCarro.setId(id);
        return id;
    }

    @Override
    public void atualizar(VendaCarro vendaCarro) {
        this.executar("UPDATE venda_carro SET carro_id = ?, filial_id = ?, vendido_em = ?, quilometragem = ?, valor = ? WHERE id = ?",
                vendaCarro.getCarroId(),
                vendaCarro.getFilialId(),
                vendaCarro.getVendidoEm(),
                vendaCarro.getQuilometragem(),
                vendaCarro.getValor(),
                vendaCarro.getId());
    }

    @Override
    public Optional<VendaCarro> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<VendaCarro> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM venda_carro WHERE id = ?", id);
    }

    /**
     * Converte a linha corrente do resultado em um {@link VendaCarro}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    VendaCarro mapear(ResultSet rs) throws SQLException {
        VendaCarro vendaCarro = new VendaCarro();
        vendaCarro.setId(lerLong(rs, "id"));
        vendaCarro.setCarroId(lerLong(rs, "carro_id"));
        vendaCarro.setFilialId(lerLong(rs, "filial_id"));
        vendaCarro.setVendidoEm(lerData(rs, "vendido_em"));
        vendaCarro.setQuilometragem(lerInteger(rs, "quilometragem"));
        vendaCarro.setValor(rs.getBigDecimal("valor"));
        return vendaCarro;
    }
}
