package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.dao.RespostaOperadora;
import br.cefet.vocealuga.model.entity.AlocacaoReserva;
import br.cefet.vocealuga.model.entity.AssinaturaAutorizacaoLocacao;
import br.cefet.vocealuga.model.entity.Carro;
import br.cefet.vocealuga.model.entity.CartaoCredito;
import br.cefet.vocealuga.model.entity.Cliente;
import br.cefet.vocealuga.model.entity.Contrato;
import br.cefet.vocealuga.model.entity.Filial;
import br.cefet.vocealuga.model.entity.Habilitacao;
import br.cefet.vocealuga.model.entity.Locacao;
import br.cefet.vocealuga.model.entity.PreAutorizacaoCredito;
import br.cefet.vocealuga.model.entity.Reserva;
import br.cefet.vocealuga.model.entity.SeguroMotorista;
import br.cefet.vocealuga.model.entity.VistoriaCarro;
import br.cefet.vocealuga.model.entity.enums.StatusCarro;
import br.cefet.vocealuga.model.entity.enums.StatusContrato;
import br.cefet.vocealuga.model.entity.enums.StatusLocacao;
import br.cefet.vocealuga.model.entity.enums.StatusPreAutorizacao;
import br.cefet.vocealuga.model.entity.enums.StatusReserva;
import br.cefet.vocealuga.model.entity.enums.TipoAssinatura;
import br.cefet.vocealuga.model.entity.enums.TipoVistoria;
import br.cefet.vocealuga.model.factory.DAOFactory;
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
 * Implementa o diagrama de atividades 05 (Entrega do Carro) e os requisitos RF18,
 * RF31, RF43 e RF44, aplicando as regras RN16, RN17, RN25, RN26 e RN27 e os
 * requisitos não funcionais RNF09, RNF10 e RNF11. A entrega parte de uma reserva
 * alocada ou de uma locação programada (imediata ou com carro de concorrente).
 */
public class EntregaModel extends ModeloBase {

    /** Formato de data usado nas mensagens. */
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Set<StatusCarro> CARRO_INDISPONIVEL = Set.of(
            StatusCarro.LOCADO, StatusCarro.EM_MANUTENCAO, StatusCarro.EM_TRANSFERENCIA, StatusCarro.VENDIDO);

    /** Cálculos de tarifa usados na estimativa do contrato. */
    private final CalculoTarifaModel calculoTarifa;

    /**
     * @param daos          fábrica de DAOs
     * @param relogio       relógio de referência
     * @param sessao        sessão do usuário autenticado
     * @param calculoTarifa cálculos de tarifa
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
        Long filialId = sessao.getFilialId();
        List<EntregaPendente> pendentes = new ArrayList<>();
        for (Locacao locacao : daos.getLocacaoDAO().listarPorStatus(StatusLocacao.PROGRAMADA)) {
            if (filialId == null || filialId.equals(locacao.getFilialRetiradaId())) {
                pendentes.add(descrever(locacao));
            }
        }
        LocalDateTime fimDeHoje = hoje().plusDays(1).atStartOfDay();
        for (Reserva reserva : daos.getReservaDAO().listarPorStatus(StatusReserva.ALOCADA)) {
            if ((filialId == null || filialId.equals(reserva.getFilialRetiradaId()))
                    && reserva.getRetiradaPrevista().isBefore(fimDeHoje)
                    && daos.getLocacaoDAO().buscarPorReserva(reserva.getId()).isEmpty()) {
                pendentes.add(descrever(reserva));
            }
        }
        pendentes.sort((a, b) -> a.retiradaPrevista().compareTo(b.retiradaPrevista()));
        return pendentes;
    }

    /**
     * @return clientes cadastrados, candidatos a motorista adicional
     */
    public List<Cliente> listarClientes() {
        return daos.getClienteDAO().listarTodos();
    }

