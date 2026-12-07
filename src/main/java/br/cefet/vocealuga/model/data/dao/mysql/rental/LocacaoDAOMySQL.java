package br.cefet.vocealuga.model.data.dao.mysql.rental;

import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.data.dao.rental.LocacaoDAO;
import br.cefet.vocealuga.model.dto.enums.StatusLocacao;
import br.cefet.vocealuga.model.dto.rental.Locacao;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link LocacaoDAO} para MySQL.
 */
public class LocacaoDAOMySQL extends DAOMySQL implements LocacaoDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, reserva_id, carro_id, filial_retirada_id, filial_devolucao_prevista_id, filial_devolucao_real_id, retirada_prevista, retirada_real, devolucao_prevista, devolucao_real, km_saida, km_retorno, status FROM locacao";

    @Override
    public Long inserir(Locacao locacao) {
        Long id = this.inserirRetornandoId("INSERT INTO locacao (reserva_id, carro_id, filial_retirada_id, filial_devolucao_prevista_id, filial_devolucao_real_id, retirada_prevista, retirada_real, devolucao_prevista, devolucao_real, km_saida, km_retorno, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                locacao.getReservaId(),
                locacao.getCarroId(),
                locacao.getFilialRetiradaId(),
                locacao.getFilialDevolucaoPrevistaId(),
                locacao.getFilialDevolucaoRealId(),
                locacao.getRetiradaPrevista(),
                locacao.getRetiradaReal(),
                locacao.getDevolucaoPrevista(),
                locacao.getDevolucaoReal(),
                locacao.getKmSaida(),
                locacao.getKmRetorno(),
                locacao.getStatus());
        locacao.setId(id);
        return id;
    }

    @Override
    public void atualizar(Locacao locacao) {
        this.executar("UPDATE locacao SET reserva_id = ?, carro_id = ?, filial_retirada_id = ?, filial_devolucao_prevista_id = ?, filial_devolucao_real_id = ?, retirada_prevista = ?, retirada_real = ?, devolucao_prevista = ?, devolucao_real = ?, km_saida = ?, km_retorno = ?, status = ? WHERE id = ?",
                locacao.getReservaId(),
                locacao.getCarroId(),
                locacao.getFilialRetiradaId(),
                locacao.getFilialDevolucaoPrevistaId(),
                locacao.getFilialDevolucaoRealId(),
                locacao.getRetiradaPrevista(),
                locacao.getRetiradaReal(),
                locacao.getDevolucaoPrevista(),
                locacao.getDevolucaoReal(),
                locacao.getKmSaida(),
                locacao.getKmRetorno(),
                locacao.getStatus(),
                locacao.getId());
    }

    @Override
    public Optional<Locacao> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<Locacao> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM locacao WHERE id = ?", id);
    }

    @Override
    public List<Locacao> listarPorCliente(Long clienteId) {
        return this.consultar(SELECT + " WHERE id IN (SELECT locacao_id FROM contrato WHERE cliente_principal_id = ?"
                + " UNION SELECT locacao_id FROM assinatura_autorizacao_locacao WHERE cliente_id = ?)"
                + " ORDER BY retirada_prevista DESC", this::mapear, clienteId, clienteId);
    }

    @Override
    public boolean existeLocacaoDoClienteNoPeriodo(Long clienteId, LocalDateTime inicio, LocalDateTime fim) {
        return this.consultarNumero("SELECT COUNT(*) FROM locacao l"
                + " WHERE l.status IN ('PROGRAMADA', 'EM_ANDAMENTO')"
                + " AND l.retirada_prevista < ?"
                + " AND (COALESCE(l.devolucao_real, l.devolucao_prevista) > ?"
                + "   OR (l.status = 'EM_ANDAMENTO' AND l.devolucao_real IS NULL))"
                + " AND (EXISTS (SELECT 1 FROM contrato c WHERE c.locacao_id = l.id AND c.cliente_principal_id = ?)"
                + "   OR EXISTS (SELECT 1 FROM assinatura_autorizacao_locacao a WHERE a.locacao_id = l.id AND a.cliente_id = ?))",
                fim, inicio, clienteId, clienteId) > 0;
    }

    @Override
    public Optional<Locacao> buscarPorReserva(Long reservaId) {
        return this.consultarUm(SELECT + " WHERE reserva_id = ?", this::mapear, reservaId);
    }

    @Override
    public List<Locacao> listarPorStatus(StatusLocacao status) {
        return this.consultar(SELECT + " WHERE status = ? ORDER BY retirada_prevista", this::mapear, status);
    }

    @Override
    public int contarOcupandoCapacidadeNoPeriodo(Long filialRetiradaId, Long grupoCarroId, LocalDateTime inicio, LocalDateTime fim) {
        return (int) this.consultarNumero("SELECT COUNT(*) FROM locacao l"
                + " JOIN carro c ON c.id = l.carro_id JOIN modelo_carro m ON m.id = c.modelo_carro_id"
                + " WHERE l.filial_retirada_id = ? AND m.grupo_carro_id = ?"
                + " AND l.status IN ('PROGRAMADA', 'EM_ANDAMENTO')"
                + " AND l.retirada_prevista < ? AND l.devolucao_prevista > ?"
                + " AND (l.reserva_id IS NULL OR NOT EXISTS (SELECT 1 FROM reserva r WHERE r.id = l.reserva_id"
                + "     AND r.status IN ('PENDENTE', 'CONFIRMADA', 'ALOCADA')))",
                filialRetiradaId, grupoCarroId, fim, inicio);
    }

    /**
     * Converte a linha corrente do resultado em um {@link Locacao}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    Locacao mapear(ResultSet rs) throws SQLException {
        Locacao locacao = new Locacao();
        locacao.setId(lerLong(rs, "id"));
        locacao.setReservaId(lerLong(rs, "reserva_id"));
        locacao.setCarroId(lerLong(rs, "carro_id"));
        locacao.setFilialRetiradaId(lerLong(rs, "filial_retirada_id"));
        locacao.setFilialDevolucaoPrevistaId(lerLong(rs, "filial_devolucao_prevista_id"));
        locacao.setFilialDevolucaoRealId(lerLong(rs, "filial_devolucao_real_id"));
        locacao.setRetiradaPrevista(lerDataHora(rs, "retirada_prevista"));
        locacao.setRetiradaReal(lerDataHora(rs, "retirada_real"));
        locacao.setDevolucaoPrevista(lerDataHora(rs, "devolucao_prevista"));
        locacao.setDevolucaoReal(lerDataHora(rs, "devolucao_real"));
        locacao.setKmSaida(lerInteger(rs, "km_saida"));
        locacao.setKmRetorno(lerInteger(rs, "km_retorno"));
        locacao.setStatus(lerEnum(rs, "status", StatusLocacao.class));
        return locacao;
    }
}
