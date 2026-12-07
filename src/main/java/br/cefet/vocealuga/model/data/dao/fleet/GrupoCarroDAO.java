package br.cefet.vocealuga.model.data.dao.fleet;

import br.cefet.vocealuga.model.dto.fleet.GrupoCarro;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code grupo_carro}.
 */
public interface GrupoCarroDAO {

    /**
     * Grava um novo registro.
     *
     * @param grupoCarro dados a gravar
     * @return identificador gerado
     */
    Long inserir(GrupoCarro grupoCarro);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param grupoCarro dados atualizados
     */
    void atualizar(GrupoCarro grupoCarro);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<GrupoCarro> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<GrupoCarro> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);

    /**
     * Busca o grupo pelo código comercial.
     *
     * @param codigo código do grupo, como "A"
     * @return o grupo, se existir
     */
    Optional<GrupoCarro> buscarPorCodigo(String codigo);

    /**
     * Lista os grupos da categoria mais baixa para a mais alta.
     *
     * @return grupos ordenados por {@code ordem_upgrade}
     */
    List<GrupoCarro> listarPorOrdemUpgrade();
}
