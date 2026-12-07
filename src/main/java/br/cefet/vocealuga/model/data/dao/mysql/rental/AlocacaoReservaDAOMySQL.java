package br.cefet.vocealuga.model.data.dao.mysql.rental;

import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.data.dao.rental.AlocacaoReservaDAO;
import br.cefet.vocealuga.model.dto.enums.StatusAlocacao;
import br.cefet.vocealuga.model.dto.enums.TipoAlocacao;
import br.cefet.vocealuga.model.dto.rental.AlocacaoReserva;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link AlocacaoReservaDAO} para MySQL.
 */
public class AlocacaoReservaDAOMySQL extends DAOMySQL implements AlocacaoReservaDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, reserva_id, carro_id, funcionario_id, tipo, status, alocada_em FROM alocacao_reserva";

    @Override
    public Long inserir(AlocacaoReserva alocacaoReserva) {
        Long id = this.inserirRetornandoId("INSERT INTO alocacao_reserva (reserva_id, carro_id, funcionario_id, tipo, status, alocada_em) VALUES (?, ?, ?, ?, ?, ?)",
                alocacaoReserva.getReservaId(),
                alocacaoReserva.getCarroId(),
                alocacaoReserva.getFuncionarioId(),
                alocacaoReserva.getTipo(),
                alocacaoReserva.getStatus(),
                alocacaoReserva.getAlocadaEm());
        alocacaoReserva.setId(id);
        return id;
    }

    @Override
    public void atualizar(AlocacaoReserva alocacaoReserva) {
        this.executar("UPDATE alocacao_reserva SET reserva_id = ?, carro_id = ?, funcionario_id = ?, tipo = ?, status = ?, alocada_em = ? WHERE id = ?",
                alocacaoReserva.getReservaId(),
                alocacaoReserva.getCarroId(),
                alocacaoReserva.getFuncionarioId(),
                alocacaoReserva.getTipo(),
                alocacaoReserva.getStatus(),
                alocacaoReserva.getAlocadaEm(),
                alocacaoReserva.getId());
    }

    @Override
    public Optional<AlocacaoReserva> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<AlocacaoReserva> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM alocacao_reserva WHERE id = ?", id);
    }

    @Override
    public Optional<AlocacaoReserva> buscarAtivaPorReserva(Long reservaId) {
        return this.consultarUm(SELECT + " WHERE reserva_id = ? AND status = 'ATIVA' ORDER BY alocada_em DESC", this::mapear, reservaId);
    }

    @Override
    public boolean existeReservaAlocadaAoCarroComRetiradaAte(Long carroId, LocalDateTime limite) {
        return this.consultarNumero("SELECT COUNT(*) FROM alocacao_reserva a JOIN reserva r ON r.id = a.reserva_id"
                + " WHERE a.carro_id = ? AND a.status = 'ATIVA' AND r.status IN ('CONFIRMADA', 'ALOCADA')"
                + " AND r.retirada_prevista < ?", carroId, limite) > 0;
    }

    @Override
    public boolean existeOutraAtivaDoCarro(Long carroId, Long reservaIgnoradaId) {
        return this.consultarNumero("SELECT COUNT(*) FROM alocacao_reserva a JOIN reserva r ON r.id = a.reserva_id"
                + " WHERE a.carro_id = ? AND a.status = 'ATIVA' AND r.status = 'ALOCADA' AND a.reserva_id <> ?",
                carroId, reservaIgnoradaId) > 0;
    }

    /**
     * Converte a linha corrente do resultado em um {@link AlocacaoReserva}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    AlocacaoReserva mapear(ResultSet rs) throws SQLException {
        AlocacaoReserva alocacaoReserva = new AlocacaoReserva();
        alocacaoReserva.setId(lerLong(rs, "id"));
        alocacaoReserva.setReservaId(lerLong(rs, "reserva_id"));
        alocacaoReserva.setCarroId(lerLong(rs, "carro_id"));
        alocacaoReserva.setFuncionarioId(lerLong(rs, "funcionario_id"));
        alocacaoReserva.setTipo(lerEnum(rs, "tipo", TipoAlocacao.class));
        alocacaoReserva.setStatus(lerEnum(rs, "status", StatusAlocacao.class));
        alocacaoReserva.setAlocadaEm(lerDataHora(rs, "alocada_em"));
        return alocacaoReserva;
    }
}