    /**
     * @param clienteId cliente
     * @return o cliente
     */
    public Cliente buscarCliente(Long clienteId) {
        return daos.getClienteDAO().buscarPorId(clienteId)
                .orElseThrow(() -> new RegraNegocioException("Cliente não encontrado."));
    }

    /**
     * @param clienteIds motoristas autorizados
     * @return cartões dos motoristas autorizados, candidatos a cartão garantidor
     */
    public List<CartaoCredito> listarCartoesDosMotoristas(Collection<Long> clienteIds) {
        List<CartaoCredito> cartoes = new ArrayList<>();
        for (Long clienteId : new LinkedHashSet<>(clienteIds)) {
            if (clienteId != null) {
                cartoes.addAll(daos.getCartaoCreditoDAO().listarPorCliente(clienteId));
            }
        }
        return cartoes;
    }

    /**
     * Prepara a locação a ser entregue (início do diagrama 05).
     * <p>
     * A partir de uma reserva alocada, cria a locação programada com o carro da
     * alocação ativa, as filiais e o período da reserva; sem carro alocado, a
     * entrega é recusada. Se a locação ainda não tem contrato (reserva ou carro de
     * concorrente), cria o contrato pendente com o cliente da reserva como motorista
     * principal, o cartão informado e o valor estimado (RN25).
     *
     * @param reservaId  reserva alocada, quando a entrega parte de uma reserva
     * @param locacaoId  locação programada, quando já existe
     * @param cartaoId   cartão garantidor; obrigatório quando é preciso criar o contrato
     * @return locação programada, com contrato
     */
    public Locacao prepararEntrega(Long reservaId, Long locacaoId, Long cartaoId) {
        Locacao locacao = locacaoId != null ? buscarLocacaoProgramada(locacaoId) : localizarLocacaoDaReserva(reservaId);
        Carro carro = verificarCarroAlocado(locacao);
        Optional<Contrato> contratoExistente = locacao.getId() == null
                ? Optional.empty() : daos.getContratoDAO().buscarPorLocacao(locacao.getId());
        if (locacao.getId() != null && contratoExistente.isPresent()) {
            return locacao;
        }
        Contrato contrato = new Contrato();
        contrato.setClientePrincipalId(clienteDaReserva(locacao));
        contrato.setCartaoGarantiaId(daos.getCartaoCreditoDAO()
                .buscarPorId(exigir(cartaoId, "o cartão garantidor"))
                .orElseThrow(() -> new RegraNegocioException("Cartão garantidor não encontrado."))
                .getId());
        contrato.setValorEstimado(calculoTarifa.estimarValorLocacao(calculoTarifa.obterGrupoTarifado(locacao),
                locacao.getRetiradaPrevista(), locacao.getDevolucaoPrevista()));
        contrato.setStatus(StatusContrato.PENDENTE);
        emTransacao(() -> {
            if (locacao.getId() == null) {
                daos.getLocacaoDAO().inserir(locacao);
            }
            contrato.setLocacaoId(locacao.getId());
            daos.getContratoDAO().inserir(contrato);
            auditar("PREPARACAO_ENTREGA", "locacao", locacao.getId(),
                    "Carro " + carro.getId() + (locacao.getReservaId() != null ? ", reserva " + locacao.getReservaId() : ""));
        });
        notificarObservadores();
        return locacao;
    }

