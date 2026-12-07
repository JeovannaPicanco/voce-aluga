package br.cefet.vocealuga.model.data.dao.admin;

import br.cefet.vocealuga.model.dto.admin.FilialGrupoCota;
import java.util.List;
import java.util.Optional;

/**
 * Acesso aos dados da tabela {@code filial_grupo_cota}.
 */
public interface FilialGrupoCotaDAO {

    /**
     * Grava uma nova associação.
     *
     * @param filialGrupoCota dados a gravar
     */
    void inserir(FilialGrupoCota filialGrupoCota);

    /**
     * Busca a associação pela chave composta.
     *
     * @param filialId filial da cota
     * @param grupoCarroId grupo da cota
     * @return a associação, se existir
     */
    Optional<FilialGrupoCota> buscar(Long filialId, Long grupoCarroId);

    /**
     * Lista todas as associações.
     *
     * @return associações cadastradas
     */
    List<FilialGrupoCota> listarTodos();

    /**
     * Lista as associações de um mesmo valor da primeira chave.
     *
     * @param filialId filial da cota
     * @return associações encontradas
     */
    List<FilialGrupoCota> listarPorFilialId(Long filialId);

    /**
     * Remove a associação.
     *
     * @param filialId filial da cota
     * @param grupoCarroId grupo da cota
     */
    void excluir(Long filialId, Long grupoCarroId);

    /**
     * Atualiza os dados da associação identificada pela chave composta.
     *
     * @param filialGrupoCota dados atualizados
     */
    void atualizar(FilialGrupoCota filialGrupoCota);
}
