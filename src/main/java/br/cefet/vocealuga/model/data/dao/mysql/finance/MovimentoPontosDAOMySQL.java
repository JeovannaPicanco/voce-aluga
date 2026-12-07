package br.cefet.vocealuga.model.data.dao.mysql.finance;

import br.cefet.vocealuga.model.data.dao.finance.MovimentoPontosDAO;
import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.dto.enums.TipoMovimentoPontos;
import br.cefet.vocealuga.model.dto.finance.MovimentoPontos;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link MovimentoPontosDAO} para MySQL.
 */
public class MovimentoPontosDAOMySQL extends DAOMySQL implements MovimentoPontosDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, cliente_fidelidade_id, locacao_id, reserva_id, tipo, pontos, ocorrido_em, validade_em FROM movimento_pontos";

    @Override
    public Long inserir(MovimentoPontos movimentoPontos) {
        Long id = this.inserirRetornandoId("INSERT INTO movimento_pontos (cliente_fidelidade_id, locacao_id, reserva_id, tipo, pontos, ocorrido_em, validade_em) VALUES (?, ?, ?, ?, ?, ?, ?)",
                movimentoPontos.getClienteFidelidadeId(),
                movimentoPontos.getLocacaoId(),
                movimentoPontos.getReservaId(),
                movimentoPontos.getTipo(),
                movimentoPontos.getPontos(),
                movimentoPontos.getOcorridoEm(),
                movimentoPontos.getValidadeEm());
        movimentoPontos.setId(id);
        return id;
    }

    @Override
    public void atualizar(MovimentoPontos movimentoPontos) {
        this.executar("UPDATE movimento_pontos SET cliente_fidelidade_id = ?, locacao_id = ?, reserva_id = ?, tipo = ?, pontos = ?, ocorrido_em = ?, validade_em = ? WHERE id = ?",
                movimentoPontos.getClienteFidelidadeId(),
                movimentoPontos.getLocacaoId(),
                movimentoPontos.getReservaId(),
                movimentoPontos.getTipo(),
                movimentoPontos.getPontos(),
                movimentoPontos.getOcorridoEm(),
                movimentoPontos.getValidadeEm(),
                movimentoPontos.getId());
    }

    @Override
    public Optional<MovimentoPontos> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<MovimentoPontos> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM movimento_pontos WHERE id = ?", id);
    }

    @Override
    public List<MovimentoPontos> listarPorClienteFidelidade(Long clienteFidelidadeId) {
        return this.consultar(SELECT + " WHERE cliente_fidelidade_id = ? ORDER BY ocorrido_em, id", this::mapear, clienteFidelidadeId);
    }

    @Override
    public List<MovimentoPontos> listarPorLocacao(Long locacaoId) {
        return this.consultar(SELECT + " WHERE locacao_id = ? ORDER BY ocorrido_em, id", this::mapear, locacaoId);
    }

    @Override
    public List<MovimentoPontos> listarPorReserva(Long reservaId) {
        return this.consultar(SELECT + " WHERE reserva_id = ? ORDER BY ocorrido_em, id", this::mapear, reservaId);
    }

    /**
     * Converte a linha corrente do resultado em um {@link MovimentoPontos}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    MovimentoPontos mapear(ResultSet rs) throws SQLException {
        MovimentoPontos movimentoPontos = new MovimentoPontos();
        movimentoPontos.setId(lerLong(rs, "id"));
        movimentoPontos.setClienteFidelidadeId(lerLong(rs, "cliente_fidelidade_id"));
        movimentoPontos.setLocacaoId(lerLong(rs, "locacao_id"));
        movimentoPontos.setReservaId(lerLong(rs, "reserva_id"));
        movimentoPontos.setTipo(lerEnum(rs, "tipo", TipoMovimentoPontos.class));
        movimentoPontos.setPontos(lerInteger(rs, "pontos"));
        movimentoPontos.setOcorridoEm(lerDataHora(rs, "ocorrido_em"));
        movimentoPontos.setValidadeEm(lerDataHora(rs, "validade_em"));
        return movimentoPontos;
    }
}
