package br.cefet.vocealuga.model.data.dao.fleet;

import br.cefet.vocealuga.model.dto.fleet.VendaCarro;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code venda_carro}.
 */
public interface VendaCarroDAO {

    /**
     * Grava um novo registro.
     *
     * @param vendaCarro dados a gravar
     * @return identificador gerado
     */
    Long inserir(VendaCarro vendaCarro);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param vendaCarro dados atualizados
     */
    void atualizar(VendaCarro vendaCarro);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<VendaCarro> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<VendaCarro> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);
}
