package br.cefet.vocealuga.model.data.dao.rental;

import br.cefet.vocealuga.model.dto.rental.VistoriaCarro;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code vistoria_carro}.
 */
public interface VistoriaCarroDAO {

    /**
     * Grava um novo registro.
     *
     * @param vistoriaCarro dados a gravar
     * @return identificador gerado
     */
    Long inserir(VistoriaCarro vistoriaCarro);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param vistoriaCarro dados atualizados
     */
    void atualizar(VistoriaCarro vistoriaCarro);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<VistoriaCarro> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<VistoriaCarro> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);
}
