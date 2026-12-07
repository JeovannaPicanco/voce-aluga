package br.cefet.vocealuga.model.data.dao.fleet;

import br.cefet.vocealuga.model.dto.fleet.EstacaoServico;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code estacao_servico}.
 */
public interface EstacaoServicoDAO {

    /**
     * Grava um novo registro.
     *
     * @param estacaoServico dados a gravar
     * @return identificador gerado
     */
    Long inserir(EstacaoServico estacaoServico);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param estacaoServico dados atualizados
     */
    void atualizar(EstacaoServico estacaoServico);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<EstacaoServico> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<EstacaoServico> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);

    /**
     * Lista as estações de serviço ativas associadas a uma filial.
     *
     * @param filialId filial atendida
     * @return estações ativas, por nome
     */
    List<EstacaoServico> listarAtivasQueAtendemFilial(Long filialId);
}
