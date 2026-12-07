package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.data.factory.DAOFactory;
import br.cefet.vocealuga.model.dto.customer.CartaoCredito;
import br.cefet.vocealuga.model.dto.customer.Cliente;
import br.cefet.vocealuga.model.dto.customer.Habilitacao;
import br.cefet.vocealuga.model.dto.customer.ListaNegra;
import br.cefet.vocealuga.model.dto.customer.OcorrenciaCliente;
import br.cefet.vocealuga.model.dto.customer.SeguroMotorista;
import br.cefet.vocealuga.model.dto.enums.TipoOcorrencia;
import br.cefet.vocealuga.model.dto.operation.HistoricoCliente;
import br.cefet.vocealuga.model.shared.RegraNegocioException;
import br.cefet.vocealuga.model.shared.Sessao;
import java.time.Clock;
import java.time.Year;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Clientes, seus documentos, histórico e lista negra.
 */
public class ClienteModel extends ModeloBase {

    /** Formato aceito para e-mail. */
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    /** Formato dos quatro últimos dígitos do cartão. */
    private static final Pattern QUATRO_DIGITOS = Pattern.compile("\\d{4}");

    /**
     * Cria o Model com a fábrica de DAOs, o relógio e a sessão informados.
     *
     * @param daos    fábrica de DAOs
     * @param relogio relógio de referência
     * @param sessao  sessão do usuário autenticado
     */
    public ClienteModel(DAOFactory daos, Clock relogio, Sessao sessao) {
        super(daos, relogio, sessao);
    }

    /**
     * Pesquisa clientes por nome ou CPF.
     *
     * @param texto trecho do nome ou do CPF; vazio lista todos
     * @return clientes encontrados
     */
    public List<Cliente> pesquisar(String texto) {
        return this.daos.getClienteDAO().pesquisar(texto);
    }

    /**
     * Busca o cliente.
     *
     * @param id identificador do cliente
     * @return o cliente
     */
    public Cliente buscar(Long id) {
        return this.daos.getClienteDAO().buscarPorId(id)
                .orElseThrow(() -> new RegraNegocioException("Cliente não encontrado."));
    }

    /**
     * Cadastra um novo cliente.
     * <p>
     * Valida os dados obrigatórios e identificadores e recusa o cadastro se já
     * existir cliente com o mesmo CPF.
     *
     * @param cliente dados informados
     * @return cliente cadastrado, com identificador
     */
    public Cliente cadastrar(Cliente cliente) {
        this.validar(cliente);
        if (cliente.getCpf() != null && this.daos.getClienteDAO().buscarPorCpf(cliente.getCpf()).isPresent()) {
            throw new RegraNegocioException("Já existe cliente cadastrado com o CPF informado.");
        }
        this.emTransacao(() -> {
            this.daos.getClienteDAO().inserir(cliente);
            this.auditar("CADASTRO_CLIENTE", "cliente", cliente.getId(), cliente.getNome());
        });
        this.notificarObservadores();
        return cliente;
    }

    /**
     * Atualiza os dados cadastrais de um cliente.
     *
     * @param cliente dados atualizados, com identificador
     */
    public void atualizar(Cliente cliente) {
        exigir(cliente.getId(), "o cliente");
        this.validar(cliente);
        if (cliente.getCpf() != null) {
            this.daos.getClienteDAO().buscarPorCpf(cliente.getCpf())
                    .filter(outro -> !Objects.equals(outro.getId(), cliente.getId()))
                    .ifPresent(outro -> {
                        throw new RegraNegocioException("O CPF informado pertence a outro cliente.");
                    });
        }
        this.emTransacao(() -> {
            this.daos.getClienteDAO().atualizar(cliente);
            this.auditar("ATUALIZACAO_CLIENTE", "cliente", cliente.getId(), null);
        });
        this.notificarObservadores();
    }

