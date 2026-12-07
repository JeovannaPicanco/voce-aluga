package br.cefet.vocealuga.model.data.dao.rental;

import br.cefet.vocealuga.model.dto.rental.SolicitacaoExtensaoLocacao;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code solicitacao_extensao_locacao}.
 */
public interface SolicitacaoExtensaoLocacaoDAO {

    /**
     * Grava um novo registro.
     *
     * @param solicitacaoExtensaoLocacao dados a gravar
     * @return identificador gerado
     */
    Long inserir(SolicitacaoExtensaoLocacao solicitacaoExtensaoLocacao);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param solicitacaoExtensaoLocacao dados atualizados
     */
    void atualizar(SolicitacaoExtensaoLocacao solicitacaoExtensaoLocacao);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<SolicitacaoExtensaoLocacao> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<SolicitacaoExtensaoLocacao> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);

    /**
     * Lista as solicitações de extensão de uma locação.
     *
     * @param locacaoId locação
     * @return solicitações, das mais recentes para as mais antigas
     */
    List<SolicitacaoExtensaoLocacao> listarPorLocacao(Long locacaoId);
}
