package br.cefet.vocealuga.model.data.dao.admin;

import br.cefet.vocealuga.model.dto.admin.Auditoria;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code auditoria}.
 */
public interface AuditoriaDAO {

    /**
     * Grava um novo registro.
     *
     * @param auditoria dados a gravar
     * @return identificador gerado
     */
    Long inserir(Auditoria auditoria);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param auditoria dados atualizados
     */
    void atualizar(Auditoria auditoria);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<Auditoria> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<Auditoria> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);
}
