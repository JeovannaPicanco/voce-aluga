package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.dao.PersistenciaException;
import br.cefet.vocealuga.model.entity.EstacaoServico;
import br.cefet.vocealuga.model.entity.EstacaoServicoFilial;
import br.cefet.vocealuga.model.entity.Filial;
import br.cefet.vocealuga.model.entity.FilialGrupoCota;
import br.cefet.vocealuga.model.entity.Funcionario;
import br.cefet.vocealuga.model.entity.GrupoCarro;
import br.cefet.vocealuga.model.entity.LocadoraExterna;
import br.cefet.vocealuga.model.entity.ModeloCarro;
import br.cefet.vocealuga.model.entity.ParametroSistema;
import br.cefet.vocealuga.model.entity.enums.PapelFuncionario;
import br.cefet.vocealuga.model.factory.DAOFactory;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Cadastros de apoio mantidos pelo gerente: filiais, funcionários, grupos e
 * modelos de carro, cotas, estações de serviço, locadoras externas e
 * parâmetros do sistema.
 * <p>
 * Toda alteração exige gerente (RNF02) e é auditada (RNF04). Registros com
 * dependências não são excluídos; quando há campo de situação, a alternativa é
 * desativá-los.
 */
public class CadastrosModel extends ModeloBase {

    /**
     * @param daos    fábrica de DAOs
     * @param relogio relógio de referência
     * @param sessao  sessão do usuário autenticado
     */
    public CadastrosModel(DAOFactory daos, Clock relogio, Sessao sessao) {
        super(daos, relogio, sessao);
    }

    /**
     * @return filiais cadastradas
     */
    public List<Filial> listarFiliais() {
        return daos.getFilialDAO().listarTodos();
    }

    /**
     * Cadastra ou atualiza uma filial.
     *
     * @param filial dados da filial; sem identificador, é incluída
     * @return filial gravada
     */
    public Filial salvarFilial(Filial filial) {
        exigirGerente("manter filiais");
        filial.setNome(exigirTexto(filial.getNome(), "o nome da filial"));
        filial.setCidade(exigirTexto(filial.getCidade(), "a cidade"));
        filial.setPais(exigirTexto(filial.getPais(), "o país"));
        if (filial.getAtiva() == null) {
            filial.setAtiva(true);
        }
        gravar(filial.getId() == null, () -> daos.getFilialDAO().inserir(filial), () -> daos.getFilialDAO().atualizar(filial),
                "filial", filial::getId, filial.getNome());
        return filial;
    }

    /**
     * Exclui uma filial sem dependências.
     *
     * @param filialId filial
     */
    public void excluirFilial(Long filialId) {
        exigirGerente("excluir filiais");
        exigir(filialId, "a filial");
        excluir(() -> daos.getFilialDAO().excluir(filialId), "filial", filialId,
                "a filial possui funcionários, carros, cotas ou movimentações. Desative-a em vez de excluir");
    }

    /**
     * @return funcionários cadastrados
     */
    public List<Funcionario> listarFuncionarios() {
        return daos.getFuncionarioDAO().listarTodos();
    }

