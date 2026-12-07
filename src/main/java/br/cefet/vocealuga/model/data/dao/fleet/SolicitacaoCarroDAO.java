package br.cefet.vocealuga.model.data.dao.fleet;

import br.cefet.vocealuga.model.dto.fleet.SolicitacaoCarro;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code solicitacao_carro}.
 */
public interface SolicitacaoCarroDAO {

    /**
     * Grava um novo registro.
     *
     * @param solicitacaoCarro dados a gravar
     * @return identificador gerado
     */
    Long inserir(SolicitacaoCarro solicitacaoCarro);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param solicitacaoCarro dados atualizados
     */
    void atualizar(SolicitacaoCarro solicitacaoCarro);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<SolicitacaoCarro> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<SolicitacaoCarro> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);
}
