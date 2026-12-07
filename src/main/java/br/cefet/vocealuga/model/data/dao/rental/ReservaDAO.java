package br.cefet.vocealuga.model.data.dao.rental;

import br.cefet.vocealuga.model.dto.enums.StatusReserva;
import br.cefet.vocealuga.model.dto.rental.Reserva;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code reserva}.
 */
public interface ReservaDAO {

    /**
     * Grava um novo registro.
     *
     * @param reserva dados a gravar
     * @return identificador gerado
     */
    Long inserir(Reserva reserva);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param reserva dados atualizados
     */
    void atualizar(Reserva reserva);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<Reserva> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<Reserva> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);

    /**
     * Lista as reservas de um cliente.
     *
     * @param clienteId cliente
     * @return reservas, das mais recentes para as mais antigas
     */
    List<Reserva> listarPorCliente(Long clienteId);

    /**
     * Lista as reservas em um estado.
     *
     * @param status estado procurado
     * @return reservas no estado, por retirada prevista
     */
    List<Reserva> listarPorStatus(StatusReserva status);

    /**
     * Conta as reservas não canceladas (pendentes, confirmadas ou alocadas) de um grupo
     * em uma filial de retirada cujo período se sobrepõe ao intervalo.
     *
     * @param filialRetiradaId filial de retirada
     * @param grupoCarroId     grupo reservado
     * @param inicio           início do intervalo
     * @param fim              fim do intervalo
     * @return quantidade de reservas que ocupam a capacidade no intervalo
     */
    int contarOcupandoCapacidadeNoPeriodo(Long filialRetiradaId, Long grupoCarroId, LocalDateTime inicio, LocalDateTime fim);
}
