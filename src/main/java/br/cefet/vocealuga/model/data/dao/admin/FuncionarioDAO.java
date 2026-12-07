package br.cefet.vocealuga.model.data.dao.admin;

import br.cefet.vocealuga.model.dto.admin.Funcionario;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code funcionario}.
 */
public interface FuncionarioDAO {

    /**
     * Grava um novo registro.
     *
     * @param funcionario dados a gravar
     * @return identificador gerado
     */
    Long inserir(Funcionario funcionario);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param funcionario dados atualizados
     */
    void atualizar(Funcionario funcionario);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<Funcionario> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<Funcionario> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);

    /**
     * Busca o funcionário pelo login de acesso.
     *
     * @param login login de acesso informado pelo usuário
     * @return o funcionário, se existir
     */
    Optional<Funcionario> buscarPorLogin(String login);
}
