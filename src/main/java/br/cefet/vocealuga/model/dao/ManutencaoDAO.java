package br.cefet.vocealuga.model.dao;

import br.cefet.vocealuga.model.entity.enums.StatusManutencao;
import java.time.LocalDateTime;
import br.cefet.vocealuga.model.entity.Manutencao;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code manutencao}.
 */
public interface ManutencaoDAO {

    /**
     * Grava um novo registro.
     *
     * @param manutencao dados a gravar
     * @return identificador gerado
     */
    Long inserir(Manutencao manutencao);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param manutencao dados atualizados
     */
    void atualizar(Manutencao manutencao);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<Manutencao> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<Manutencao> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);

    /**
     * Verifica se o carro tem manutenção agendada ou em andamento que começa até o limite (RN38).
     *
     * @param carroId carro
     * @param limite  data e hora limite do início previsto
     * @return {@code true} se existe manutenção aberta iniciando até o limite
     */
    boolean existeManutencaoAbertaDoCarroAte(Long carroId, LocalDateTime limite);

    /**
     * Lista as manutenções de um carro, da mais recente para a mais antiga.
     *
     * @param carroId carro
     * @return manutenções do carro, em qualquer situação
     */
    List<Manutencao> listarPorCarro(Long carroId);

    /**
     * Lista as manutenções em uma situação, pela data prevista de início.
     *
     * @param status situação desejada; nulo lista todas
     * @return manutenções encontradas
     */
    List<Manutencao> listarPorStatus(StatusManutencao status);

    /**
     * Lista as revisões agendadas do carro que se sobrepõem ao período (RN07).
     *
     * @param carroId carro
     * @param inicio  início do período
     * @param fim     fim do período
     * @return revisões agendadas, pela ordem de início previsto
     */
    List<Manutencao> listarRevisoesAgendadasDoCarroNoPeriodo(Long carroId, LocalDateTime inicio, LocalDateTime fim);

    /**
     * Busca a revisão concluída mais recente do carro (RN29).
     *
     * @param carroId carro
     * @return a última revisão concluída, se houver
     */
    Optional<Manutencao> buscarUltimaRevisaoConcluida(Long carroId);
}
