package br.cefet.vocealuga.model.data.dao.customer;

import br.cefet.vocealuga.model.dto.customer.CartaoCredito;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code cartao_credito}.
 */
public interface CartaoCreditoDAO {

    /**
     * Grava um novo registro.
     *
     * @param cartaoCredito dados a gravar
     * @return identificador gerado
     */
    Long inserir(CartaoCredito cartaoCredito);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param cartaoCredito dados atualizados
     */
    void atualizar(CartaoCredito cartaoCredito);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<CartaoCredito> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<CartaoCredito> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);

    /**
     * Lista os registros de um cliente.
     *
     * @param clienteId cliente
     * @return registros do cliente
     */
    List<CartaoCredito> listarPorCliente(Long clienteId);

    /**
     * Busca o cartão pelo token do provedor.
     *
     * @param token token de referência
     * @return o cartão, se existir
     */
    Optional<CartaoCredito> buscarPorToken(String token);
}