    /**
     * Lista habilitações do cliente.
     *
     * @param clienteId cliente
     * @return habilitações do cliente
     */
    public List<Habilitacao> listarHabilitacoes(Long clienteId) {
        return this.daos.getHabilitacaoDAO().listarPorCliente(clienteId);
    }

    /**
     * Registra uma habilitação para o cliente.
     *
     * @param habilitacao dados do documento
     * @return habilitação gravada
     */
    public Habilitacao adicionarHabilitacao(Habilitacao habilitacao) {
        exigir(habilitacao.getClienteId(), "o cliente");
        habilitacao.setNumero(exigirTexto(habilitacao.getNumero(), "o número da habilitação"));
        habilitacao.setPaisEmissor(exigirTexto(habilitacao.getPaisEmissor(), "o país emissor"));
        exigir(habilitacao.getDataPrimeiraHabilitacao(), "a data da primeira habilitação");
        exigir(habilitacao.getDataValidade(), "a validade da habilitação");
        if (habilitacao.getDataPrimeiraHabilitacao().isAfter(this.hoje())) {
            throw new RegraNegocioException("A data da primeira habilitação não pode ser futura.");
        }
        if (!habilitacao.getDataValidade().isAfter(habilitacao.getDataPrimeiraHabilitacao())) {
            throw new RegraNegocioException("A validade deve ser posterior à data da primeira habilitação.");
        }
        if (this.daos.getHabilitacaoDAO().buscarPorPaisNumero(habilitacao.getPaisEmissor(), habilitacao.getNumero()).isPresent()) {
            throw new RegraNegocioException("Esta habilitação já está cadastrada.");
        }
        this.daos.getHabilitacaoDAO().inserir(habilitacao);
        this.notificarObservadores();
        return habilitacao;
    }

    /**
     * Lista cartões do cliente.
     *
     * @param clienteId cliente
     * @return cartões do cliente
     */
    public List<CartaoCredito> listarCartoes(Long clienteId) {
        return this.daos.getCartaoCreditoDAO().listarPorCliente(clienteId);
    }

    /**
     * Registra a referência a um cartão de crédito do cliente. Apenas o token do
     * provedor e os últimos quatro dígitos são guardados.
     *
     * @param cartao dados do cartão
     * @return cartão gravado
     */
    public CartaoCredito adicionarCartao(CartaoCredito cartao) {
        exigir(cartao.getClienteId(), "o cliente");
        cartao.setTokenReferencia(exigirTexto(cartao.getTokenReferencia(), "o token do cartão"));
        if (cartao.getUltimosQuatro() == null || !QUATRO_DIGITOS.matcher(cartao.getUltimosQuatro()).matches()) {
            throw new RegraNegocioException("Informe os quatro últimos dígitos do cartão.");
        }
        exigir(cartao.getValidadeMes(), "o mês de validade");
        exigir(cartao.getValidadeAno(), "o ano de validade");
        if (cartao.getValidadeMes() < 1 || cartao.getValidadeMes() > 12) {
            throw new RegraNegocioException("Mês de validade inválido.");
        }
        if (cartao.getValidadeAno() < Year.now(this.relogio).getValue()) {
            throw new RegraNegocioException("Cartão vencido.");
        }
        if (this.daos.getCartaoCreditoDAO().buscarPorToken(cartao.getTokenReferencia()).isPresent()) {
            throw new RegraNegocioException("Este cartão já está cadastrado.");
        }
        this.daos.getCartaoCreditoDAO().inserir(cartao);
        this.notificarObservadores();
        return cartao;
    }

    /**
     * Lista apólices de seguro do cliente.
     *
     * @param clienteId cliente
     * @return apólices de seguro do cliente
     */
    public List<SeguroMotorista> listarSeguros(Long clienteId) {
        return this.daos.getSeguroMotoristaDAO().listarPorCliente(clienteId);
    }

