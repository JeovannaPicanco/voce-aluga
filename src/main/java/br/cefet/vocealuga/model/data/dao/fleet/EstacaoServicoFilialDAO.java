package br.cefet.vocealuga.model.data.dao.fleet;

import br.cefet.vocealuga.model.dto.fleet.EstacaoServicoFilial;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code estacao_servico_filial}.
 */
public interface EstacaoServicoFilialDAO {

    /**
     * Grava uma nova associação.
     *
     * @param estacaoServicoFilial dados a gravar
     */
    void inserir(EstacaoServicoFilial estacaoServicoFilial);

    /**
     * Busca a associação pela chave composta.
     *
     * @param estacaoServicoId estação prestadora
     * @param filialId filial atendida
     * @return a associação, se existir
     */
    Optional<EstacaoServicoFilial> buscar(Long estacaoServicoId, Long filialId);

    /**
     * Lista todas as associações.
     *
     * @return associações cadastradas
     */
    List<EstacaoServicoFilial> listarTodos();

    /**
     * Lista as associações de um mesmo valor da primeira chave.
     *
     * @param estacaoServicoId estação prestadora
     * @return associações encontradas
     */
    List<EstacaoServicoFilial> listarPorEstacaoServicoId(Long estacaoServicoId);

    /**
     * Remove a associação.
     *
     * @param estacaoServicoId estação prestadora
     * @param filialId filial atendida
     */
    void excluir(Long estacaoServicoId, Long filialId);
}
