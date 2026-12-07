package br.cefet.vocealuga.model.dao;

import java.time.LocalDateTime;
import br.cefet.vocealuga.model.entity.Carro;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code carro}.
 */
public interface CarroDAO {

    /**
     * Grava um novo registro.
     *
     * @param carro dados a gravar
     * @return identificador gerado
     */
    Long inserir(Carro carro);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param carro dados atualizados
     */
    void atualizar(Carro carro);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<Carro> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<Carro> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);

    /**
     * Lista carros próprios livres para um período, do de menor para o de maior
     * quilometragem (RN02).
     * <p>
     * Um carro está livre quando está disponível ou reservado, presente na filial
     * indicada e não possui, no período, alocação ativa de reserva, locação
     * programada ou em andamento, nem manutenção agendada ou em andamento.
     *
     * @param filialPresencaId filial onde o carro deve estar; nulo aceita qualquer filial
     * @param grupoCarroId     grupo do carro; nulo aceita qualquer grupo
     * @param inicio           início do período
     * @param fim              fim do período
     * @return carros livres
     */
    List<Carro> listarLivres(Long filialPresencaId, Long grupoCarroId, LocalDateTime inicio, LocalDateTime fim);

    /**
     * Lista os carros presentes em uma filial.
     *
     * @param filialPresencaId filial
     * @return carros fisicamente presentes na filial
     */
    List<Carro> listarPorFilialPresenca(Long filialPresencaId);

    /**
     * Busca um carro pela placa.
     *
     * @param placa placa do veículo
     * @return o carro, se existir
     */
    Optional<Carro> buscarPorPlaca(String placa);

    /**
     * Busca um carro pelo chassi.
     *
     * @param chassi chassi do veículo
     * @return o carro, se existir
     */
    Optional<Carro> buscarPorChassi(String chassi);

    /**
     * Verifica se o carro tem, em algum momento do período, locação programada ou
     * em andamento ou alocação ativa a uma reserva ainda não retirada.
     *
     * @param carroId carro
     * @param inicio  início do período
     * @param fim     fim do período
     * @return {@code true} se o carro já está comprometido no período
     */
    boolean existeLocacaoOuAlocacaoDoCarroNoPeriodo(Long carroId, LocalDateTime inicio, LocalDateTime fim);

    /**
     * Verifica se o carro estaria livre no período caso a alocação de uma reserva
     * fosse desfeita, usado no upgrade em cascata (RF14).
     *
     * @param carroId           carro
     * @param reservaIgnoradaId reserva cuja alocação não deve ser considerada conflito
     * @param inicio            início do período
     * @param fim               fim do período
     * @return {@code true} se não há outro compromisso do carro no período
     */
    boolean estaLivreIgnorandoReserva(Long carroId, Long reservaIgnoradaId, LocalDateTime inicio, LocalDateTime fim);

    /**
     * Lista carros próprios de um grupo, presentes na filial, cujo único impedimento no
     * período é uma revisão ainda agendada (RN07, RN30), ordenados por menor quilometragem.
     *
     * @param filialPresencaId filial onde o carro está
     * @param grupoCarroId     grupo do carro
     * @param inicio           início do período
     * @param fim              fim do período
     * @return carros que só estão impedidos por revisão agendada
     */
    List<Carro> listarImpedidosSomentePorRevisaoAgendada(Long filialPresencaId, Long grupoCarroId, LocalDateTime inicio, LocalDateTime fim);
}
