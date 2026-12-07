package br.cefet.vocealuga.model.data.dao.fleet;

import br.cefet.vocealuga.model.dto.fleet.LocadoraExterna;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code locadora_externa}.
 */
public interface LocadoraExternaDAO {

    /**
     * Grava um novo registro.
     *
     * @param locadoraExterna dados a gravar
     * @return identificador gerado
     */
    Long inserir(LocadoraExterna locadoraExterna);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param locadoraExterna dados atualizados
     */
    void atualizar(LocadoraExterna locadoraExterna);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<LocadoraExterna> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<LocadoraExterna> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);
}
