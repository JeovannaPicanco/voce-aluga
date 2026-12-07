package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.data.dao.RespostaOperadora;
import br.cefet.vocealuga.model.data.factory.DAOFactory;
import br.cefet.vocealuga.model.dto.admin.Filial;
import br.cefet.vocealuga.model.dto.customer.CartaoCredito;
import br.cefet.vocealuga.model.dto.customer.Cliente;
import br.cefet.vocealuga.model.dto.customer.Habilitacao;
import br.cefet.vocealuga.model.dto.customer.SeguroMotorista;
import br.cefet.vocealuga.model.dto.enums.StatusCarro;
import br.cefet.vocealuga.model.dto.enums.StatusContrato;
import br.cefet.vocealuga.model.dto.enums.StatusLocacao;
import br.cefet.vocealuga.model.dto.enums.StatusPreAutorizacao;
import br.cefet.vocealuga.model.dto.enums.StatusReserva;
import br.cefet.vocealuga.model.dto.enums.TipoAssinatura;
import br.cefet.vocealuga.model.dto.enums.TipoVistoria;
import br.cefet.vocealuga.model.dto.finance.PreAutorizacaoCredito;
import br.cefet.vocealuga.model.dto.fleet.Carro;
import br.cefet.vocealuga.model.dto.operation.ChecklistVistoria;
import br.cefet.vocealuga.model.dto.operation.DadosEntrega;
import br.cefet.vocealuga.model.dto.operation.EntregaPendente;
import br.cefet.vocealuga.model.dto.rental.AlocacaoReserva;
import br.cefet.vocealuga.model.dto.rental.AssinaturaAutorizacaoLocacao;
import br.cefet.vocealuga.model.dto.rental.Contrato;
import br.cefet.vocealuga.model.dto.rental.Locacao;
import br.cefet.vocealuga.model.dto.rental.Reserva;
import br.cefet.vocealuga.model.dto.rental.VistoriaCarro;
import br.cefet.vocealuga.model.shared.Parametros;
import br.cefet.vocealuga.model.shared.RegraNegocioException;
import br.cefet.vocealuga.model.shared.Sessao;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Entrega do carro ao cliente na filial.
 * <p>
 * A entrega parte de uma reserva
 * alocada ou de uma locação programada (imediata ou com carro de concorrente).
 */
public class EntregaModel extends ModeloBase {

    /** Formato de data usado nas mensagens. */
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    /** Situações em que o carro não pode ser entregue. */
    private static final Set<StatusCarro> CARRO_INDISPONIVEL = Set.of(
            StatusCarro.LOCADO, StatusCarro.EM_MANUTENCAO, StatusCarro.EM_TRANSFERENCIA, StatusCarro.VENDIDO);

    /** Cálculos de tarifa usados na estimativa do contrato. */
    private final CalculoTarifaModel calculoTarifa;

    /**
     * Cria o Model com a fábrica de DAOs, o relógio, a sessão e os cálculos de tarifa informados.
     *
     * @param daos          fábrica de DAOs
     * @param relogio       relógio de referência
     * @param sessao        sessão do usuário autenticado
     * @param calculoTarifa {@link #calculoTarifa}
     */
    public EntregaModel(DAOFactory daos, Clock relogio, Sessao sessao, CalculoTarifaModel calculoTarifa) {
        super(daos, relogio, sessao);
        this.calculoTarifa = calculoTarifa;
    }

