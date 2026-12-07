package br.cefet.vocealuga.model.data.dao.customer;

import br.cefet.vocealuga.model.dto.customer.Habilitacao;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code habilitacao}.
 */
public interface HabilitacaoDAO {

    /**
     * Grava um novo registro.
     *
     * @param habilitacao dados a gravar
     * @return identificador gerado
     */
    Long inserir(Habilitacao habilitacao);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param habilitacao dados atualizados
     */
    void atualizar(Habilitacao habilitacao);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<Habilitacao> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<Habilitacao> listarTodos();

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
    List<Habilitacao> listarPorCliente(Long clienteId);

    /**
     * Busca a habilitação pelo país emissor e número.
     *
     * @param paisEmissor país que emitiu o documento
     * @param numero      número do documento
     * @return a habilitação, se existir
     */
    Optional<Habilitacao> buscarPorPaisNumero(String paisEmissor, String numero);
}
