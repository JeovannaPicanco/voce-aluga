package br.cefet.vocealuga.model.data.dao.mysql.fleet;

import br.cefet.vocealuga.model.data.dao.fleet.ManutencaoDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.enums.StatusManutencao;
import br.cefet.vocealuga.model.dto.enums.TipoManutencao;
import br.cefet.vocealuga.model.dto.fleet.Manutencao;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link ManutencaoDAO} para MySQL.
 */
public class ManutencaoDAOMySQL extends DAOMySQL implements ManutencaoDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, carro_id, estacao_servico_id, tipo, status, inicio_previsto, fim_previsto, inicio_real, fim_real, km_programado, km_execucao FROM manutencao";

    @Override
    public Long inserir(Manutencao manutencao) {
        Long id = this.inserirRetornandoId("INSERT INTO manutencao (carro_id, estacao_servico_id, tipo, status, inicio_previsto, fim_previsto, inicio_real, fim_real, km_programado, km_execucao) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                manutencao.getCarroId(),
                manutencao.getEstacaoServicoId(),
                manutencao.getTipo(),
                manutencao.getStatus(),
                manutencao.getInicioPrevisto(),
                manutencao.getFimPrevisto(),
                manutencao.getInicioReal(),
                manutencao.getFimReal(),
                manutencao.getKmProgramado(),
                manutencao.getKmExecucao());
        manutencao.setId(id);
        return id;
    }

    @Override
    public void atualizar(Manutencao manutencao) {
        this.executar("UPDATE manutencao SET carro_id = ?, estacao_servico_id = ?, tipo = ?, status = ?, inicio_previsto = ?, fim_previsto = ?, inicio_real = ?, fim_real = ?, km_programado = ?, km_execucao = ? WHERE id = ?",
                manutencao.getCarroId(),
                manutencao.getEstacaoServicoId(),
                manutencao.getTipo(),
                manutencao.getStatus(),
                manutencao.getInicioPrevisto(),
                manutencao.getFimPrevisto(),
                manutencao.getInicioReal(),
                manutencao.getFimReal(),
                manutencao.getKmProgramado(),
                manutencao.getKmExecucao(),
                manutencao.getId());
    }

    @Override
    public Optional<Manutencao> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<Manutencao> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM manutencao WHERE id = ?", id);
    }

    @Override
    public boolean existeManutencaoAbertaDoCarroAte(Long carroId, LocalDateTime limite) {
        return this.consultarNumero("SELECT COUNT(*) FROM manutencao WHERE carro_id = ?"
                + " AND status IN ('AGENDADA', 'EM_ANDAMENTO') AND inicio_previsto <= ?", carroId, limite) > 0;
    }

    @Override
    public List<Manutencao> listarPorCarro(Long carroId) {
        return this.consultar(SELECT + " WHERE carro_id = ? ORDER BY inicio_previsto DESC, id DESC", this::mapear, carroId);
    }

    @Override
    public List<Manutencao> listarPorStatus(StatusManutencao status) {
        return this.consultar(SELECT + " WHERE (? IS NULL OR status = ?) ORDER BY inicio_previsto, id", this::mapear, status, status);
    }

    @Override
    public List<Manutencao> listarRevisoesAgendadasDoCarroNoPeriodo(Long carroId, LocalDateTime inicio, LocalDateTime fim) {
        return this.consultar(SELECT + " WHERE carro_id = ? AND tipo = 'REVISAO' AND status = 'AGENDADA'"
                + " AND inicio_previsto <= ? AND fim_previsto >= ? ORDER BY inicio_previsto",
                this::mapear, carroId, fim, inicio);
    }

    @Override
    public Optional<Manutencao> buscarUltimaRevisaoConcluida(Long carroId) {
        return this.consultarUm(SELECT + " WHERE carro_id = ? AND tipo = 'REVISAO' AND status = 'CONCLUIDA'"
                + " ORDER BY COALESCE(fim_real, fim_previsto) DESC, id DESC LIMIT 1", this::mapear, carroId);
    }

    /**
     * Converte a linha corrente do resultado em um {@link Manutencao}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    Manutencao mapear(ResultSet rs) throws SQLException {
        Manutencao manutencao = new Manutencao();
        manutencao.setId(lerLong(rs, "id"));
        manutencao.setCarroId(lerLong(rs, "carro_id"));
        manutencao.setEstacaoServicoId(lerLong(rs, "estacao_servico_id"));
        manutencao.setTipo(lerEnum(rs, "tipo", TipoManutencao.class));
        manutencao.setStatus(lerEnum(rs, "status", StatusManutencao.class));
        manutencao.setInicioPrevisto(lerDataHora(rs, "inicio_previsto"));
        manutencao.setFimPrevisto(lerDataHora(rs, "fim_previsto"));
        manutencao.setInicioReal(lerDataHora(rs, "inicio_real"));
        manutencao.setFimReal(lerDataHora(rs, "fim_real"));
        manutencao.setKmProgramado(lerInteger(rs, "km_programado"));
        manutencao.setKmExecucao(lerInteger(rs, "km_execucao"));
        return manutencao;
    }
}
