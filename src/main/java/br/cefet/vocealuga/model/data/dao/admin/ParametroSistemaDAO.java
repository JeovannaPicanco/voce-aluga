package br.cefet.vocealuga.model.data.dao.admin;

import br.cefet.vocealuga.model.dto.admin.ParametroSistema;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code parametro_sistema}.
 */
public interface ParametroSistemaDAO {

    /**
     * Grava um novo registro.
     *
     * @param parametroSistema dados a gravar
     */
    void inserir(ParametroSistema parametroSistema);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param parametroSistema dados atualizados
     */
    void atualizar(ParametroSistema parametroSistema);

    /**
     * Busca um registro pela chave primária.
     *
     * @param chave chave primária
     * @return o registro, se existir
     */
    Optional<ParametroSistema> buscarPorChave(String chave);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<ParametroSistema> listarTodos();

    /**
     * Remove o registro.
     *
     * @param chave chave primária
     */
    void excluir(String chave);
}
