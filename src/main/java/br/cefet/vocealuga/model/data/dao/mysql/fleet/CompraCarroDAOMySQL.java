package br.cefet.vocealuga.model.data.dao.mysql.fleet;

import br.cefet.vocealuga.model.data.dao.fleet.CompraCarroDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.fleet.CompraCarro;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link CompraCarroDAO} para MySQL.
 */
public class CompraCarroDAOMySQL extends DAOMySQL implements CompraCarroDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, carro_id, transferencia_carro_id, comprado_em, valor FROM compra_carro";

    @Override
    public Long inserir(CompraCarro compraCarro) {
        Long id = this.inserirRetornandoId("INSERT INTO compra_carro (carro_id, transferencia_carro_id, comprado_em, valor) VALUES (?, ?, ?, ?)",
                compraCarro.getCarroId(),
                compraCarro.getTransferenciaCarroId(),
                compraCarro.getCompradoEm(),
                compraCarro.getValor());
        compraCarro.setId(id);
        return id;
    }

    @Override
    public void atualizar(CompraCarro compraCarro) {
        this.executar("UPDATE compra_carro SET carro_id = ?, transferencia_carro_id = ?, comprado_em = ?, valor = ? WHERE id = ?",
                compraCarro.getCarroId(),
                compraCarro.getTransferenciaCarroId(),
                compraCarro.getCompradoEm(),
                compraCarro.getValor(),
                compraCarro.getId());
    }

    @Override
    public Optional<CompraCarro> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<CompraCarro> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM compra_carro WHERE id = ?", id);
    }

    @Override
    public Optional<CompraCarro> buscarPorCarro(Long carroId) {
        return this.consultarUm(SELECT + " WHERE carro_id = ?", this::mapear, carroId);
    }

    /**
     * Converte a linha corrente do resultado em um {@link CompraCarro}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    CompraCarro mapear(ResultSet rs) throws SQLException {
        CompraCarro compraCarro = new CompraCarro();
        compraCarro.setId(lerLong(rs, "id"));
        compraCarro.setCarroId(lerLong(rs, "carro_id"));
        compraCarro.setTransferenciaCarroId(lerLong(rs, "transferencia_carro_id"));
        compraCarro.setCompradoEm(lerData(rs, "comprado_em"));
        compraCarro.setValor(rs.getBigDecimal("valor"));
        return compraCarro;
    }
}
