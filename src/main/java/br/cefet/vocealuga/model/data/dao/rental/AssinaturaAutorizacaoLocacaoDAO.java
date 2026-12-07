package br.cefet.vocealuga.model.data.dao.rental;

import br.cefet.vocealuga.model.dto.rental.AssinaturaAutorizacaoLocacao;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code assinatura_autorizacao_locacao}.
 */
public interface AssinaturaAutorizacaoLocacaoDAO {

    /**
     * Grava um novo registro.
     *
     * @param assinaturaAutorizacaoLocacao dados a gravar
     * @return identificador gerado
     */
    Long inserir(AssinaturaAutorizacaoLocacao assinaturaAutorizacaoLocacao);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param assinaturaAutorizacaoLocacao dados atualizados
     */
    void atualizar(AssinaturaAutorizacaoLocacao assinaturaAutorizacaoLocacao);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<AssinaturaAutorizacaoLocacao> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<AssinaturaAutorizacaoLocacao> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);

    /**
     * Lista os motoristas autorizados de uma locação.
     *
     * @param locacaoId locação
     * @return assinaturas da locação
     */
    List<AssinaturaAutorizacaoLocacao> listarPorLocacao(Long locacaoId);
}
