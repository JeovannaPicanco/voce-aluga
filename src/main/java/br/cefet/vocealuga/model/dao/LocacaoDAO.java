package br.cefet.vocealuga.model.dao;

import br.cefet.vocealuga.model.entity.enums.StatusLocacao;
import java.time.LocalDateTime;
import br.cefet.vocealuga.model.entity.Locacao;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code locacao}.
 */
public interface LocacaoDAO {

    /**
     * Grava um novo registro.
     *
     * @param locacao dados a gravar
     * @return identificador gerado
     */
    Long inserir(Locacao locacao);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param locacao dados atualizados
     */
    void atualizar(Locacao locacao);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<Locacao> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<Locacao> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);

    /**
     * Lista as locações em que o cliente é motorista principal ou autorizado.
     *
     * @param clienteId cliente
     * @return locações, das mais recentes para as mais antigas
     */
    List<Locacao> listarPorCliente(Long clienteId);

    /**
     * Verifica se o cliente, como motorista principal ou autorizado, tem locação
     * programada ou em andamento que se sobrepõe ao período (RN16).
     *
     * @param clienteId cliente
     * @param inicio    início do período
     * @param fim       fim do período
     * @return {@code true} se existe locação conflitante
     */
    boolean existeLocacaoDoClienteNoPeriodo(Long clienteId, LocalDateTime inicio, LocalDateTime fim);

    /**
     * Busca a locação gerada a partir de uma reserva.
     *
     * @param reservaId reserva de origem
     * @return a locação, se já existir
     */
    Optional<Locacao> buscarPorReserva(Long reservaId);

    /**
     * Lista as locações em um estado.
     *
     * @param status estado procurado
     * @return locações no estado, por retirada prevista
     */
    List<Locacao> listarPorStatus(StatusLocacao status);

    /**
     * Conta as locações programadas ou em andamento de carros de um grupo retirados
     * em uma filial cujo período se sobrepõe ao intervalo (RF38). Locações ligadas a
     * reservas ainda não atendidas não são contadas, pois a reserva já ocupa a capacidade.
     *
     * @param filialRetiradaId filial de retirada
     * @param grupoCarroId     grupo do carro
     * @param inicio           início do intervalo
     * @param fim              fim do intervalo
     * @return quantidade de locações que ocupam a capacidade no intervalo
     */
    int contarOcupandoCapacidadeNoPeriodo(Long filialRetiradaId, Long grupoCarroId, LocalDateTime inicio, LocalDateTime fim);
}
