package br.cefet.vocealuga.model.data.dao.fleet;

import br.cefet.vocealuga.model.dto.fleet.CompraCarro;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code compra_carro}.
 */
public interface CompraCarroDAO {

    /**
     * Grava um novo registro.
     *
     * @param compraCarro dados a gravar
     * @return identificador gerado
     */
    Long inserir(CompraCarro compraCarro);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param compraCarro dados atualizados
     */
    void atualizar(CompraCarro compraCarro);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<CompraCarro> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<CompraCarro> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);

    /**
     * Busca o registro de compra de um carro.
     *
     * @param carroId carro
     * @return a compra, se o carro tiver sido comprado pela empresa
     */
    Optional<CompraCarro> buscarPorCarro(Long carroId);
}