    /**
     * Lista o que aguarda entrega na filial do agente: locações programadas e
     * reservas alocadas com retirada prevista até hoje (inclusive as atrasadas
     * ainda não retiradas) que ainda não têm locação.
     *
     * @return entregas pendentes, por horário de retirada
     */
    public List<EntregaPendente> listarEntregasPendentes() {
        Long filialId = this.sessao.getFilialId();
        List<EntregaPendente> pendentes = new ArrayList<>();
        for (Locacao locacao : this.daos.getLocacaoDAO().listarPorStatus(StatusLocacao.PROGRAMADA)) {
            if (filialId == null || filialId.equals(locacao.getFilialRetiradaId())) {
                pendentes.add(this.descrever(locacao));
            }
        }
        LocalDateTime fimDeHoje = this.hoje().plusDays(1).atStartOfDay();
        for (Reserva reserva : this.daos.getReservaDAO().listarPorStatus(StatusReserva.ALOCADA)) {
            if ((filialId == null || filialId.equals(reserva.getFilialRetiradaId()))
                    && reserva.getRetiradaPrevista().isBefore(fimDeHoje)
                    && this.daos.getLocacaoDAO().buscarPorReserva(reserva.getId()).isEmpty()) {
                pendentes.add(this.descrever(reserva));
            }
        }
        pendentes.sort((a, b) -> a.getRetiradaPrevista().compareTo(b.getRetiradaPrevista()));
        return pendentes;
    }

    /**
     * Lista clientes cadastrados, candidatos a motorista adicional.
     *
     * @return clientes cadastrados, candidatos a motorista adicional
     */
    public List<Cliente> listarClientes() {
        return this.daos.getClienteDAO().listarTodos();
    }

    /**
     * Busca o cliente.
     *
     * @param clienteId cliente
     * @return o cliente
     */
    public Cliente buscarCliente(Long clienteId) {
        return this.daos.getClienteDAO().buscarPorId(clienteId)
                .orElseThrow(() -> new RegraNegocioException("Cliente não encontrado."));
    }

    /**
     * Lista cartões dos motoristas autorizados, candidatos a cartão garantidor.
     *
     * @param clienteIds motoristas autorizados
     * @return cartões dos motoristas autorizados, candidatos a cartão garantidor
     */
    public List<CartaoCredito> listarCartoesDosMotoristas(Collection<Long> clienteIds) {
        List<CartaoCredito> cartoes = new ArrayList<>();
        for (Long clienteId : new LinkedHashSet<>(clienteIds)) {
            if (clienteId != null) {
                cartoes.addAll(this.daos.getCartaoCreditoDAO().listarPorCliente(clienteId));
            }
        }
        return cartoes;
    }

    /**
     * Prepara a locação a ser entregue.
     * <p>
     * A partir de uma reserva alocada, cria a locação programada com o carro da
     * alocação ativa, as filiais e o período da reserva; sem carro alocado, a
     * entrega é recusada. Se a locação ainda não tem contrato (reserva ou carro de
     * concorrente), cria o contrato pendente com o cliente da reserva como motorista
     * principal, o cartão informado e o valor estimado.
     *
     * @param reservaId  reserva alocada, quando a entrega parte de uma reserva
     * @param locacaoId  locação programada, quando já existe
     * @param cartaoId   cartão garantidor; obrigatório quando é preciso criar o contrato
     * @return locação programada, com contrato
     */
    public Locacao prepararEntrega(Long reservaId, Long locacaoId, Long cartaoId) {
        Locacao locacao = locacaoId != null ? this.buscarLocacaoProgramada(locacaoId) : this.localizarLocacaoDaReserva(reservaId);
        Carro carro = this.verificarCarroAlocado(locacao);
        Optional<Contrato> contratoExistente = locacao.getId() == null
                ? Optional.empty() : this.daos.getContratoDAO().buscarPorLocacao(locacao.getId());
        if (locacao.getId() != null && contratoExistente.isPresent()) {
            return locacao;
        }
        Contrato contrato = new Contrato();
        contrato.setClientePrincipalId(this.clienteDaReserva(locacao));
        contrato.setCartaoGarantiaId(this.daos.getCartaoCreditoDAO()
                .buscarPorId(exigir(cartaoId, "o cartão garantidor"))
                .orElseThrow(() -> new RegraNegocioException("Cartão garantidor não encontrado."))
                .getId());
        contrato.setValorEstimado(this.calculoTarifa.estimarValorLocacao(this.calculoTarifa.obterGrupoTarifado(locacao),
                locacao.getRetiradaPrevista(), locacao.getDevolucaoPrevista()));
        contrato.setStatus(StatusContrato.PENDENTE);
        this.emTransacao(() -> {
            if (locacao.getId() == null) {
                this.daos.getLocacaoDAO().inserir(locacao);
            }
            contrato.setLocacaoId(locacao.getId());
            this.daos.getContratoDAO().inserir(contrato);
            this.auditar("PREPARACAO_ENTREGA", "locacao", locacao.getId(),
                    "Carro " + carro.getId() + (locacao.getReservaId() != null ? ", reserva " + locacao.getReservaId() : ""));
        });
        this.notificarObservadores();
        return locacao;
    }

