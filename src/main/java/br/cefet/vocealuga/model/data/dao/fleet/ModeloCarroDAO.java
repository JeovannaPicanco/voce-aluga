package br.cefet.vocealuga.model.data.dao.fleet;

import br.cefet.vocealuga.model.dto.fleet.ModeloCarro;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code modelo_carro}.
 */
public interface ModeloCarroDAO {

    /**
     * Grava um novo registro.
     *
     * @param modeloCarro dados a gravar
     * @return identificador gerado
     */
    Long inserir(ModeloCarro modeloCarro);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param modeloCarro dados atualizados
     */
    void atualizar(ModeloCarro modeloCarro);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<ModeloCarro> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<ModeloCarro> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);

    /**
     * Lista os modelos de um grupo.
     *
     * @param grupoCarroId grupo
     * @return modelos do grupo, por nome
     */
    List<ModeloCarro> listarPorGrupo(Long grupoCarroId);
}
