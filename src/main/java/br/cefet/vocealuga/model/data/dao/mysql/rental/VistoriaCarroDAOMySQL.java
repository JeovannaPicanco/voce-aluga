package br.cefet.vocealuga.model.data.dao.mysql.rental;

import br.cefet.vocealuga.model.data.dao.mysql.DAOMySQL;
import br.cefet.vocealuga.model.data.dao.rental.VistoriaCarroDAO;
import br.cefet.vocealuga.model.dto.enums.TipoVistoria;
import br.cefet.vocealuga.model.dto.rental.VistoriaCarro;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link VistoriaCarroDAO} para MySQL.
 */
public class VistoriaCarroDAOMySQL extends DAOMySQL implements VistoriaCarroDAO {

    /** Consulta base com todas as colunas da tabela. */
    private static final String SELECT = "SELECT id, locacao_id, carro_id, funcionario_id, tipo, realizada_em, condicoes, aprovada FROM vistoria_carro";

    @Override
    public Long inserir(VistoriaCarro vistoriaCarro) {
        Long id = this.inserirRetornandoId("INSERT INTO vistoria_carro (locacao_id, carro_id, funcionario_id, tipo, realizada_em, condicoes, aprovada) VALUES (?, ?, ?, ?, ?, ?, ?)",
                vistoriaCarro.getLocacaoId(),
                vistoriaCarro.getCarroId(),
                vistoriaCarro.getFuncionarioId(),
                vistoriaCarro.getTipo(),
                vistoriaCarro.getRealizadaEm(),
                vistoriaCarro.getCondicoes(),
                vistoriaCarro.getAprovada());
        vistoriaCarro.setId(id);
        return id;
    }

    @Override
    public void atualizar(VistoriaCarro vistoriaCarro) {
        this.executar("UPDATE vistoria_carro SET locacao_id = ?, carro_id = ?, funcionario_id = ?, tipo = ?, realizada_em = ?, condicoes = ?, aprovada = ? WHERE id = ?",
                vistoriaCarro.getLocacaoId(),
                vistoriaCarro.getCarroId(),
                vistoriaCarro.getFuncionarioId(),
                vistoriaCarro.getTipo(),
                vistoriaCarro.getRealizadaEm(),
                vistoriaCarro.getCondicoes(),
                vistoriaCarro.getAprovada(),
                vistoriaCarro.getId());
    }

    @Override
    public Optional<VistoriaCarro> buscarPorId(Long id) {
        return this.consultarUm(SELECT + " WHERE id = ?", this::mapear, id);
    }

    @Override
    public List<VistoriaCarro> listarTodos() {
        return this.consultar(SELECT + " ORDER BY id", this::mapear);
    }

    @Override
    public void excluir(Long id) {
        this.executar("DELETE FROM vistoria_carro WHERE id = ?", id);
    }

    /**
     * Converte a linha corrente do resultado em um {@link VistoriaCarro}.
     *
     * @param rs resultado posicionado na linha
     * @return objeto preenchido
     * @throws SQLException se uma coluna não puder ser lida
     */
    VistoriaCarro mapear(ResultSet rs) throws SQLException {
        VistoriaCarro vistoriaCarro = new VistoriaCarro();
        vistoriaCarro.setId(lerLong(rs, "id"));
        vistoriaCarro.setLocacaoId(lerLong(rs, "locacao_id"));
        vistoriaCarro.setCarroId(lerLong(rs, "carro_id"));
        vistoriaCarro.setFuncionarioId(lerLong(rs, "funcionario_id"));
        vistoriaCarro.setTipo(lerEnum(rs, "tipo", TipoVistoria.class));
        vistoriaCarro.setRealizadaEm(lerDataHora(rs, "realizada_em"));
        vistoriaCarro.setCondicoes(rs.getString("condicoes"));
        vistoriaCarro.setAprovada(lerBoolean(rs, "aprovada"));
        return vistoriaCarro;
    }
}
