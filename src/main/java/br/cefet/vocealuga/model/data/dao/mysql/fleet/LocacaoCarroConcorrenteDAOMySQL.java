package br.cefet.vocealuga.model.data.dao.mysql.fleet;

import br.cefet.vocealuga.model.data.dao.fleet.LocacaoCarroConcorrenteDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.fleet.LocacaoCarroConcorrente;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link LocacaoCarroConcorrenteDAO} para MySQL.
 */
public class LocacaoCarroConcorrenteDAOMySQL extends DAOMySQL implements LocacaoCarroConcorrenteDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, locacao_id, carro_id, locadora_externa_id, gerente_id, contratada_em, valor FROM locacao_carro_concorrente";

    @Override
    public Long inserir(LocacaoCarroConcorrente locacaoCarroConcorrente) {
        Long id = this.inserirRetornandoId("INSERT INTO locacao_carro_concorrente (locacao_id, carro_id, locadora_externa_id, gerente_id, contratada_em, valor) VALUES (?, ?, ?, ?, ?, ?)",
                locacaoCarroConcorrente.getLocacaoId(),
                locacaoCarroConcorrente.getCarroId(),
                locacaoCarroConcorrente.getLocadoraExternaId(),
                locacaoCarroConcorrente.getGerenteId(),
                locacaoCarroConcorrente.getContratadaEm(),
                locacaoCarroConcorrente.getValor());
        locacaoCarroConcorrente.setId(id);
        return id;
    }

    @Override
    public void atualizar(LocacaoCarroConcorrente locacaoCarroConcorrente) {
        this.executar("UPDATE locacao_carro_concorrente SET locacao_id = ?, carro_id = ?, locadora_externa_id = ?, gerente_id = ?, contratada_em = ?, valor = ? WHERE id = ?",
                locacaoCarroConcorrente.getLocacaoId(),
                locacaoCarroConcorrente.getCarroId(),
                locacaoCarroConcorrente.getLocadoraExternaId(),
                locacaoCarroConcorrente.getGerenteId(),
                locacaoCarroConcorrente.getContratadaEm(),
                locacaoCarroConcorrente.getValor(),
                locacaoCarroConcorrente.getId());
    }

    @Override
    public Optional<LocacaoCarroConcorrente> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<LocacaoCarroConcorrente> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM locacao_carro_concorrente WHERE id = ?", id);
    }

    /**
     * Converte a linha corrente do resultado em um {@link LocacaoCarroConcorrente}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    LocacaoCarroConcorrente mapear(ResultSet rs) throws SQLException {
        LocacaoCarroConcorrente locacaoCarroConcorrente = new LocacaoCarroConcorrente();
        locacaoCarroConcorrente.setId(lerLong(rs, "id"));
        locacaoCarroConcorrente.setLocacaoId(lerLong(rs, "locacao_id"));
        locacaoCarroConcorrente.setCarroId(lerLong(rs, "carro_id"));
        locacaoCarroConcorrente.setLocadoraExternaId(lerLong(rs, "locadora_externa_id"));
        locacaoCarroConcorrente.setGerenteId(lerLong(rs, "gerente_id"));
        locacaoCarroConcorrente.setContratadaEm(lerDataHora(rs, "contratada_em"));
        locacaoCarroConcorrente.setValor(rs.getBigDecimal("valor"));
        return locacaoCarroConcorrente;
    }
}
