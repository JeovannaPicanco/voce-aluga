package br.cefet.vocealuga.model.data.dao.customer;

import br.cefet.vocealuga.model.dto.customer.ListaNegra;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code lista_negra}.
 */
public interface ListaNegraDAO {

    /**
     * Grava um novo registro.
     *
     * @param listaNegra dados a gravar
     * @return identificador gerado
     */
    Long inserir(ListaNegra listaNegra);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param listaNegra dados atualizados
     */
    void atualizar(ListaNegra listaNegra);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<ListaNegra> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<ListaNegra> listarTodos();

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
    List<ListaNegra> listarPorCliente(Long clienteId);

    /**
     * Busca a restrição ainda não removida de um cliente.
     *
     * @param clienteId cliente
     * @return a restrição ativa, se houver
     */
    Optional<ListaNegra> buscarAtivaPorCliente(Long clienteId);

    /**
     * Lista as restrições ainda não removidas.
     *
     * @return restrições ativas, das mais recentes para as mais antigas
     */
    List<ListaNegra> listarAtivas();
}
