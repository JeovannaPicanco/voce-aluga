package br.cefet.vocealuga.model.data.dao.rental;

import br.cefet.vocealuga.model.dto.rental.AlocacaoReserva;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code alocacao_reserva}.
 */
public interface AlocacaoReservaDAO {

    /**
     * Grava um novo registro.
     *
     * @param alocacaoReserva dados a gravar
     * @return identificador gerado
     */
    Long inserir(AlocacaoReserva alocacaoReserva);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param alocacaoReserva dados atualizados
     */
    void atualizar(AlocacaoReserva alocacaoReserva);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<AlocacaoReserva> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<AlocacaoReserva> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);

    /**
     * Busca a alocação vigente de uma reserva.
     *
     * @param reservaId reserva atendida
     * @return a alocação com status ATIVA, se houver
     */
    Optional<AlocacaoReserva> buscarAtivaPorReserva(Long reservaId);

    /**
     * Verifica se o carro está alocado a uma reserva ainda não atendida cuja retirada é anterior ao limite.
     *
     * @param carroId carro
     * @param limite  data e hora limite da retirada prevista
     * @return {@code true} se existe reserva alocada ao carro com retirada antes do limite
     */
    boolean existeReservaAlocadaAoCarroComRetiradaAte(Long carroId, LocalDateTime limite);

    /**
     * Verifica se o carro tem alocação ativa para outra reserva ainda não atendida.
     *
     * @param carroId           carro
     * @param reservaIgnoradaId reserva que não deve ser considerada
     * @return {@code true} se o carro continua comprometido com outra reserva
     */
    boolean existeOutraAtivaDoCarro(Long carroId, Long reservaIgnoradaId);
}