    /**
     * Cadastra ou atualiza um funcionário.
     * <p>
     * A senha é gravada apenas como hash. Na edição, senha em branco mantém a
     * atual. O gerente não pode desativar o próprio cadastro nem retirar de si o
     * papel de gerente.
     *
     * @param funcionario dados do funcionário; sem identificador, é incluído
     * @param senha       senha em texto puro; obrigatória na inclusão
     * @return funcionário gravado
     */
    public Funcionario salvarFuncionario(Funcionario funcionario, String senha) {
        exigirGerente("manter funcionários");
        exigir(funcionario.getFilialId(), "a filial");
        daos.getFilialDAO().buscarPorId(funcionario.getFilialId())
                .orElseThrow(() -> new RegraNegocioException("Filial não encontrada."));
        funcionario.setNome(exigirTexto(funcionario.getNome(), "o nome do funcionário"));
        exigir(funcionario.getPapel(), "o papel do funcionário");
        funcionario.setLogin(exigirTexto(funcionario.getLogin(), "o login"));
        if (funcionario.getAtivo() == null) {
            funcionario.setAtivo(true);
        }
        daos.getFuncionarioDAO().buscarPorLogin(funcionario.getLogin())
                .filter(outro -> !Objects.equals(outro.getId(), funcionario.getId()))
                .ifPresent(outro -> {
                    throw new RegraNegocioException("O login informado já é usado por outro funcionário.");
                });
        boolean novo = funcionario.getId() == null;
        if (Objects.equals(funcionario.getId(), sessao.getUsuarioId())) {
            if (!funcionario.getAtivo()) {
                throw new RegraNegocioException("O gerente não pode desativar o próprio cadastro.");
            }
            if (funcionario.getPapel() != PapelFuncionario.GERENTE) {
                throw new RegraNegocioException("O gerente não pode retirar de si o papel de gerente.");
            }
        }
        if (senha != null && !senha.isBlank()) {
            funcionario.setSenhaHash(AutenticacaoModel.gerarHash(senha));
        } else if (novo) {
            throw new RegraNegocioException("Informe a senha do funcionário.");
        } else {
            funcionario.setSenhaHash(daos.getFuncionarioDAO().buscarPorId(funcionario.getId())
                    .orElseThrow(() -> new RegraNegocioException("Funcionário não encontrado."))
                    .getSenhaHash());
        }
        gravar(novo, () -> daos.getFuncionarioDAO().inserir(funcionario), () -> daos.getFuncionarioDAO().atualizar(funcionario),
                "funcionario", funcionario::getId, funcionario.getLogin() + " (" + funcionario.getPapel() + ")");
        return funcionario;
    }

    /**
     * Exclui um funcionário sem registros associados.
     *
     * @param funcionarioId funcionário
     */
    public void excluirFuncionario(Long funcionarioId) {
        exigirGerente("excluir funcionários");
        exigir(funcionarioId, "o funcionário");
        if (funcionarioId.equals(sessao.getUsuarioId())) {
            throw new RegraNegocioException("O gerente não pode excluir o próprio cadastro.");
        }
        excluir(() -> daos.getFuncionarioDAO().excluir(funcionarioId), "funcionario", funcionarioId,
                "o funcionário já registrou operações no sistema. Desative-o em vez de excluir");
    }

    /**
     * @return grupos de carro na ordem de upgrade
     */
    public List<GrupoCarro> listarGrupos() {
        return daos.getGrupoCarroDAO().listarPorOrdemUpgrade();
    }

    /**
     * Cadastra ou atualiza um grupo de carro com suas tarifas.
     *
     * @param grupo dados do grupo; sem identificador, é incluído
     * @return grupo gravado
     */
    public GrupoCarro salvarGrupo(GrupoCarro grupo) {
        exigirGerente("manter grupos de carro");
        grupo.setCodigo(exigirTexto(grupo.getCodigo(), "o código do grupo").toUpperCase());
        exigir(grupo.getOrdemUpgrade(), "a ordem de upgrade");
        if (grupo.getOrdemUpgrade() < 0) {
            throw new RegraNegocioException("A ordem de upgrade não pode ser negativa.");
        }
        exigir(grupo.getTarifaDiaria(), "a tarifa diária");
        exigir(grupo.getTarifaHora(), "a tarifa horária");
        if (grupo.getTarifaDiaria().signum() < 0 || grupo.getTarifaHora().signum() < 0) {
            throw new RegraNegocioException("As tarifas não podem ser negativas.");
        }
        if (grupo.getDescricao() != null && grupo.getDescricao().isBlank()) {
            grupo.setDescricao(null);
        }
        daos.getGrupoCarroDAO().buscarPorCodigo(grupo.getCodigo())
                .filter(outro -> !Objects.equals(outro.getId(), grupo.getId()))
                .ifPresent(outro -> {
                    throw new RegraNegocioException("Já existe grupo com o código " + grupo.getCodigo() + ".");
                });
        boolean ordemRepetida = daos.getGrupoCarroDAO().listarTodos().stream()
                .anyMatch(outro -> outro.getOrdemUpgrade().equals(grupo.getOrdemUpgrade()) && !Objects.equals(outro.getId(), grupo.getId()));
        if (ordemRepetida) {
            throw new RegraNegocioException("Já existe grupo com a ordem de upgrade " + grupo.getOrdemUpgrade() + ".");
        }
        gravar(grupo.getId() == null, () -> daos.getGrupoCarroDAO().inserir(grupo), () -> daos.getGrupoCarroDAO().atualizar(grupo),
                "grupo_carro", grupo::getId, grupo.getCodigo() + " diária " + grupo.getTarifaDiaria() + " hora " + grupo.getTarifaHora());
        return grupo;
    }

