package br.cefet.vocealuga.model.data.dao.mysql.rental;

import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.data.dao.rental.ReservaDAO;
import br.cefet.vocealuga.model.dto.enums.StatusReserva;
import br.cefet.vocealuga.model.dto.rental.Reserva;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link ReservaDAO} para MySQL.
 */
public class ReservaDAOMySQL extends DAOMySQL implements ReservaDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, cliente_id, filial_retirada_id, filial_devolucao_prevista_id, grupo_carro_id, modelo_carro_id, retirada_prevista, devolucao_prevista, garantida_cartao, status, criada_em FROM reserva";

    @Override
    public Long inserir(Reserva reserva) {
        Long id = this.inserirRetornandoId("INSERT INTO reserva (cliente_id, filial_retirada_id, filial_devolucao_prevista_id, grupo_carro_id, modelo_carro_id, retirada_prevista, devolucao_prevista, garantida_cartao, status, criada_em) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                reserva.getClienteId(),
                reserva.getFilialRetiradaId(),
                reserva.getFilialDevolucaoPrevistaId(),
                reserva.getGrupoCarroId(),
                reserva.getModeloCarroId(),
                reserva.getRetiradaPrevista(),
                reserva.getDevolucaoPrevista(),
                reserva.getGarantidaCartao(),
                reserva.getStatus(),
                reserva.getCriadaEm());
        reserva.setId(id);
        return id;
    }

    @Override
    public void atualizar(Reserva reserva) {
        this.executar("UPDATE reserva SET cliente_id = ?, filial_retirada_id = ?, filial_devolucao_prevista_id = ?, grupo_carro_id = ?, modelo_carro_id = ?, retirada_prevista = ?, devolucao_prevista = ?, garantida_cartao = ?, status = ?, criada_em = ? WHERE id = ?",
                reserva.getClienteId(),
                reserva.getFilialRetiradaId(),
                reserva.getFilialDevolucaoPrevistaId(),
                reserva.getGrupoCarroId(),
                reserva.getModeloCarroId(),
                reserva.getRetiradaPrevista(),
                reserva.getDevolucaoPrevista(),
                reserva.getGarantidaCartao(),
                reserva.getStatus(),
                reserva.getCriadaEm(),
                reserva.getId());
    }

    @Override
    public Optional<Reserva> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<Reserva> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM reserva WHERE id = ?", id);
    }

    @Override
    public List<Reserva> listarPorCliente(Long clienteId) {
        return this.consultar(SELECT + " WHERE cliente_id = ? ORDER BY retirada_prevista DESC", this::mapear, clienteId);
    }

    @Override
    public List<Reserva> listarPorStatus(StatusReserva status) {
        return this.consultar(SELECT + " WHERE status = ? ORDER BY retirada_prevista", this::mapear, status);
    }

    @Override
    public int contarOcupandoCapacidadeNoPeriodo(Long filialRetiradaId, Long grupoCarroId, LocalDateTime inicio, LocalDateTime fim) {
        return (int) this.consultarNumero("SELECT COUNT(*) FROM reserva r"
                + " WHERE r.filial_retirada_id = ? AND r.grupo_carro_id = ?"
                + " AND r.status IN ('PENDENTE', 'CONFIRMADA', 'ALOCADA')"
                + " AND r.retirada_prevista < ? AND r.devolucao_prevista > ?",
                filialRetiradaId, grupoCarroId, fim, inicio);
    }

    /**
     * Converte a linha corrente do resultado em um {@link Reserva}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    Reserva mapear(ResultSet rs) throws SQLException {
        Reserva reserva = new Reserva();
        reserva.setId(lerLong(rs, "id"));
        reserva.setClienteId(lerLong(rs, "cliente_id"));
        reserva.setFilialRetiradaId(lerLong(rs, "filial_retirada_id"));
        reserva.setFilialDevolucaoPrevistaId(lerLong(rs, "filial_devolucao_prevista_id"));
        reserva.setGrupoCarroId(lerLong(rs, "grupo_carro_id"));
        reserva.setModeloCarroId(lerLong(rs, "modelo_carro_id"));
        reserva.setRetiradaPrevista(lerDataHora(rs, "retirada_prevista"));
        reserva.setDevolucaoPrevista(lerDataHora(rs, "devolucao_prevista"));
        reserva.setGarantidaCartao(lerBoolean(rs, "garantida_cartao"));
        reserva.setStatus(lerEnum(rs, "status", StatusReserva.class));
        reserva.setCriadaEm(lerDataHora(rs, "criada_em"));
        return reserva;
    }
}