    /**
     * Verifica os motoristas autorizados da locação.
     * <p>
     * Para cada motorista confere habilitação válida, idade superior ao mínimo,
     * tempo mínimo de habilitação e apólice de seguro válida que cubra o país da
     * filial de retirada.
     *
     * @param motoristaIds motoristas autorizados
     * @param data         data da retirada
     * @param paisFilial   país da filial de retirada
     * @return pendências encontradas; vazia se todos atendem às exigências
     */
    public List<String> verificarMotoristas(Collection<Long> motoristaIds, LocalDate data, String paisFilial) {
        List<String> pendencias = new ArrayList<>();
        for (Long motoristaId : new LinkedHashSet<>(motoristaIds)) {
            pendencias.addAll(this.verificarRequisitosMotorista(this.buscarCliente(motoristaId), data, paisFilial));
        }
        return pendencias;
    }

    /**
     * Executa a entrega do carro na ordem abaixo.
     * <ol>
     *   <li>Prepara a locação e verifica o carro alocado.</li>
     *   <li>Confere se o motorista responsável consta como autorizado e se todos os
     *       motoristas autorizados atendem às exigências.</li>
     *   <li>Recusa se o responsável já tem outro carro alugado.</li>
     *   <li>Exige cartão garantidor de um motorista autorizado e solicita a
     *       pré-autorização do valor estimado; se negada, a tentativa é
     *       registrada e o agente pode informar outro cartão.</li>
     *   <li>Confere a aptidão do motorista responsável.</li>
     *   <li>Confere a vistoria pré-entrega.</li>
     *   <li>Registra assinaturas, vistoria e libera o carro: locação em andamento,
     *       quilometragem de saída, carro locado e reserva atendida.</li>
     * </ol>
     * Se a entrega for bloqueada depois da pré-autorização, o crédito reservado é
     * liberado na operadora.
     *
     * @param dados dados reunidos pelo agente
     * @return locação em andamento
     */
    public Locacao realizarEntrega(DadosEntrega dados) {
        exigir(dados, "os dados da entrega");
        Long cartaoId = exigir(dados.getCartaoGarantidorId(), "o cartão garantidor");
        Locacao locacao = this.prepararEntrega(dados.getReservaId(), dados.getLocacaoId(), cartaoId);
        Carro carro = this.verificarCarroAlocado(locacao);
        Contrato contrato = this.daos.getContratoDAO().buscarPorLocacao(locacao.getId())
                .orElseThrow(() -> new RegraNegocioException("Contrato da locação não encontrado."));
        Filial filial = this.daos.getFilialDAO().buscarPorId(locacao.getFilialRetiradaId())
                .orElseThrow(() -> new RegraNegocioException("Filial de retirada não encontrada."));

        Set<Long> autorizados = new LinkedHashSet<>();
        autorizados.add(contrato.getClientePrincipalId());
        if (dados.getMotoristasAdicionaisIds() != null) {
            dados.getMotoristasAdicionaisIds().stream().filter(Objects::nonNull).forEach(autorizados::add);
        }
        Long responsavelId = exigir(dados.getMotoristaResponsavelId(), "o motorista responsável pela retirada");
        if (!autorizados.contains(responsavelId)) {
            throw new RegraNegocioException("Entrega bloqueada: o motorista responsável não está autorizado na locação.");
        }
        List<String> pendencias = this.verificarMotoristas(autorizados, this.hoje(), filial.getPais());
        if (!pendencias.isEmpty()) {
            throw new RegraNegocioException("Entrega bloqueada: motoristas não atendem às exigências.\n- "
                    + String.join("\n- ", pendencias));
        }
        boolean outroCarro = this.daos.getLocacaoDAO().listarPorCliente(responsavelId).stream()
                .anyMatch(l -> l.getStatus() == StatusLocacao.EM_ANDAMENTO && !Objects.equals(l.getId(), locacao.getId()));
        if (outroCarro) {
            throw new RegraNegocioException("Entrega bloqueada: o motorista responsável já possui outro carro alugado (RN16).");
        }

        CartaoCredito cartao = this.daos.getCartaoCreditoDAO().buscarPorId(cartaoId)
                .orElseThrow(() -> new RegraNegocioException("Cartão garantidor não encontrado."));
        if (!autorizados.contains(cartao.getClienteId())) {
            throw new RegraNegocioException("Cartão garantidor rejeitado: o cartão não pertence a um dos motoristas autorizados. Entrega bloqueada.");
        }
        PreAutorizacaoCredito preAutorizacao = this.solicitarPreAutorizacao(contrato, cartao);

        if (!dados.isMotoristaApto()) {
            this.liberarCredito(preAutorizacao, null);
            throw new RegraNegocioException("Entrega bloqueada por incapacidade do motorista responsável (RN26).");
        }
        ChecklistVistoria checklist = exigir(dados.getVistoria(), "a vistoria pré-entrega");
        VistoriaCarro vistoria = new VistoriaCarro();
        vistoria.setLocacaoId(locacao.getId());
        vistoria.setCarroId(carro.getId());
        vistoria.setFuncionarioId(this.sessao.getUsuarioId());
        vistoria.setTipo(TipoVistoria.PRE_ENTREGA);
        vistoria.setRealizadaEm(this.agora());
        vistoria.setCondicoes(checklist.descrever()
                + (dados.getObservacoes() == null || dados.getObservacoes().isBlank() ? "" : " Observações: " + dados.getObservacoes().trim()));
        vistoria.setAprovada(checklist.aprovada());
        if (!checklist.aprovada()) {
            this.liberarCredito(preAutorizacao, vistoria);
            throw new RegraNegocioException("Entrega bloqueada até preparação, reparo ou regularização do carro (RN27). Itens pendentes: "
                    + String.join(", ", checklist.itensPendentes()) + ".");
        }

        try {
            this.emTransacao(() -> this.liberarCarro(locacao, carro, contrato, cartao, autorizados, preAutorizacao, vistoria));
        } catch (RuntimeException e) {
            this.daos.getOperadoraCartaoDAO().cancelarPreAutorizacao(preAutorizacao.getCodigoReferencia());
            throw e;
        }
        this.notificarObservadores();
        return locacao;
    }