    /**
     * Exclui um grupo de carro sem modelos, cotas ou reservas.
     *
     * @param grupoId grupo
     */
    public void excluirGrupo(Long grupoId) {
        exigirGerente("excluir grupos de carro");
        exigir(grupoId, "o grupo");
        excluir(() -> daos.getGrupoCarroDAO().excluir(grupoId), "grupo_carro", grupoId,
                "o grupo possui modelos, cotas ou reservas");
    }

    /**
     * @return modelos de carro cadastrados
     */
    public List<ModeloCarro> listarModelos() {
        return daos.getModeloCarroDAO().listarTodos();
    }

    /**
     * Cadastra ou atualiza um modelo de carro e sua inclusão na lista de compra autorizada (RN31).
     *
     * @param modelo dados do modelo; sem identificador, é incluído
     * @return modelo gravado
     */
    public ModeloCarro salvarModelo(ModeloCarro modelo) {
        exigirGerente("manter modelos de carro");
        exigir(modelo.getGrupoCarroId(), "o grupo do modelo");
        daos.getGrupoCarroDAO().buscarPorId(modelo.getGrupoCarroId())
                .orElseThrow(() -> new RegraNegocioException("Grupo de carro não encontrado."));
        modelo.setNome(exigirTexto(modelo.getNome(), "o nome do modelo"));
        if (modelo.getCompraAutorizada() == null) {
            modelo.setCompraAutorizada(false);
        }
        boolean repetido = daos.getModeloCarroDAO().listarPorGrupo(modelo.getGrupoCarroId()).stream()
                .anyMatch(outro -> outro.getNome().equalsIgnoreCase(modelo.getNome()) && !Objects.equals(outro.getId(), modelo.getId()));
        if (repetido) {
            throw new RegraNegocioException("Já existe modelo com este nome no grupo.");
        }
        gravar(modelo.getId() == null, () -> daos.getModeloCarroDAO().inserir(modelo), () -> daos.getModeloCarroDAO().atualizar(modelo),
                "modelo_carro", modelo::getId, modelo.getNome() + (modelo.getCompraAutorizada() ? " (compra autorizada)" : ""));
        return modelo;
    }

    /**
     * Exclui um modelo de carro sem carros ou reservas.
     *
     * @param modeloId modelo
     */
    public void excluirModelo(Long modeloId) {
        exigirGerente("excluir modelos de carro");
        exigir(modeloId, "o modelo");
        excluir(() -> daos.getModeloCarroDAO().excluir(modeloId), "modelo_carro", modeloId,
                "há carros, compras ou reservas deste modelo");
    }

    /**
     * @return cotas de todas as filiais e grupos
     */
    public List<FilialGrupoCota> listarCotas() {
        return daos.getFilialGrupoCotaDAO().listarTodos();
    }

    /**
     * Define a cota de um grupo em uma filial, incluindo-a ou atualizando-a.
     *
     * @param filialId filial
     * @param grupoId  grupo de carro
     * @param cota     quantidade alvo, maior ou igual a zero
     */
    public void salvarCota(Long filialId, Long grupoId, Integer cota) {
        exigirGerente("definir cotas");
        exigir(filialId, "a filial");
        exigir(grupoId, "o grupo");
        exigir(cota, "a cota");
        if (cota < 0) {
            throw new RegraNegocioException("A cota não pode ser negativa.");
        }
        FilialGrupoCota registro = new FilialGrupoCota();
        registro.setFilialId(filialId);
        registro.setGrupoCarroId(grupoId);
        registro.setCota(cota);
        boolean existe = daos.getFilialGrupoCotaDAO().buscar(filialId, grupoId).isPresent();
        emTransacao(() -> {
            if (existe) {
                daos.getFilialGrupoCotaDAO().atualizar(registro);
            } else {
                daos.getFilialGrupoCotaDAO().inserir(registro);
            }
            auditar("COTA_DEFINIDA", "filial_grupo_cota", filialId, "grupo " + grupoId + ": " + cota);
        });
        notificarObservadores();
    }