    /**
     * Verifica os motoristas autorizados da locação (RF31, RN17, RNF09, RNF10).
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
            pendencias.addAll(verificarRequisitosMotorista(buscarCliente(motoristaId), data, paisFilial));
        }
        return pendencias;
    }

    /**
     * Executa a entrega do carro na ordem do diagrama 05.
     * <ol>
     *   <li>Prepara a locação e verifica o carro alocado.</li>
     *   <li>Confere se o motorista responsável consta como autorizado e se todos os
     *       motoristas autorizados atendem às exigências (RF31, RN17, RNF09, RNF10).</li>
     *   <li>Recusa se o responsável já tem outro carro alugado (RN16).</li>
     *   <li>Exige cartão garantidor de um motorista autorizado e solicita a
     *       pré-autorização do valor estimado (RN25, RF43); se negada, a tentativa é
     *       registrada e o agente pode informar outro cartão.</li>
     *   <li>Confere a aptidão do motorista responsável (RN26).</li>
     *   <li>Confere a vistoria pré-entrega (RF44, RN27, RNF11).</li>
     *   <li>Registra assinaturas, vistoria e libera o carro: locação em andamento,
     *       quilometragem de saída, carro locado e reserva atendida (RF18).</li>
     * </ol>
     * Se a entrega for bloqueada depois da pré-autorização, o crédito reservado é
     * liberado na operadora.
     *
     * @param dados dados reunidos pelo agente
     * @return locação em andamento
     */
    public Locacao realizarEntrega(DadosEntrega dados) {
        exigir(dados, "os dados da entrega");
        Long cartaoId = exigir(dados.cartaoGarantidorId(), "o cartão garantidor");
        Locacao locacao = prepararEntrega(dados.reservaId(), dados.locacaoId(), cartaoId);
        Carro carro = verificarCarroAlocado(locacao);
        Contrato contrato = daos.getContratoDAO().buscarPorLocacao(locacao.getId())
                .orElseThrow(() -> new RegraNegocioException("Contrato da locação não encontrado."));
        Filial filial = daos.getFilialDAO().buscarPorId(locacao.getFilialRetiradaId())
                .orElseThrow(() -> new RegraNegocioException("Filial de retirada não encontrada."));

        Set<Long> autorizados = new LinkedHashSet<>();
        autorizados.add(contrato.getClientePrincipalId());
        if (dados.motoristasAdicionaisIds() != null) {
            dados.motoristasAdicionaisIds().stream().filter(Objects::nonNull).forEach(autorizados::add);
        }
        Long responsavelId = exigir(dados.motoristaResponsavelId(), "o motorista responsável pela retirada");
        if (!autorizados.contains(responsavelId)) {
            throw new RegraNegocioException("Entrega bloqueada: o motorista responsável não está autorizado na locação.");
        }
        List<String> pendencias = verificarMotoristas(autorizados, hoje(), filial.getPais());
        if (!pendencias.isEmpty()) {
            throw new RegraNegocioException("Entrega bloqueada: motoristas não atendem às exigências.\n- "
                    + String.join("\n- ", pendencias));
        }
        boolean outroCarro = daos.getLocacaoDAO().listarPorCliente(responsavelId).stream()
                .anyMatch(l -> l.getStatus() == StatusLocacao.EM_ANDAMENTO && !Objects.equals(l.getId(), locacao.getId()));
        if (outroCarro) {
            throw new RegraNegocioException("Entrega bloqueada: o motorista responsável já possui outro carro alugado (RN16).");
        }

        CartaoCredito cartao = daos.getCartaoCreditoDAO().buscarPorId(cartaoId)
                .orElseThrow(() -> new RegraNegocioException("Cartão garantidor não encontrado."));
        if (!autorizados.contains(cartao.getClienteId())) {
            throw new RegraNegocioException("Cartão garantidor rejeitado: o cartão não pertence a um dos motoristas autorizados. Entrega bloqueada.");
        }
        PreAutorizacaoCredito preAutorizacao = solicitarPreAutorizacao(contrato, cartao);

        if (!dados.motoristaApto()) {
            liberarCredito(preAutorizacao, null);
            throw new RegraNegocioException("Entrega bloqueada por incapacidade do motorista responsável (RN26).");
        }
        ChecklistVistoria checklist = exigir(dados.vistoria(), "a vistoria pré-entrega");
        VistoriaCarro vistoria = new VistoriaCarro();
        vistoria.setLocacaoId(locacao.getId());
        vistoria.setCarroId(carro.getId());
        vistoria.setFuncionarioId(sessao.getUsuarioId());
        vistoria.setTipo(TipoVistoria.PRE_ENTREGA);
        vistoria.setRealizadaEm(agora());
        vistoria.setCondicoes(checklist.descrever()
                + (dados.observacoes() == null || dados.observacoes().isBlank() ? "" : " Observações: " + dados.observacoes().trim()));
        vistoria.setAprovada(checklist.aprovada());
        if (!checklist.aprovada()) {
            liberarCredito(preAutorizacao, vistoria);
            throw new RegraNegocioException("Entrega bloqueada até preparação, reparo ou regularização do carro (RN27). Itens pendentes: "
                    + String.join(", ", checklist.itensPendentes()) + ".");
        }

        try {
            emTransacao(() -> liberarCarro(locacao, carro, contrato, cartao, autorizados, preAutorizacao, vistoria));
        } catch (RuntimeException e) {
            daos.getOperadoraCartaoDAO().cancelarPreAutorizacao(preAutorizacao.getCodigoReferencia());
            throw e;
        }
        notificarObservadores();
        return locacao;
    }