    /**
     * Grava a liberação do carro: pré-autorização, contrato assinado, assinaturas
     * dos motoristas, vistoria aprovada, locação em andamento, carro locado e
     * reserva atendida.
     *
     * @param locacao        locação entregue
     * @param carro          carro entregue
     * @param contrato       contrato da locação
     * @param cartao         cartão garantidor
     * @param autorizados    motoristas autorizados, o principal primeiro
     * @param preAutorizacao pré-autorização aprovada pela operadora
     * @param vistoria       vistoria pré-entrega aprovada
     */
    private void liberarCarro(Locacao locacao, Carro carro, Contrato contrato, CartaoCredito cartao, Set<Long> autorizados,
                              PreAutorizacaoCredito preAutorizacao, VistoriaCarro vistoria) {
        LocalDateTime momento = this.agora();
        this.daos.getPreAutorizacaoCreditoDAO().inserir(preAutorizacao);

        contrato.setCartaoGarantiaId(cartao.getId());
        contrato.setAssinadoEm(momento);
        contrato.setStatus(StatusContrato.ASSINADO);
        this.daos.getContratoDAO().atualizar(contrato);

        Set<Long> jaAssinados = this.daos.getAssinaturaAutorizacaoLocacaoDAO().listarPorLocacao(locacao.getId()).stream()
                .map(AssinaturaAutorizacaoLocacao::getClienteId)
                .collect(Collectors.toSet());
        for (Long motoristaId : autorizados) {
            if (jaAssinados.contains(motoristaId)) {
                continue;
            }
            AssinaturaAutorizacaoLocacao assinatura = new AssinaturaAutorizacaoLocacao();
            assinatura.setLocacaoId(locacao.getId());
            assinatura.setClienteId(motoristaId);
            assinatura.setAssinadoEm(momento);
            assinatura.setTipo(motoristaId.equals(contrato.getClientePrincipalId()) ? TipoAssinatura.PRINCIPAL : TipoAssinatura.ADICIONAL);
            this.daos.getAssinaturaAutorizacaoLocacaoDAO().inserir(assinatura);
        }

        this.daos.getVistoriaCarroDAO().inserir(vistoria);

        locacao.setStatus(StatusLocacao.EM_ANDAMENTO);
        locacao.setRetiradaReal(momento);
        locacao.setKmSaida(carro.getQuilometragemAtual());
        this.daos.getLocacaoDAO().atualizar(locacao);

        carro.setStatus(StatusCarro.LOCADO);
        carro.setFilialPresencaId(null);
        this.daos.getCarroDAO().atualizar(carro);

        if (locacao.getReservaId() != null) {
            Reserva reserva = this.buscarReserva(locacao.getReservaId());
            reserva.setStatus(StatusReserva.ATENDIDA);
            this.daos.getReservaDAO().atualizar(reserva);
        }
        this.auditar("ENTREGA_CARRO", "locacao", locacao.getId(),
                "Carro " + carro.getId() + ", km de saída " + carro.getQuilometragemAtual()
                        + ", pré-autorização " + preAutorizacao.getCodigoReferencia());
    }

