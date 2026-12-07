package br.cefet.vocealuga.model.data.dao.fleet;

import br.cefet.vocealuga.model.dto.fleet.LocacaoCarroConcorrente;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code locacao_carro_concorrente}.
 */
public interface LocacaoCarroConcorrenteDAO {

    /**
     * Grava um novo registro.
     *
     * @param locacaoCarroConcorrente dados a gravar
     * @return identificador gerado
     */
    Long inserir(LocacaoCarroConcorrente locacaoCarroConcorrente);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param locacaoCarroConcorrente dados atualizados
     */
    void atualizar(LocacaoCarroConcorrente locacaoCarroConcorrente);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<LocacaoCarroConcorrente> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<LocacaoCarroConcorrente> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);
}
