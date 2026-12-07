package br.cefet.vocealuga.model.data.dao.rental;

import br.cefet.vocealuga.model.dto.rental.Contrato;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code contrato}.
 */
public interface ContratoDAO {

    /**
     * Grava um novo registro.
     *
     * @param contrato dados a gravar
     * @return identificador gerado
     */
    Long inserir(Contrato contrato);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param contrato dados atualizados
     */
    void atualizar(Contrato contrato);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<Contrato> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<Contrato> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);

    /**
     * Busca o contrato de uma locação.
     *
     * @param locacaoId locação
     * @return o registro, se existir
     */
    Optional<Contrato> buscarPorLocacao(Long locacaoId);
}