    /**
     * Grava a liberação do carro: pré-autorização, contrato assinado, assinaturas
     * dos motoristas, vistoria aprovada, locação em andamento, carro locado e
     * reserva atendida (RF18, RF31, RF43, RF44).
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
        LocalDateTime momento = agora();
        daos.getPreAutorizacaoCreditoDAO().inserir(preAutorizacao);

        contrato.setCartaoGarantiaId(cartao.getId());
        contrato.setAssinadoEm(momento);
        contrato.setStatus(StatusContrato.ASSINADO);
        daos.getContratoDAO().atualizar(contrato);

        Set<Long> jaAssinados = daos.getAssinaturaAutorizacaoLocacaoDAO().listarPorLocacao(locacao.getId()).stream()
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
            daos.getAssinaturaAutorizacaoLocacaoDAO().inserir(assinatura);
        }

        daos.getVistoriaCarroDAO().inserir(vistoria);

        locacao.setStatus(StatusLocacao.EM_ANDAMENTO);
        locacao.setRetiradaReal(momento);
        locacao.setKmSaida(carro.getQuilometragemAtual());
        daos.getLocacaoDAO().atualizar(locacao);

        carro.setStatus(StatusCarro.LOCADO);
        carro.setFilialPresencaId(null);
        daos.getCarroDAO().atualizar(carro);

        if (locacao.getReservaId() != null) {
            Reserva reserva = buscarReserva(locacao.getReservaId());
            reserva.setStatus(StatusReserva.ATENDIDA);
            daos.getReservaDAO().atualizar(reserva);
        }
        auditar("ENTREGA_CARRO", "locacao", locacao.getId(),
                "Carro " + carro.getId() + ", km de saída " + carro.getQuilometragemAtual()
                        + ", pré-autorização " + preAutorizacao.getCodigoReferencia());
    }

    /**
     * Solicita à operadora a reserva do valor estimado no cartão garantidor (RN25).
     * Se negada, registra a tentativa e recusa a entrega para que o agente informe
     * outro cartão.
     *
     * @param contrato contrato da locação
     * @param cartao   cartão garantidor
     * @return pré-autorização aprovada, ainda não gravada
     */
    private PreAutorizacaoCredito solicitarPreAutorizacao(Contrato contrato, CartaoCredito cartao) {
        BigDecimal valor = contrato.getValorEstimado();
        RespostaOperadora resposta = daos.getOperadoraCartaoDAO().solicitarPreAutorizacao(cartao, valor);
        PreAutorizacaoCredito preAutorizacao = new PreAutorizacaoCredito();
        preAutorizacao.setContratoId(contrato.getId());
        preAutorizacao.setCartaoCreditoId(cartao.getId());
        preAutorizacao.setValor(valor);
        preAutorizacao.setSolicitadaEm(agora());
        if (resposta.aprovada()) {
            preAutorizacao.setStatus(StatusPreAutorizacao.AUTORIZADA);
            preAutorizacao.setCodigoReferencia(resposta.codigoReferencia());
            return preAutorizacao;
        }
        preAutorizacao.setStatus(StatusPreAutorizacao.NEGADA);
        emTransacao(() -> {
            daos.getPreAutorizacaoCreditoDAO().inserir(preAutorizacao);
            auditar("PRE_AUTORIZACAO_NEGADA", "pre_autorizacao_credito", preAutorizacao.getId(),
                    "Contrato " + contrato.getId() + ", cartão " + cartao.getId());
        });
        notificarObservadores();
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
        daos.getOperadoraCartaoDAO().cancelarPreAutorizacao(preAutorizacao.getCodigoReferencia());
        preAutorizacao.setStatus(StatusPreAutorizacao.CANCELADA);
        emTransacao(() -> {
            daos.getPreAutorizacaoCreditoDAO().inserir(preAutorizacao);
            if (vistoria != null) {
                daos.getVistoriaCarroDAO().inserir(vistoria);
            }
            auditar("ENTREGA_BLOQUEADA", "contrato", preAutorizacao.getContratoId(),
                    vistoria != null ? "Vistoria pré-entrega reprovada" : "Motorista responsável inapto");
        });
        notificarObservadores();
    }