    /**
     * Registra a apólice de seguro do motorista.
     *
     * @param seguro dados da apólice
     * @return apólice gravada
     */
    public SeguroMotorista adicionarSeguro(SeguroMotorista seguro) {
        exigir(seguro.getClienteId(), "o cliente");
        seguro.setSeguradora(exigirTexto(seguro.getSeguradora(), "a seguradora"));
        seguro.setNumeroApolice(exigirTexto(seguro.getNumeroApolice(), "o número da apólice"));
        seguro.setPaisesCobertos(exigirTexto(seguro.getPaisesCobertos(), "os países cobertos"));
        exigir(seguro.getDataValidade(), "a validade da apólice");
        this.daos.getSeguroMotoristaDAO().inserir(seguro);
        this.notificarObservadores();
        return seguro;
    }

    /**
     * Registra uma ocorrência no histórico do cliente.
     *
     * @param clienteId cliente envolvido
     * @param locacaoId locação relacionada, se houver
     * @param tipo      classe da ocorrência
     * @param descricao descrição do fato
     * @return ocorrência gravada
     */
    public OcorrenciaCliente registrarOcorrencia(Long clienteId, Long locacaoId, TipoOcorrencia tipo, String descricao) {
        this.buscar(exigir(clienteId, "o cliente"));
        OcorrenciaCliente ocorrencia = new OcorrenciaCliente();
        ocorrencia.setClienteId(clienteId);
        ocorrencia.setLocacaoId(locacaoId);
        ocorrencia.setTipo(exigir(tipo, "o tipo da ocorrência"));
        ocorrencia.setDescricao(exigirTexto(descricao, "a descrição da ocorrência"));
        ocorrencia.setDataHora(this.agora());
        this.emTransacao(() -> {
            this.daos.getOcorrenciaClienteDAO().inserir(ocorrencia);
            this.auditar("REGISTRO_OCORRENCIA", "ocorrencia_cliente", ocorrencia.getId(), tipo.name());
        });
        this.notificarObservadores();
        return ocorrencia;
    }

    /**
     * Consulta o histórico completo do cliente.
     *
     * @param clienteId cliente
     * @return reservas, locações, ocorrências e passagens pela lista negra
     */
    public HistoricoCliente consultarHistorico(Long clienteId) {
        Cliente cliente = this.buscar(clienteId);
        return new HistoricoCliente(cliente,
                this.daos.getReservaDAO().listarPorCliente(clienteId),
                this.daos.getLocacaoDAO().listarPorCliente(clienteId),
                this.daos.getOcorrenciaClienteDAO().listarPorCliente(clienteId),
                this.daos.getListaNegraDAO().listarPorCliente(clienteId));
    }

    /**
     * Verifica se o cliente tem inclusão ativa na lista negra.
     *
     * @param clienteId cliente
     * @return {@code true} se o cliente tem inclusão ativa na lista negra
     */
    public boolean possuiRestricaoAtiva(Long clienteId) {
        return this.daos.getListaNegraDAO().buscarAtivaPorCliente(clienteId).isPresent();
    }

    /**
     * Lista inclusões ativas na lista negra.
     *
     * @return inclusões ativas na lista negra
     */
    public List<ListaNegra> listarListaNegraAtiva() {
        return this.daos.getListaNegraDAO().listarAtivas();
    }

    /**
     * Inclui o cliente na lista negra.
     * <p>
     * Exige perfil de gerente e histórico negativo: ao menos uma ocorrência de
     * acidente ou de problema de pagamento.
     *
     * @param clienteId cliente
     * @param motivo    justificativa da inclusão
     * @return registro criado
     */
    public ListaNegra incluirNaListaNegra(Long clienteId, String motivo) {
        this.exigirGerente("incluir clientes na lista negra");
        this.buscar(exigir(clienteId, "o cliente"));
        String justificativa = exigirTexto(motivo, "o motivo da inclusão");
        if (this.possuiRestricaoAtiva(clienteId)) {
            throw new RegraNegocioException("O cliente já está na lista negra.");
        }
        if (this.daos.getOcorrenciaClienteDAO().contarNegativasPorCliente(clienteId) == 0) {
            throw new RegraNegocioException("A inclusão exige histórico de inadimplência ou acidentes registrado.");
        }
        ListaNegra registro = new ListaNegra();
        registro.setClienteId(clienteId);
        registro.setMotivo(justificativa);
        registro.setDataInclusao(this.agora());
        this.emTransacao(() -> {
            this.daos.getListaNegraDAO().inserir(registro);
            this.auditar("INCLUSAO_LISTA_NEGRA", "lista_negra", registro.getId(), justificativa);
        });
        this.notificarObservadores();
        return registro;
    }