    /**
     * Remove a cota de um grupo em uma filial.
     *
     * @param filialId filial
     * @param grupoId  grupo de carro
     */
    public void excluirCota(Long filialId, Long grupoId) {
        exigirGerente("excluir cotas");
        exigir(filialId, "a filial");
        exigir(grupoId, "o grupo");
        excluir(() -> daos.getFilialGrupoCotaDAO().excluir(filialId, grupoId), "filial_grupo_cota", filialId,
                "a cota está em uso");
    }

    /**
     * @return estações de serviço cadastradas
     */
    public List<EstacaoServico> listarEstacoes() {
        return daos.getEstacaoServicoDAO().listarTodos();
    }

    /**
     * Cadastra ou atualiza uma estação de serviço.
     *
     * @param estacao dados da estação; sem identificador, é incluída
     * @return estação gravada
     */
    public EstacaoServico salvarEstacao(EstacaoServico estacao) {
        exigirGerente("manter estações de serviço");
        estacao.setNome(exigirTexto(estacao.getNome(), "o nome da estação"));
        if (estacao.getAtiva() == null) {
            estacao.setAtiva(true);
        }
        gravar(estacao.getId() == null, () -> daos.getEstacaoServicoDAO().inserir(estacao), () -> daos.getEstacaoServicoDAO().atualizar(estacao),
                "estacao_servico", estacao::getId, estacao.getNome());
        return estacao;
    }

    /**
     * Exclui uma estação de serviço sem manutenções nem filiais atendidas.
     *
     * @param estacaoId estação
     */
    public void excluirEstacao(Long estacaoId) {
        exigirGerente("excluir estações de serviço");
        exigir(estacaoId, "a estação");
        excluir(() -> daos.getEstacaoServicoDAO().excluir(estacaoId), "estacao_servico", estacaoId,
                "a estação atende filiais ou possui manutenções. Desative-a em vez de excluir");
    }

    /**
     * @param estacaoId estação de serviço
     * @return filiais atendidas pela estação
     */
    public List<Filial> listarFiliaisDaEstacao(Long estacaoId) {
        return daos.getEstacaoServicoFilialDAO().listarPorEstacaoServicoId(estacaoId).stream()
                .map(vinculo -> daos.getFilialDAO().buscarPorId(vinculo.getFilialId()))
                .flatMap(Optional::stream)
                .toList();
    }

    /**
     * Passa a estação a atender uma filial.
     *
     * @param estacaoId estação de serviço
     * @param filialId  filial atendida
     */
    public void vincularFilialAEstacao(Long estacaoId, Long filialId) {
        exigirGerente("manter estações de serviço");
        exigir(estacaoId, "a estação");
        exigir(filialId, "a filial");
        if (daos.getEstacaoServicoFilialDAO().buscar(estacaoId, filialId).isPresent()) {
            throw new RegraNegocioException("A estação já atende esta filial.");
        }
        EstacaoServicoFilial vinculo = new EstacaoServicoFilial();
        vinculo.setEstacaoServicoId(estacaoId);
        vinculo.setFilialId(filialId);
        emTransacao(() -> {
            daos.getEstacaoServicoFilialDAO().inserir(vinculo);
            auditar("ESTACAO_FILIAL_VINCULADA", "estacao_servico_filial", estacaoId, "filial " + filialId);
        });
        notificarObservadores();
    }

    /**
     * Deixa de associar a estação a uma filial.
     *
     * @param estacaoId estação de serviço
     * @param filialId  filial
     */
    public void desvincularFilialDaEstacao(Long estacaoId, Long filialId) {
        exigirGerente("manter estações de serviço");
        exigir(estacaoId, "a estação");
        exigir(filialId, "a filial");
        emTransacao(() -> {
            daos.getEstacaoServicoFilialDAO().excluir(estacaoId, filialId);
            auditar("ESTACAO_FILIAL_DESVINCULADA", "estacao_servico_filial", estacaoId, "filial " + filialId);
        });
        notificarObservadores();
    }

    /**
     * @return locadoras externas cadastradas
     */
    public List<LocadoraExterna> listarLocadoras() {
        return daos.getLocadoraExternaDAO().listarTodos();
    }

