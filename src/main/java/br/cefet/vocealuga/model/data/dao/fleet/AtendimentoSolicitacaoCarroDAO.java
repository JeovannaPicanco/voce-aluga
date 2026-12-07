package br.cefet.vocealuga.model.data.dao.fleet;

import br.cefet.vocealuga.model.dto.fleet.AtendimentoSolicitacaoCarro;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code atendimento_solicitacao_carro}.
 */
public interface AtendimentoSolicitacaoCarroDAO {

    /**
     * Grava uma nova associação.
     *
     * @param atendimentoSolicitacaoCarro dados a gravar
     */
    void inserir(AtendimentoSolicitacaoCarro atendimentoSolicitacaoCarro);

    /**
     * Busca a associação pela chave composta.
     *
     * @param solicitacaoCarroId pedido atendido
     * @param transferenciaCarroId movimentação correspondente
     * @return a associação, se existir
     */
    Optional<AtendimentoSolicitacaoCarro> buscar(Long solicitacaoCarroId, Long transferenciaCarroId);

    /**
     * Lista todas as associações.
     *
     * @return associações cadastradas
     */
    List<AtendimentoSolicitacaoCarro> listarTodos();

    /**
     * Lista as associações de um mesmo valor da primeira chave.
     *
     * @param solicitacaoCarroId pedido atendido
     * @return associações encontradas
     */
    List<AtendimentoSolicitacaoCarro> listarPorSolicitacaoCarroId(Long solicitacaoCarroId);

    /**
     * Remove a associação.
     *
     * @param solicitacaoCarroId pedido atendido
     * @param transferenciaCarroId movimentação correspondente
     */
    void excluir(Long solicitacaoCarroId, Long transferenciaCarroId);
}
