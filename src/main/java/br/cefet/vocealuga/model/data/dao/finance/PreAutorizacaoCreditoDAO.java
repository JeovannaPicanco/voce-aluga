package br.cefet.vocealuga.model.data.dao.finance;

import br.cefet.vocealuga.model.dto.finance.PreAutorizacaoCredito;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code pre_autorizacao_credito}.
 */
public interface PreAutorizacaoCreditoDAO {

    /**
     * Grava um novo registro.
     *
     * @param preAutorizacaoCredito dados a gravar
     * @return identificador gerado
     */
    Long inserir(PreAutorizacaoCredito preAutorizacaoCredito);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param preAutorizacaoCredito dados atualizados
     */
    void atualizar(PreAutorizacaoCredito preAutorizacaoCredito);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<PreAutorizacaoCredito> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<PreAutorizacaoCredito> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);

    /**
     * Lista as pré-autorizações de crédito de um contrato.
     *
     * @param contratoId contrato garantido
     * @return pré-autorizações, das mais recentes para as mais antigas
     */
    List<PreAutorizacaoCredito> listarPorContrato(Long contratoId);
}
