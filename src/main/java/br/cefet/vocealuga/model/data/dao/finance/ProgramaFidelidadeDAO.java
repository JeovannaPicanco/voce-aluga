package br.cefet.vocealuga.model.data.dao.finance;

import br.cefet.vocealuga.model.dto.finance.ProgramaFidelidade;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code programa_fidelidade}.
 */
public interface ProgramaFidelidadeDAO {

    /**
     * Grava um novo registro.
     *
     * @param programaFidelidade dados a gravar
     * @return identificador gerado
     */
    Long inserir(ProgramaFidelidade programaFidelidade);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param programaFidelidade dados atualizados
     */
    void atualizar(ProgramaFidelidade programaFidelidade);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<ProgramaFidelidade> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<ProgramaFidelidade> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);
}
