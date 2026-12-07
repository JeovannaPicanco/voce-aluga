package br.cefet.vocealuga.model.data.dao.mysql.fleet;

import br.cefet.vocealuga.model.data.dao.fleet.TransferenciaCarroDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.enums.TipoTransferencia;
import br.cefet.vocealuga.model.dto.fleet.TransferenciaCarro;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link TransferenciaCarroDAO} para MySQL.
 */
public class TransferenciaCarroDAOMySQL extends DAOMySQL implements TransferenciaCarroDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, carro_id, filial_origem_id, filial_destino_id, tipo, ocorrida_em FROM transferencia_carro";

    @Override
    public Long inserir(TransferenciaCarro transferenciaCarro) {
        Long id = this.inserirRetornandoId("INSERT INTO transferencia_carro (carro_id, filial_origem_id, filial_destino_id, tipo, ocorrida_em) VALUES (?, ?, ?, ?, ?)",
                transferenciaCarro.getCarroId(),
                transferenciaCarro.getFilialOrigemId(),
                transferenciaCarro.getFilialDestinoId(),
                transferenciaCarro.getTipo(),
                transferenciaCarro.getOcorridaEm());
        transferenciaCarro.setId(id);
        return id;
    }

    @Override
    public void atualizar(TransferenciaCarro transferenciaCarro) {
        this.executar("UPDATE transferencia_carro SET carro_id = ?, filial_origem_id = ?, filial_destino_id = ?, tipo = ?, ocorrida_em = ? WHERE id = ?",
                transferenciaCarro.getCarroId(),
                transferenciaCarro.getFilialOrigemId(),
                transferenciaCarro.getFilialDestinoId(),
                transferenciaCarro.getTipo(),
                transferenciaCarro.getOcorridaEm(),
                transferenciaCarro.getId());
    }

    @Override
    public Optional<TransferenciaCarro> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<TransferenciaCarro> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM transferencia_carro WHERE id = ?", id);
    }

    /**
     * Converte a linha corrente do resultado em um {@link TransferenciaCarro}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    TransferenciaCarro mapear(ResultSet rs) throws SQLException {
        TransferenciaCarro transferenciaCarro = new TransferenciaCarro();
        transferenciaCarro.setId(lerLong(rs, "id"));
        transferenciaCarro.setCarroId(lerLong(rs, "carro_id"));
        transferenciaCarro.setFilialOrigemId(lerLong(rs, "filial_origem_id"));
        transferenciaCarro.setFilialDestinoId(lerLong(rs, "filial_destino_id"));
        transferenciaCarro.setTipo(lerEnum(rs, "tipo", TipoTransferencia.class));
        transferenciaCarro.setOcorridaEm(lerDataHora(rs, "ocorrida_em"));
        return transferenciaCarro;
    }
}
