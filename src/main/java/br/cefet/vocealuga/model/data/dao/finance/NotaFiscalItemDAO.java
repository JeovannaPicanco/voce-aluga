package br.cefet.vocealuga.model.data.dao.finance;

import br.cefet.vocealuga.model.dto.finance.NotaFiscalItem;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code nota_fiscal_item}.
 */
public interface NotaFiscalItemDAO {

    /**
     * Grava um novo registro.
     *
     * @param notaFiscalItem dados a gravar
     * @return identificador gerado
     */
    Long inserir(NotaFiscalItem notaFiscalItem);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param notaFiscalItem dados atualizados
     */
    void atualizar(NotaFiscalItem notaFiscalItem);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<NotaFiscalItem> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<NotaFiscalItem> listarTodos();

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
    List<NotaFiscalItem> listarPorNotaFiscal(Long notaFiscalId);
}