    /**
     * Cadastra ou atualiza uma locadora externa.
     *
     * @param locadora dados da locadora; o CNPJ é opcional e, se informado, deve ter 14 dígitos e ser único
     * @return locadora gravada
     */
    public LocadoraExterna salvarLocadora(LocadoraExterna locadora) {
        exigirGerente("manter locadoras externas");
        locadora.setNome(exigirTexto(locadora.getNome(), "o nome da locadora"));
        String cnpj = locadora.getCnpj() == null ? "" : locadora.getCnpj().replaceAll("\\D", "");
        if (cnpj.isEmpty()) {
            locadora.setCnpj(null);
        } else if (cnpj.length() != 14) {
            throw new RegraNegocioException("O CNPJ deve ter 14 dígitos.");
        } else {
            locadora.setCnpj(cnpj);
            boolean repetido = daos.getLocadoraExternaDAO().listarTodos().stream()
                    .anyMatch(outra -> cnpj.equals(outra.getCnpj()) && !Objects.equals(outra.getId(), locadora.getId()));
            if (repetido) {
                throw new RegraNegocioException("Já existe locadora cadastrada com este CNPJ.");
            }
        }
        gravar(locadora.getId() == null, () -> daos.getLocadoraExternaDAO().inserir(locadora), () -> daos.getLocadoraExternaDAO().atualizar(locadora),
                "locadora_externa", locadora::getId, locadora.getNome());
        return locadora;
    }

    /**
     * Exclui uma locadora externa sem locações de carro concorrente.
     *
     * @param locadoraId locadora
     */
    public void excluirLocadora(Long locadoraId) {
        exigirGerente("excluir locadoras externas");
        exigir(locadoraId, "a locadora");
        excluir(() -> daos.getLocadoraExternaDAO().excluir(locadoraId), "locadora_externa", locadoraId,
                "há locações com carros desta locadora");
    }

    /**
     * @return parâmetros do sistema
     */
    public List<ParametroSistema> listarParametros() {
        return daos.getParametroSistemaDAO().listarTodos();
    }

    /**
     * Altera o valor de um parâmetro de regra de negócio.
     *
     * @param chave nome do parâmetro
     * @param valor novo valor, que deve ser numérico
     */
    public void alterarParametro(String chave, String valor) {
        exigirGerente("alterar parâmetros do sistema");
        exigirTexto(chave, "o parâmetro");
        String texto = exigirTexto(valor, "o valor do parâmetro").replace(',', '.');
        try {
            new BigDecimal(texto);
        } catch (NumberFormatException e) {
            throw new RegraNegocioException("O valor do parâmetro deve ser numérico.");
        }
        ParametroSistema parametro = daos.getParametroSistemaDAO().buscarPorChave(chave)
                .orElseThrow(() -> new RegraNegocioException("Parâmetro não encontrado."));
        String anterior = parametro.getValor();
        parametro.setValor(texto);
        emTransacao(() -> {
            daos.getParametroSistemaDAO().atualizar(parametro);
            auditar("PARAMETRO_ALTERADO", "parametro_sistema", null, chave + ": " + anterior + " -> " + texto);
        });
        notificarObservadores();
    }

    /**
     * Inclui ou atualiza um registro, audita e notifica as visões.
     *
     * @param novo      {@code true} para incluir, {@code false} para atualizar
     * @param inclusao  gravação de um novo registro
     * @param alteracao atualização do registro existente
     * @param entidade  tabela afetada
     * @param id        fornece o identificador após a gravação
     * @param detalhe   descrição para a auditoria
     */
    private void gravar(boolean novo, Runnable inclusao, Runnable alteracao, String entidade,
                        Supplier<Long> id, String detalhe) {
        emTransacao(() -> {
            if (novo) {
                inclusao.run();
            } else {
                alteracao.run();
            }
            auditar(novo ? "CADASTRO" : "ALTERACAO", entidade, id.get(), detalhe);
        });
        notificarObservadores();
    }

    /**
     * Exclui um registro, convertendo a falha por dependências em mensagem para o usuário.
     *
     * @param exclusao operação de exclusão
     * @param entidade tabela afetada
     * @param id       registro excluído
     * @param motivo   explicação exibida quando há dependências
     */
    private void excluir(Runnable exclusao, String entidade, Long id, String motivo) {
        try {
            emTransacao(() -> {
                exclusao.run();
                auditar("EXCLUSAO", entidade, id, null);
            });
        } catch (PersistenciaException e) {
            throw new RegraNegocioException("Não é possível excluir: " + motivo + ".");
        }
        notificarObservadores();
    }
}