    /**
     * Verifica os requisitos de um motorista autorizado (RN17, RNF09, RNF10).
     *
     * @param motorista  motorista
     * @param data       data da retirada
     * @param paisFilial país da filial de retirada
     * @return pendências do motorista
     */
    private List<String> verificarRequisitosMotorista(Cliente motorista, LocalDate data, String paisFilial) {
        int idadeMinima = parametros.inteiro(Parametros.IDADE_MINIMA_MOTORISTA);
        int anosHabilitacao = parametros.inteiro(Parametros.TEMPO_MINIMO_HABILITACAO_ANOS);
        List<String> pendencias = new ArrayList<>();
        String nome = motorista.getNome();
        List<Habilitacao> validas = daos.getHabilitacaoDAO().listarPorCliente(motorista.getId()).stream()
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
        boolean segurado = daos.getSeguroMotoristaDAO().listarPorCliente(motorista.getId()).stream()
                .anyMatch(s -> !s.getDataValidade().isBefore(data) && cobrePais(s, paisFilial));
        if (!segurado) {
            pendencias.add(nome + ": sem apólice de seguro válida que cubra " + paisFilial + " (RNF10).");
        }
        return pendencias;
    }

    /**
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
     * @param locacaoId locação
     * @return locação programada
     */
    private Locacao buscarLocacaoProgramada(Long locacaoId) {
        Locacao locacao = daos.getLocacaoDAO().buscarPorId(locacaoId)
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
        Reserva reserva = buscarReserva(exigir(reservaId, "a reserva ou a locação a entregar"));
        if (reserva.getStatus() != StatusReserva.ALOCADA) {
            throw new RegraNegocioException("A reserva #" + reservaId + " não está alocada (situação: " + reserva.getStatus() + ").");
        }
        if (reserva.getRetiradaPrevista().toLocalDate().isAfter(hoje())) {
            throw new RegraNegocioException("A retirada da reserva #" + reservaId + " está prevista para "
                    + reserva.getRetiradaPrevista().format(FORMATO_DATA) + ".");
        }
        Optional<Locacao> existente = daos.getLocacaoDAO().buscarPorReserva(reservaId);
        if (existente.isPresent()) {
            return buscarLocacaoProgramada(existente.get().getId());
        }
        AlocacaoReserva alocacao = daos.getAlocacaoReservaDAO().buscarAtivaPorReserva(reservaId)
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
        Carro carro = daos.getCarroDAO().buscarPorId(locacao.getCarroId())
                .orElseThrow(() -> new RegraNegocioException("Ausência de carro alocado."));
        if (CARRO_INDISPONIVEL.contains(carro.getStatus())) {
            throw new RegraNegocioException("O carro alocado " + carro + " não pode ser entregue (situação: "
                    + carro.getStatus() + ").");
        }
        return carro;
    }

