package br.cefet.vocealuga.model.data.dao.admin;

import br.cefet.vocealuga.model.dto.admin.Filial;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code filial}.
 */
public interface FilialDAO {

    /**
     * Grava um novo registro.
     *
     * @param filial dados a gravar
     * @return identificador gerado
     */
    Long inserir(Filial filial);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param filial dados atualizados
     */
    void atualizar(Filial filial);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<Filial> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<Filial> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);
}
