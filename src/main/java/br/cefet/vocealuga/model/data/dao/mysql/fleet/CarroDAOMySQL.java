package br.cefet.vocealuga.model.data.dao.mysql.fleet;

import br.cefet.vocealuga.model.data.dao.fleet.CarroDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.enums.OrigemCarro;
import br.cefet.vocealuga.model.dto.enums.StatusCarro;
import br.cefet.vocealuga.model.dto.fleet.Carro;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link CarroDAO} para MySQL.
 */
public class CarroDAOMySQL extends DAOMySQL implements CarroDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, modelo_carro_id, placa, chassi, origem, filial_proprietaria_id, filial_presenca_id, quilometragem_atual, status FROM carro";

    @Override
    public Long inserir(Carro carro) {
        Long id = this.inserirRetornandoId("INSERT INTO carro (modelo_carro_id, placa, chassi, origem, filial_proprietaria_id, filial_presenca_id, quilometragem_atual, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                carro.getModeloCarroId(),
                carro.getPlaca(),
                carro.getChassi(),
                carro.getOrigem(),
                carro.getFilialProprietariaId(),
                carro.getFilialPresencaId(),
                carro.getQuilometragemAtual(),
                carro.getStatus());
        carro.setId(id);
        return id;
    }

    @Override
    public void atualizar(Carro carro) {
        this.executar("UPDATE carro SET modelo_carro_id = ?, placa = ?, chassi = ?, origem = ?, filial_proprietaria_id = ?, filial_presenca_id = ?, quilometragem_atual = ?, status = ? WHERE id = ?",
                carro.getModeloCarroId(),
                carro.getPlaca(),
                carro.getChassi(),
                carro.getOrigem(),
                carro.getFilialProprietariaId(),
                carro.getFilialPresencaId(),
                carro.getQuilometragemAtual(),
                carro.getStatus(),
                carro.getId());
    }

    @Override
    public Optional<Carro> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<Carro> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM carro WHERE id = ?", id);
    }

    @Override
    public List<Carro> listarLivres(Long filialPresencaId, Long grupoCarroId, LocalDateTime inicio, LocalDateTime fim) {
        String sql = "SELECT c.id, c.modelo_carro_id, c.placa, c.chassi, c.origem, c.filial_proprietaria_id,"
                + " c.filial_presenca_id, c.quilometragem_atual, c.status"
                + " FROM carro c JOIN modelo_carro m ON m.id = c.modelo_carro_id"
                + " WHERE c.origem = 'PROPRIO' AND c.status IN ('DISPONIVEL', 'RESERVADO')"
                + " AND c.filial_presenca_id IS NOT NULL"
                + " AND (? IS NULL OR c.filial_presenca_id = ?)"
                + " AND (? IS NULL OR m.grupo_carro_id = ?)"
                + " AND NOT EXISTS (SELECT 1 FROM alocacao_reserva a JOIN reserva r ON r.id = a.reserva_id"
                + "     WHERE a.carro_id = c.id AND a.status = 'ATIVA' AND r.status = 'ALOCADA'"
                + "     AND r.retirada_prevista < ? AND r.devolucao_prevista > ?)"
                + " AND NOT EXISTS (SELECT 1 FROM locacao l WHERE l.carro_id = c.id"
                + "     AND l.status IN ('PROGRAMADA', 'EM_ANDAMENTO')"
                + "     AND l.retirada_prevista < ? AND l.devolucao_prevista > ?)"
                + " AND NOT EXISTS (SELECT 1 FROM manutencao mt WHERE mt.carro_id = c.id"
                + "     AND mt.status IN ('AGENDADA', 'EM_ANDAMENTO')"
                + "     AND mt.inicio_previsto <= ? AND mt.fim_previsto >= ?)"
                + " ORDER BY c.quilometragem_atual, c.id";
        return this.consultar(sql, this::mapear, filialPresencaId, filialPresencaId, grupoCarroId, grupoCarroId,
                fim, inicio, fim, inicio, fim, inicio);
    }

    @Override
    public List<Carro> listarPorFilialPresenca(Long filialPresencaId) {
        return this.consultar(SELECT + " WHERE filial_presenca_id = ? ORDER BY placa", this::mapear, filialPresencaId);
    }

    @Override
    public Optional<Carro> buscarPorPlaca(String placa) {
        return this.consultarUm(SELECT + " WHERE placa = ?", this::mapear, placa);
    }

    @Override
    public Optional<Carro> buscarPorChassi(String chassi) {
        return this.consultarUm(SELECT + " WHERE chassi = ?", this::mapear, chassi);
    }

    @Override
    public boolean existeLocacaoOuAlocacaoDoCarroNoPeriodo(Long carroId, LocalDateTime inicio, LocalDateTime fim) {
        String sql = "SELECT (SELECT COUNT(*) FROM locacao l WHERE l.carro_id = ?"
                + "     AND l.status IN ('PROGRAMADA', 'EM_ANDAMENTO')"
                + "     AND l.retirada_prevista <= ? AND l.devolucao_prevista >= ?)"
                + " + (SELECT COUNT(*) FROM alocacao_reserva a JOIN reserva r ON r.id = a.reserva_id"
                + "     WHERE a.carro_id = ? AND a.status = 'ATIVA' AND r.status IN ('CONFIRMADA', 'ALOCADA')"
                + "     AND r.retirada_prevista <= ? AND r.devolucao_prevista >= ?)";
        return this.consultarNumero(sql, carroId, fim, inicio, carroId, fim, inicio) > 0;
    }

    @Override
    public boolean estaLivreIgnorandoReserva(Long carroId, Long reservaIgnoradaId, LocalDateTime inicio, LocalDateTime fim) {
        return this.consultarNumero("SELECT COUNT(*) FROM carro c"
                + " WHERE c.id = ? AND c.origem = 'PROPRIO' AND c.status IN ('DISPONIVEL', 'RESERVADO')"
                + " AND c.filial_presenca_id IS NOT NULL"
                + " AND NOT EXISTS (SELECT 1 FROM alocacao_reserva a JOIN reserva r ON r.id = a.reserva_id"
                + "     WHERE a.carro_id = c.id AND a.status = 'ATIVA' AND r.status = 'ALOCADA' AND r.id <> ?"
                + "     AND r.retirada_prevista < ? AND r.devolucao_prevista > ?)"
                + " AND NOT EXISTS (SELECT 1 FROM locacao l WHERE l.carro_id = c.id"
                + "     AND l.status IN ('PROGRAMADA', 'EM_ANDAMENTO')"
                + "     AND l.retirada_prevista < ? AND l.devolucao_prevista > ?)"
                + " AND NOT EXISTS (SELECT 1 FROM manutencao mt WHERE mt.carro_id = c.id"
                + "     AND mt.status IN ('AGENDADA', 'EM_ANDAMENTO')"
                + "     AND mt.inicio_previsto <= ? AND mt.fim_previsto >= ?)",
                carroId, reservaIgnoradaId, fim, inicio, fim, inicio, fim, inicio) > 0;
    }

    @Override
    public List<Carro> listarImpedidosSomentePorRevisaoAgendada(Long filialPresencaId, Long grupoCarroId, LocalDateTime inicio, LocalDateTime fim) {
        String sql = "SELECT c.id, c.modelo_carro_id, c.placa, c.chassi, c.origem, c.filial_proprietaria_id,"
                + " c.filial_presenca_id, c.quilometragem_atual, c.status"
                + " FROM carro c JOIN modelo_carro m ON m.id = c.modelo_carro_id"
                + " WHERE c.origem = 'PROPRIO' AND c.status IN ('DISPONIVEL', 'RESERVADO')"
                + " AND c.filial_presenca_id = ? AND m.grupo_carro_id = ?"
                + " AND NOT EXISTS (SELECT 1 FROM alocacao_reserva a JOIN reserva r ON r.id = a.reserva_id"
                + "     WHERE a.carro_id = c.id AND a.status = 'ATIVA' AND r.status = 'ALOCADA'"
                + "     AND r.retirada_prevista < ? AND r.devolucao_prevista > ?)"
                + " AND NOT EXISTS (SELECT 1 FROM locacao l WHERE l.carro_id = c.id"
                + "     AND l.status IN ('PROGRAMADA', 'EM_ANDAMENTO')"
                + "     AND l.retirada_prevista < ? AND l.devolucao_prevista > ?)"
                + " AND NOT EXISTS (SELECT 1 FROM manutencao mt WHERE mt.carro_id = c.id"
                + "     AND mt.status IN ('AGENDADA', 'EM_ANDAMENTO') AND NOT (mt.tipo = 'REVISAO' AND mt.status = 'AGENDADA')"
                + "     AND mt.inicio_previsto <= ? AND mt.fim_previsto >= ?)"
                + " AND EXISTS (SELECT 1 FROM manutencao mt WHERE mt.carro_id = c.id"
                + "     AND mt.tipo = 'REVISAO' AND mt.status = 'AGENDADA'"
                + "     AND mt.inicio_previsto <= ? AND mt.fim_previsto >= ?)"
                + " ORDER BY c.quilometragem_atual, c.id";
        return this.consultar(sql, this::mapear, filialPresencaId, grupoCarroId, fim, inicio, fim, inicio, fim, inicio, fim, inicio);
    }

    /**
     * Converte a linha corrente do resultado em um {@link Carro}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    Carro mapear(ResultSet rs) throws SQLException {
        Carro carro = new Carro();
        carro.setId(lerLong(rs, "id"));
        carro.setModeloCarroId(lerLong(rs, "modelo_carro_id"));
        carro.setPlaca(rs.getString("placa"));
        carro.setChassi(rs.getString("chassi"));
        carro.setOrigem(lerEnum(rs, "origem", OrigemCarro.class));
        carro.setFilialProprietariaId(lerLong(rs, "filial_proprietaria_id"));
        carro.setFilialPresencaId(lerLong(rs, "filial_presenca_id"));
        carro.setQuilometragemAtual(lerInteger(rs, "quilometragem_atual"));
        carro.setStatus(lerEnum(rs, "status", StatusCarro.class));
        return carro;
    }
}
