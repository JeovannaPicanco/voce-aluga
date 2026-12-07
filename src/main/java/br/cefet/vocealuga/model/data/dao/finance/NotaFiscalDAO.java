package br.cefet.vocealuga.model.data.dao.finance;

import br.cefet.vocealuga.model.dto.finance.NotaFiscal;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code nota_fiscal}.
 */
public interface NotaFiscalDAO {

    /**
     * Grava um novo registro.
     *
     * @param notaFiscal dados a gravar
     * @return identificador gerado
     */
    Long inserir(NotaFiscal notaFiscal);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param notaFiscal dados atualizados
     */
    void atualizar(NotaFiscal notaFiscal);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<NotaFiscal> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<NotaFiscal> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);

    /**
     * Busca a nota fiscal de uma locação.
     *
     * @param locacaoId locação
     * @return o registro, se existir
     */
    Optional<NotaFiscal> buscarPorLocacao(Long locacaoId);
}
