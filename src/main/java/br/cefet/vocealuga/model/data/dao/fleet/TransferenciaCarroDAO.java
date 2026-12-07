package br.cefet.vocealuga.model.data.dao.fleet;

import br.cefet.vocealuga.model.dto.fleet.TransferenciaCarro;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code transferencia_carro}.
 */
public interface TransferenciaCarroDAO {

    /**
     * Grava um novo registro.
     *
     * @param transferenciaCarro dados a gravar
     * @return identificador gerado
     */
    Long inserir(TransferenciaCarro transferenciaCarro);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param transferenciaCarro dados atualizados
     */
    void atualizar(TransferenciaCarro transferenciaCarro);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<TransferenciaCarro> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<TransferenciaCarro> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);
}