    /**
     * @param locacao locação sem contrato
     * @return cliente da reserva de origem, que será o motorista principal
     */
    private Long clienteDaReserva(Locacao locacao) {
        if (locacao.getReservaId() == null) {
            throw new RegraNegocioException("A locação não tem contrato nem reserva: não é possível identificar o cliente.");
        }
        return buscarReserva(locacao.getReservaId()).getClienteId();
    }

    /**
     * @param reservaId reserva
     * @return a reserva
     */
    private Reserva buscarReserva(Long reservaId) {
        return daos.getReservaDAO().buscarPorId(reservaId)
                .orElseThrow(() -> new RegraNegocioException("Reserva não encontrada."));
    }

    /**
     * @param locacao locação programada
     * @return linha da lista de entregas pendentes
     */
    private EntregaPendente descrever(Locacao locacao) {
        Optional<Contrato> contrato = daos.getContratoDAO().buscarPorLocacao(locacao.getId());
        Long clienteId = contrato.map(Contrato::getClientePrincipalId)
                .orElseGet(() -> locacao.getReservaId() == null ? null : buscarReserva(locacao.getReservaId()).getClienteId());
        BigDecimal valor = contrato.map(Contrato::getValorEstimado).orElseGet(() -> estimar(locacao));
        return new EntregaPendente(locacao.getReservaId(), locacao.getId(), clienteId, nomeCliente(clienteId),
                locacao.getCarroId(), descreverCarro(locacao.getCarroId()), locacao.getRetiradaPrevista(),
                locacao.getDevolucaoPrevista(), valor);
    }

    /**
     * @param reserva reserva alocada ainda sem locação
     * @return linha da lista de entregas pendentes
     */
    private EntregaPendente descrever(Reserva reserva) {
        Long carroId = daos.getAlocacaoReservaDAO().buscarAtivaPorReserva(reserva.getId())
                .map(AlocacaoReserva::getCarroId).orElse(null);
        BigDecimal valor = null;
        if (carroId != null) {
            Locacao simulada = new Locacao();
            simulada.setReservaId(reserva.getId());
            simulada.setCarroId(carroId);
            simulada.setRetiradaPrevista(reserva.getRetiradaPrevista());
            simulada.setDevolucaoPrevista(reserva.getDevolucaoPrevista());
            valor = estimar(simulada);
        }
        return new EntregaPendente(reserva.getId(), null, reserva.getClienteId(), nomeCliente(reserva.getClienteId()),
                carroId, carroId == null ? "Ausência de carro alocado" : descreverCarro(carroId),
                reserva.getRetiradaPrevista(), reserva.getDevolucaoPrevista(), valor);
    }

    /**
     * @param locacao locação, gravada ou não, com carro e período
     * @return valor estimado pelo grupo tarifado
     */
    private BigDecimal estimar(Locacao locacao) {
        return calculoTarifa.estimarValorLocacao(calculoTarifa.obterGrupoTarifado(locacao),
                locacao.getRetiradaPrevista(), locacao.getDevolucaoPrevista());
    }

    /**
     * @param clienteId cliente, ou nulo
     * @return nome do cliente, ou texto vazio
     */
    private String nomeCliente(Long clienteId) {
        return clienteId == null ? "" : daos.getClienteDAO().buscarPorId(clienteId).map(Cliente::getNome).orElse("");
    }

    /**
     * @param carroId carro
     * @return placa e modelo do carro
     */
    private String descreverCarro(Long carroId) {
        return daos.getCarroDAO().buscarPorId(carroId)
                .map(carro -> carro + daos.getModeloCarroDAO().buscarPorId(carro.getModeloCarroId())
                        .map(modelo -> " - " + modelo.getNome()).orElse(""))
                .orElse("Carro #" + carroId);
    }
}
