package br.cefet.vocealuga.model.data.dao.customer;

import br.cefet.vocealuga.model.dto.customer.SeguroMotorista;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code seguro_motorista}.
 */
public interface SeguroMotoristaDAO {

    /**
     * Grava um novo registro.
     *
     * @param seguroMotorista dados a gravar
     * @return identificador gerado
     */
    Long inserir(SeguroMotorista seguroMotorista);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param seguroMotorista dados atualizados
     */
    void atualizar(SeguroMotorista seguroMotorista);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<SeguroMotorista> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<SeguroMotorista> listarTodos();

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
    List<SeguroMotorista> listarPorCliente(Long clienteId);
}