    /**
     * Solicita à operadora a reserva do valor estimado no cartão garantidor.
     * Se negada, registra a tentativa e recusa a entrega para que o agente informe
     * outro cartão.
     *
     * @param contrato contrato da locação
     * @param cartao   cartão garantidor
     * @return pré-autorização aprovada, ainda não gravada
     */
    private PreAutorizacaoCredito solicitarPreAutorizacao(Contrato contrato, CartaoCredito cartao) {
        BigDecimal valor = contrato.getValorEstimado();
        RespostaOperadora resposta = this.daos.getOperadoraCartaoDAO().solicitarPreAutorizacao(cartao, valor);
        PreAutorizacaoCredito preAutorizacao = new PreAutorizacaoCredito();
        preAutorizacao.setContratoId(contrato.getId());
        preAutorizacao.setCartaoCreditoId(cartao.getId());
        preAutorizacao.setValor(valor);
        preAutorizacao.setSolicitadaEm(this.agora());
        if (resposta.aprovada()) {
            preAutorizacao.setStatus(StatusPreAutorizacao.AUTORIZADA);
            preAutorizacao.setCodigoReferencia(resposta.codigoReferencia());
            return preAutorizacao;
        }
        preAutorizacao.setStatus(StatusPreAutorizacao.NEGADA);
        this.emTransacao(() -> {
            this.daos.getPreAutorizacaoCreditoDAO().inserir(preAutorizacao);
            this.auditar("PRE_AUTORIZACAO_NEGADA", "pre_autorizacao_credito", preAutorizacao.getId(),
                    "Contrato " + contrato.getId() + ", cartão " + cartao.getId());
        });
        this.notificarObservadores();
        throw new RegraNegocioException("Pré-autorização de crédito negada pela operadora ("
                + resposta.mensagem() + "). Informe outro cartão garantidor de um motorista autorizado.");
    }

