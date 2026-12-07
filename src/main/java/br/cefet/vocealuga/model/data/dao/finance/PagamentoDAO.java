package br.cefet.vocealuga.model.data.dao.finance;

import br.cefet.vocealuga.model.dto.finance.Pagamento;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code pagamento}.
 */
public interface PagamentoDAO {

    /**
     * Grava um novo registro.
     *
     * @param pagamento dados a gravar
     * @return identificador gerado
     */
    Long inserir(Pagamento pagamento);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param pagamento dados atualizados
     */
    void atualizar(Pagamento pagamento);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<Pagamento> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<Pagamento> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);

    /**
     * Lista os registros de uma nota fiscal.
     *
     * @param notaFiscalId nota fiscal
     * @return registros da nota
     */
    List<Pagamento> listarPorNotaFiscal(Long notaFiscalId);
}
