package br.cefet.vocealuga.model.data.dao.finance;

import br.cefet.vocealuga.model.dto.finance.ClienteFidelidade;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code cliente_fidelidade}.
 */
public interface ClienteFidelidadeDAO {

    /**
     * Grava um novo registro.
     *
     * @param clienteFidelidade dados a gravar
     * @return identificador gerado
     */
    Long inserir(ClienteFidelidade clienteFidelidade);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param clienteFidelidade dados atualizados
     */
    void atualizar(ClienteFidelidade clienteFidelidade);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<ClienteFidelidade> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<ClienteFidelidade> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);

    /**
     * Busca a participação ativa de um cliente no programa de fidelidade.
     *
     * @param clienteId cliente
     * @return a participação com status ATIVO, se houver
     */
    Optional<ClienteFidelidade> buscarAtivaPorCliente(Long clienteId);

    /**
     * Busca a participação de um cliente em um programa, em qualquer situação.
     *
     * @param clienteId           cliente
     * @param programaFidelidadeId programa de fidelidade
     * @return a participação, se houver
     */
    Optional<ClienteFidelidade> buscarPorClienteEPrograma(Long clienteId, Long programaFidelidadeId);
}