    /**
     * Libera na operadora o crédito reservado quando a entrega é bloqueada depois
     * da pré-autorização, registrando-a como cancelada e, se houver, a vistoria reprovada.
     *
     * @param preAutorizacao pré-autorização aprovada
     * @param vistoria       vistoria reprovada a registrar, ou nulo
     */
    private void liberarCredito(PreAutorizacaoCredito preAutorizacao, VistoriaCarro vistoria) {
        this.daos.getOperadoraCartaoDAO().cancelarPreAutorizacao(preAutorizacao.getCodigoReferencia());
        preAutorizacao.setStatus(StatusPreAutorizacao.CANCELADA);
        this.emTransacao(() -> {
            this.daos.getPreAutorizacaoCreditoDAO().inserir(preAutorizacao);
            if (vistoria != null) {
                this.daos.getVistoriaCarroDAO().inserir(vistoria);
            }
            this.auditar("ENTREGA_BLOQUEADA", "contrato", preAutorizacao.getContratoId(),
                    vistoria != null ? "Vistoria pré-entrega reprovada" : "Motorista responsável inapto");
        });
        this.notificarObservadores();
    }

    /**
     * Verifica os requisitos de um motorista autorizado.
     *
     * @param motorista  motorista
     * @param data       data da retirada
     * @param paisFilial país da filial de retirada
     * @return pendências do motorista
     */
    private List<String> verificarRequisitosMotorista(Cliente motorista, LocalDate data, String paisFilial) {
        int idadeMinima = this.parametros.inteiro(Parametros.IDADE_MINIMA_MOTORISTA);
        int anosHabilitacao = this.parametros.inteiro(Parametros.TEMPO_MINIMO_HABILITACAO_ANOS);
        List<String> pendencias = new ArrayList<>();
        String nome = motorista.getNome();
        List<Habilitacao> validas = this.daos.getHabilitacaoDAO().listarPorCliente(motorista.getId()).stream()
                .filter(h -> !h.getDataValidade().isBefore(data))
                .toList();
        if (validas.isEmpty()) {
            pendencias.add(nome + ": não possui habilitação válida (RNF09).");
        } else if (validas.stream().noneMatch(h -> !h.getDataPrimeiraHabilitacao().plusYears(anosHabilitacao).isAfter(data))) {
            pendencias.add(nome + ": habilitado há menos de " + anosHabilitacao + " ano(s) (RN17).");
        }
        int idade = Period.between(motorista.getDataNascimento(), data).getYears();
        if (idade <= idadeMinima) {
            pendencias.add(nome + ": tem " + idade + " anos; a idade deve ser superior a " + idadeMinima + " (RN17).");
        }
        boolean segurado = this.daos.getSeguroMotoristaDAO().listarPorCliente(motorista.getId()).stream()
                .anyMatch(s -> !s.getDataValidade().isBefore(data) && cobrePais(s, paisFilial));
        if (!segurado) {
            pendencias.add(nome + ": sem apólice de seguro válida que cubra " + paisFilial + " (RNF10).");
        }
        return pendencias;
    }

    /**
     * Verifica se o país consta entre os países cobertos pela apólice.
     *
     * @param seguro apólice
     * @param pais   país a verificar
     * @return {@code true} se o país consta entre os países cobertos pela apólice
     */
    private static boolean cobrePais(SeguroMotorista seguro, String pais) {
        return seguro.getPaisesCobertos() != null && Arrays.stream(seguro.getPaisesCobertos().split(","))
                .map(String::trim)
                .anyMatch(coberto -> coberto.equalsIgnoreCase(pais.trim()));
    }

