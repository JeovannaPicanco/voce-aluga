package br.cefet.vocealuga.model.data.dao.finance;

import br.cefet.vocealuga.model.dto.finance.MovimentoPontos;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code movimento_pontos}.
 */
public interface MovimentoPontosDAO {

    /**
     * Grava um novo registro.
     *
     * @param movimentoPontos dados a gravar
     * @return identificador gerado
     */
    Long inserir(MovimentoPontos movimentoPontos);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param movimentoPontos dados atualizados
     */
    void atualizar(MovimentoPontos movimentoPontos);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<MovimentoPontos> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<MovimentoPontos> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);

    /**
     * Lista os movimentos de uma conta de pontos em ordem cronológica.
     *
     * @param clienteFidelidadeId conta de pontos
     * @return movimentos ordenados por data e identificador
     */
    List<MovimentoPontos> listarPorClienteFidelidade(Long clienteFidelidadeId);

    /**
     * Lista os movimentos de pontos ligados a uma locação.
     *
     * @param locacaoId locação de origem ou de resgate
     * @return movimentos da locação
     */
    List<MovimentoPontos> listarPorLocacao(Long locacaoId);

    /**
     * Lista os movimentos de pontos ligados a uma reserva (locação gratuita).
     *
     * @param reservaId reserva
     * @return movimentos da reserva
     */
    List<MovimentoPontos> listarPorReserva(Long reservaId);
}
