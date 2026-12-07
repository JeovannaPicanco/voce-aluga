package br.cefet.vocealuga.model.data.dao.customer;

import br.cefet.vocealuga.model.dto.customer.OcorrenciaCliente;
import br.cefet.vocealuga.model.dto.enums.TipoOcorrencia;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code ocorrencia_cliente}.
 */
public interface OcorrenciaClienteDAO {

    /**
     * Grava um novo registro.
     *
     * @param ocorrenciaCliente dados a gravar
     * @return identificador gerado
     */
    Long inserir(OcorrenciaCliente ocorrenciaCliente);

    /**
     * Atualiza todos os campos do registro.
     *
     * @param ocorrenciaCliente dados atualizados
     */
    void atualizar(OcorrenciaCliente ocorrenciaCliente);

    /**
     * Busca um registro pela chave primária.
     *
     * @param id chave primária
     * @return o registro, se existir
     */
    Optional<OcorrenciaCliente> buscarPorId(Long id);

    /**
     * Lista todos os registros.
     *
     * @return registros cadastrados
     */
    List<OcorrenciaCliente> listarTodos();

    /**
     * Remove o registro.
     *
     * @param id chave primária
     */
    void excluir(Long id);

    /**
     * Lista os registros de um cliente.
     *
     * @param clienteId cliente
     * @return registros do cliente
     */
    List<OcorrenciaCliente> listarPorCliente(Long clienteId);

    /**
     * Conta as ocorrências de acidente e de problema de pagamento de um cliente.
     *
     * @param clienteId cliente
     * @return quantidade de ocorrências negativas
     */
    long contarNegativasPorCliente(Long clienteId);

    /**
     * Lista as ocorrências de um tipo associadas a uma locação.
     *
     * @param locacaoId locação
     * @param tipo      classe da ocorrência
     * @return ocorrências, das mais recentes para as mais antigas
     */
    List<OcorrenciaCliente> listarPorLocacaoETipo(Long locacaoId, TipoOcorrencia tipo);
}