    /**
     * Busca locação programada.
     *
     * @param locacaoId locação
     * @return locação programada
     */
    private Locacao buscarLocacaoProgramada(Long locacaoId) {
        Locacao locacao = this.daos.getLocacaoDAO().buscarPorId(locacaoId)
                .orElseThrow(() -> new RegraNegocioException("Locação não encontrada."));
        if (locacao.getStatus() != StatusLocacao.PROGRAMADA) {
            throw new RegraNegocioException("A locação #" + locacaoId + " não está aguardando entrega (situação: "
                    + locacao.getStatus() + ").");
        }
        return locacao;
    }

    /**
     * Localiza a locação programada da reserva ou monta uma nova, ainda não gravada,
     * com o carro da alocação ativa.
     *
     * @param reservaId reserva alocada
     * @return locação da reserva
     */
    private Locacao localizarLocacaoDaReserva(Long reservaId) {
        Reserva reserva = this.buscarReserva(exigir(reservaId, "a reserva ou a locação a entregar"));
        if (reserva.getStatus() != StatusReserva.ALOCADA) {
            throw new RegraNegocioException("A reserva #" + reservaId + " não está alocada (situação: " + reserva.getStatus() + ").");
        }
        if (reserva.getRetiradaPrevista().toLocalDate().isAfter(this.hoje())) {
            throw new RegraNegocioException("A retirada da reserva #" + reservaId + " está prevista para "
                    + reserva.getRetiradaPrevista().format(FORMATO_DATA) + ".");
        }
        Optional<Locacao> existente = this.daos.getLocacaoDAO().buscarPorReserva(reservaId);
        if (existente.isPresent()) {
            return this.buscarLocacaoProgramada(existente.get().getId());
        }
        AlocacaoReserva alocacao = this.daos.getAlocacaoReservaDAO().buscarAtivaPorReserva(reservaId)
                .orElseThrow(() -> new RegraNegocioException("Ausência de carro alocado para a reserva #" + reservaId + "."));
        Locacao locacao = new Locacao();
        locacao.setReservaId(reserva.getId());
        locacao.setCarroId(alocacao.getCarroId());
        locacao.setFilialRetiradaId(reserva.getFilialRetiradaId());
        locacao.setFilialDevolucaoPrevistaId(reserva.getFilialDevolucaoPrevistaId());
        locacao.setRetiradaPrevista(reserva.getRetiradaPrevista());
        locacao.setDevolucaoPrevista(reserva.getDevolucaoPrevista());
        locacao.setStatus(StatusLocacao.PROGRAMADA);
        return locacao;
    }

    /**
     * Verifica a existência do carro alocado à locação e se ele pode ser entregue.
     *
     * @param locacao locação
     * @return carro alocado
     */
    private Carro verificarCarroAlocado(Locacao locacao) {
        if (locacao.getCarroId() == null) {
            throw new RegraNegocioException("Ausência de carro alocado.");
        }
        Carro carro = this.daos.getCarroDAO().buscarPorId(locacao.getCarroId())
                .orElseThrow(() -> new RegraNegocioException("Ausência de carro alocado."));
        if (CARRO_INDISPONIVEL.contains(carro.getStatus())) {
            throw new RegraNegocioException("O carro alocado " + carro + " não pode ser entregue (situação: "
                    + carro.getStatus() + ").");
        }
        return carro;
    }

    /**
     * Obtém cliente da reserva de origem, que será o motorista principal.
     *
     * @param locacao locação sem contrato
     * @return cliente da reserva de origem, que será o motorista principal
     */
    private Long clienteDaReserva(Locacao locacao) {
        if (locacao.getReservaId() == null) {
            throw new RegraNegocioException("A locação não tem contrato nem reserva: não é possível identificar o cliente.");
        }
        return this.buscarReserva(locacao.getReservaId()).getClienteId();
    }