    /**
     * Encerra uma inclusão na lista negra, mantendo o registro histórico.
     *
     * @param listaNegraId registro a encerrar
     */
    public void removerDaListaNegra(Long listaNegraId) {
        this.exigirGerente("remover clientes da lista negra");
        ListaNegra registro = this.daos.getListaNegraDAO().buscarPorId(listaNegraId)
                .orElseThrow(() -> new RegraNegocioException("Registro da lista negra não encontrado."));
        if (registro.getDataRemocao() != null) {
            throw new RegraNegocioException("Este registro já foi removido.");
        }
        registro.setDataRemocao(this.agora());
        this.emTransacao(() -> {
            this.daos.getListaNegraDAO().atualizar(registro);
            this.auditar("REMOCAO_LISTA_NEGRA", "lista_negra", registro.getId(), null);
        });
        this.notificarObservadores();
    }

    /**
     * Valida e normaliza os dados cadastrais do cliente.
     *
     * @param cliente dados informados
     */
    private void validar(Cliente cliente) {
        cliente.setNome(exigirTexto(cliente.getNome(), "o nome do cliente"));
        exigir(cliente.getDataNascimento(), "a data de nascimento");
        if (!cliente.getDataNascimento().isBefore(this.hoje())) {
            throw new RegraNegocioException("Data de nascimento inválida.");
        }
        cliente.setCpf(normalizarCpf(cliente.getCpf()));
        if (cliente.getCpf() != null && !cpfValido(cliente.getCpf())) {
            throw new RegraNegocioException("CPF inválido.");
        }
        cliente.setEmail(vazioComoNulo(cliente.getEmail()));
        if (cliente.getEmail() != null && !EMAIL.matcher(cliente.getEmail()).matches()) {
            throw new RegraNegocioException("E-mail inválido.");
        }
        cliente.setTelefone(vazioComoNulo(cliente.getTelefone()));
    }

    /**
     * Obtém o texto sem espaços nas extremidades, ou nulo se estiver vazio.
     *
     * @param texto texto digitado
     * @return o texto sem espaços nas extremidades, ou nulo se estiver vazio
     */
    private static String vazioComoNulo(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }

    /**
     * Obtém somente os dígitos, ou nulo se vazio.
     *
     * @param cpf CPF digitado, com ou sem pontuação
     * @return somente os dígitos, ou nulo se vazio
     */
    private static String normalizarCpf(String cpf) {
        String digitos = cpf == null ? "" : cpf.replaceAll("\\D", "");
        return digitos.isEmpty() ? null : digitos;
    }

    /**
     * Verifica os dígitos verificadores de um CPF.
     *
     * @param cpf CPF com 11 dígitos, sem pontuação
     * @return {@code true} se o CPF é válido
     */
    static boolean cpfValido(String cpf) {
        if (cpf.length() != 11 || cpf.chars().distinct().count() == 1) {
            return false;
        }
        for (int posicao = 9; posicao <= 10; posicao++) {
            int soma = 0;
            for (int i = 0; i < posicao; i++) {
                soma += (cpf.charAt(i) - '0') * (posicao + 1 - i);
            }
            int digito = (soma * 10) % 11 % 10;
            if (digito != cpf.charAt(posicao) - '0') {
                return false;
            }
        }
        return true;
    }
}
