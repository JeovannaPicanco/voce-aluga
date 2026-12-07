package br.cefet.vocealuga.model.data.dao.customer;

import br.cefet.vocealuga.model.dto.customer.Cliente;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code cliente}.
 */
public interface ClienteDAO {

    /**
     * Grava um novo registro.
     *
     * @param cliente dados a gravar
     * @return identificador gerado
     */
    Long inserir(Cliente cliente);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param cliente dados atualizados
     */
    void atualizar(Cliente cliente);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<Cliente> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<Cliente> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);

    /**
     * Busca o cliente pelo CPF.
     *
     * @param cpf CPF com 11 dígitos
     * @return o cliente, se existir
     */
    Optional<Cliente> buscarPorCpf(String cpf);

    /**
     * Pesquisa clientes por trecho do nome ou do CPF.
     *
     * @param texto trecho procurado; vazio lista todos
     * @return clientes encontrados, em ordem de nome
     */
    List<Cliente> pesquisar(String texto);
}