    /**
     * Busca a reserva.
     *
     * @param reservaId reserva
     * @return a reserva
     */
    private Reserva buscarReserva(Long reservaId) {
        return this.daos.getReservaDAO().buscarPorId(reservaId)
                .orElseThrow(() -> new RegraNegocioException("Reserva não encontrada."));
    }

    /**
     * Obtém linha da lista de entregas pendentes.
     *
     * @param locacao locação programada
     * @return linha da lista de entregas pendentes
     */
    private EntregaPendente descrever(Locacao locacao) {
        Optional<Contrato> contrato = this.daos.getContratoDAO().buscarPorLocacao(locacao.getId());
        Long clienteId = contrato.map(Contrato::getClientePrincipalId)
                .orElseGet(() -> locacao.getReservaId() == null ? null : this.buscarReserva(locacao.getReservaId()).getClienteId());
        BigDecimal valor = contrato.map(Contrato::getValorEstimado).orElseGet(() -> this.estimar(locacao));
        return new EntregaPendente(locacao.getReservaId(), locacao.getId(), clienteId, this.nomeCliente(clienteId),
                locacao.getCarroId(), this.descreverCarro(locacao.getCarroId()), locacao.getRetiradaPrevista(),
                locacao.getDevolucaoPrevista(), valor);
    }

    /**
     * Obtém linha da lista de entregas pendentes.
     *
     * @param reserva reserva alocada ainda sem locação
     * @return linha da lista de entregas pendentes
     */
    private EntregaPendente descrever(Reserva reserva) {
        Long carroId = this.daos.getAlocacaoReservaDAO().buscarAtivaPorReserva(reserva.getId())
                .map(AlocacaoReserva::getCarroId).orElse(null);
        BigDecimal valor = null;
        if (carroId != null) {
            Locacao simulada = new Locacao();
            simulada.setReservaId(reserva.getId());
            simulada.setCarroId(carroId);
            simulada.setRetiradaPrevista(reserva.getRetiradaPrevista());
            simulada.setDevolucaoPrevista(reserva.getDevolucaoPrevista());
            valor = this.estimar(simulada);
        }
        return new EntregaPendente(reserva.getId(), null, reserva.getClienteId(), this.nomeCliente(reserva.getClienteId()),
                carroId, carroId == null ? "Ausência de carro alocado" : this.descreverCarro(carroId),
                reserva.getRetiradaPrevista(), reserva.getDevolucaoPrevista(), valor);
    }

    /**
     * Obtém valor estimado pelo grupo tarifado.
     *
     * @param locacao locação, gravada ou não, com carro e período
     * @return valor estimado pelo grupo tarifado
     */
    private BigDecimal estimar(Locacao locacao) {
        return this.calculoTarifa.estimarValorLocacao(this.calculoTarifa.obterGrupoTarifado(locacao),
                locacao.getRetiradaPrevista(), locacao.getDevolucaoPrevista());
    }

    /**
     * Obtém nome do cliente, ou texto vazio.
     *
     * @param clienteId cliente, ou nulo
     * @return nome do cliente, ou texto vazio
     */
    private String nomeCliente(Long clienteId) {
        return clienteId == null ? "" : this.daos.getClienteDAO().buscarPorId(clienteId).map(Cliente::getNome).orElse("");
    }

    /**
     * Obtém placa e modelo do carro.
     *
     * @param carroId carro
     * @return placa e modelo do carro
     */
    private String descreverCarro(Long carroId) {
        return this.daos.getCarroDAO().buscarPorId(carroId)
                .map(carro -> carro + this.daos.getModeloCarroDAO().buscarPorId(carro.getModeloCarroId())
                        .map(modelo -> " - " + modelo.getNome()).orElse(""))
                .orElse("Carro #" + carroId);
    }
}
