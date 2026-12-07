package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.entity.Cliente;
import br.cefet.vocealuga.model.entity.ClienteFidelidade;
import br.cefet.vocealuga.model.entity.GrupoCarro;
import br.cefet.vocealuga.model.entity.Locacao;
import br.cefet.vocealuga.model.entity.MovimentoPontos;
import br.cefet.vocealuga.model.entity.NotaFiscal;
import br.cefet.vocealuga.model.entity.NotaFiscalItem;
import br.cefet.vocealuga.model.entity.Pagamento;
import br.cefet.vocealuga.model.entity.ProgramaFidelidade;
import br.cefet.vocealuga.model.entity.Reserva;
import br.cefet.vocealuga.model.entity.enums.StatusClienteFidelidade;
import br.cefet.vocealuga.model.entity.enums.StatusLocacao;
import br.cefet.vocealuga.model.entity.enums.StatusNotaFiscal;
import br.cefet.vocealuga.model.entity.enums.StatusPagamento;
import br.cefet.vocealuga.model.entity.enums.StatusReserva;
import br.cefet.vocealuga.model.entity.enums.TipoItemNotaFiscal;
import br.cefet.vocealuga.model.entity.enums.TipoMovimentoPontos;
import br.cefet.vocealuga.model.factory.DAOFactory;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Programa de fidelidade: entrada de clientes, acúmulo, uso e expiração de pontos.
 * <p>
 * Implementa os diagramas de atividades 15 (Entrada e Acúmulo de Pontos) e
 * 16 (Uso de Pontos), os requisitos RF28, RF41 e RF42 e as regras RN19 a RN24.
 * <p>
 * Cada lote de pontos ganhos (movimento GANHO) vale até a sua data de validade.
 * Resgates consomem primeiro os lotes mais antigos ainda válidos e cada
 * expiração baixa o restante de um lote vencido; o saldo válido é a soma do que
 * resta nos lotes não vencidos.
 */
public class FidelidadeModel extends ModeloBase {

    /** Cálculos de tarifa, usados para converter o custo básico em pontos. */
    private final CalculoTarifaModel calculoTarifa;

    /**
     * @param daos          fábrica de DAOs
     * @param relogio       relógio de referência
     * @param sessao        sessão do usuário autenticado
     * @param calculoTarifa cálculos de tarifa, usado para estimar o custo básico da locação gratuita
     */
    public FidelidadeModel(DAOFactory daos, Clock relogio, Sessao sessao, CalculoTarifaModel calculoTarifa) {
        super(daos, relogio, sessao);
        this.calculoTarifa = calculoTarifa;
    }

    /**
     * Analisa se o cliente atende ao critério de entrada no programa (RF28, RN19).
     *
     * @param clienteId cliente analisado
     * @return quantidade de locações pagas no último ano, quantidade exigida e se já participa
     */
    public AnaliseEntradaFidelidade analisarEntrada(Long clienteId) {
        exigir(clienteId, "o cliente");
        ProgramaFidelidade programa = programaAtivo();
        boolean participa = daos.getClienteFidelidadeDAO().buscarPorClienteEPrograma(clienteId, programa.getId()).isPresent();
        return new AnaliseEntradaFidelidade(clienteId, listarLocacoesPagasNoUltimoAno(clienteId).size(),
                programa.getLocacoesQualificacao(), participa);
    }

    /**
     * Registra o cliente no programa de fidelidade (RF28, RN19).
     * <p>
     * Exige pelo menos a quantidade de locações pagas nos últimos 12 meses definida
     * no programa. Ao entrar, o cliente recebe os pontos das locações pagas que o
     * qualificaram e que ainda não geraram pontos (RN20).
     *
     * @param clienteId cliente a registrar
     * @return participação criada, com situação ATIVO
     */
    public ClienteFidelidade inscrever(Long clienteId) {
        exigir(clienteId, "o cliente");
        Cliente cliente = daos.getClienteDAO().buscarPorId(clienteId)
                .orElseThrow(() -> new RegraNegocioException("Cliente não encontrado."));
        ProgramaFidelidade programa = programaAtivo();
        Optional<ClienteFidelidade> existente = daos.getClienteFidelidadeDAO().buscarPorClienteEPrograma(clienteId, programa.getId());
        if (existente.isPresent()) {
            throw new RegraNegocioException("O cliente já está registrado no programa de fidelidade (situação: "
                    + existente.get().getStatus() + ").");
        }
        List<Locacao> pagas = listarLocacoesPagasNoUltimoAno(clienteId);
        if (pagas.size() < programa.getLocacoesQualificacao()) {
            throw new RegraNegocioException("O cliente não atende ao critério de entrada: possui " + pagas.size()
                    + " locação(ões) paga(s) no último ano e são exigidas " + programa.getLocacoesQualificacao() + ".");
        }
        ClienteFidelidade participacao = new ClienteFidelidade();
        participacao.setClienteId(clienteId);
        participacao.setProgramaFidelidadeId(programa.getId());
        participacao.setQualificadoEm(agora());
        participacao.setStatus(StatusClienteFidelidade.ATIVO);
        emTransacao(() -> {
            daos.getClienteFidelidadeDAO().inserir(participacao);
            int pontos = 0;
            for (Locacao locacao : pagas) {
                if (!isGratuita(locacao) && !jaPontuou(locacao.getId())) {
                    pontos += gerarPontos(participacao, programa, locacao);
                }
            }
            auditar("ENTRADA_FIDELIDADE", "cliente_fidelidade", participacao.getId(),
                    cliente.getNome() + "; " + pagas.size() + " locações pagas; " + pontos + " pontos iniciais");
        });
        notificarObservadores();
        return participacao;
    }

    /**
     * Gera os pontos de uma locação paga, se for o caso (RN20, RN23, RN24, RF41).
     * <p>
     * Só há pontos quando o cliente principal participa do programa, a locação está
     * paga, não foi gratuita e ainda não gerou pontos. Os pontos valem pelo
     * número de anos configurado. Em qualquer outro caso nada é feito, pois o
     * método é chamado ao final de todo pagamento.
     *
     * @param locacaoId locação cujo pagamento foi concluído
     */
    public void registrarPontosDaLocacao(Long locacaoId) {
        if (locacaoId == null) {
            return;
        }
        Optional<Locacao> locacao = daos.getLocacaoDAO().buscarPorId(locacaoId);
        if (locacao.isEmpty()) {
            return;
        }
        Optional<ClienteFidelidade> participacao = clienteDaLocacao(locacao.get())
                .flatMap(clienteId -> daos.getClienteFidelidadeDAO().buscarAtivaPorCliente(clienteId));
        if (participacao.isEmpty() || !isPaga(locacao.get()) || isGratuita(locacao.get()) || jaPontuou(locacaoId)) {
            return;
        }
        ProgramaFidelidade programa = daos.getProgramaFidelidadeDAO().buscarPorId(participacao.get().getProgramaFidelidadeId())
                .orElseThrow(() -> new RegraNegocioException("Programa de fidelidade não encontrado."));
        int pontos = emTransacao(() -> {
            int gerados = gerarPontos(participacao.get(), programa, locacao.get());
            if (gerados > 0) {
                auditar("GANHO_PONTOS", "movimento_pontos", locacaoId, gerados + " pontos pela locação " + locacaoId);
            }
            return gerados;
        });
        if (pontos > 0) {
            notificarObservadores();
        }
    }

    /**
     * @param clienteId cliente
     * @return {@code true} se o cliente participa do programa com situação ATIVO (usado na prioridade, RF29)
     */
    public boolean isFidelizado(Long clienteId) {
        return clienteId != null && daos.getClienteFidelidadeDAO().buscarAtivaPorCliente(clienteId).isPresent();
    }

    /**
     * Saldo de pontos válidos do cliente (RN24).
     *
     * @param clienteId cliente
     * @return pontos de lotes não vencidos e ainda não consumidos; zero se o cliente não participa
     */
    public int consultarSaldo(Long clienteId) {
        return daos.getClienteFidelidadeDAO().buscarAtivaPorCliente(clienteId)
                .map(this::saldoValido)
                .orElse(0);
    }

    /**
     * Extrato de pontos do cliente.
     *
     * @param clienteId cliente
     * @return movimentos da conta em ordem cronológica; vazio se o cliente não participa
     */
    public List<MovimentoPontos> listarExtrato(Long clienteId) {
        return daos.getClienteFidelidadeDAO().buscarAtivaPorCliente(clienteId)
                .map(participacao -> daos.getMovimentoPontosDAO().listarPorClienteFidelidade(participacao.getId()))
                .orElse(List.of());
    }

    /**
     * @return participantes ativos do programa com o saldo de pontos válidos
     */
    public List<ParticipanteFidelidade> listarParticipantes() {
        List<ParticipanteFidelidade> participantes = new ArrayList<>();
        for (ClienteFidelidade participacao : daos.getClienteFidelidadeDAO().listarTodos()) {
            if (participacao.getStatus() != StatusClienteFidelidade.ATIVO) {
                continue;
            }
            daos.getClienteDAO().buscarPorId(participacao.getClienteId()).ifPresent(cliente ->
                    participantes.add(new ParticipanteFidelidade(participacao, cliente, saldoValido(participacao))));
        }
        participantes.sort(Comparator.comparing(p -> p.cliente().getNome()));
        return participantes;
    }

    /**
     * @param clienteId cliente
     * @return reservas pendentes ou confirmadas do cliente, candidatas a locação gratuita
     */
    public List<Reserva> listarReservasParaResgate(Long clienteId) {
        return daos.getReservaDAO().listarPorCliente(clienteId).stream()
                .filter(r -> r.getStatus() == StatusReserva.PENDENTE || r.getStatus() == StatusReserva.CONFIRMADA)
                .toList();
    }

    /**
     * @param clienteId cliente
     * @return locações do cliente já devolvidas, com nota emitida e ainda não encerradas (RF42)
     */
    public List<Locacao> listarLocacoesParaUsoDePontos(Long clienteId) {
        return daos.getLocacaoDAO().listarPorCliente(clienteId).stream()
                .filter(l -> clienteDaLocacao(l).map(clienteId::equals).orElse(false))
                .filter(this::aguardaPagamento)
                .toList();
    }

    /**
     * Reserva uma locação gratuita com pontos (RN21, RN22; diagrama 16).
     * <p>
     * Os pontos cobrem apenas o custo básico estimado (diárias do grupo reservado
     * no período); extras, seguro, combustível e impostos continuam a ser pagos
     * em dinheiro ou cartão. A retirada deve estar a pelo menos a antecedência
     * configurada da data em que a reserva foi feita.
     *
     * @param reservaId reserva pendente ou confirmada do participante
     * @return pontos resgatados
     */
    public int resgatarLocacaoGratuita(Long reservaId) {
        exigir(reservaId, "a reserva");
        Reserva reserva = daos.getReservaDAO().buscarPorId(reservaId)
                .orElseThrow(() -> new RegraNegocioException("Reserva não encontrada."));
        if (reserva.getStatus() != StatusReserva.PENDENTE && reserva.getStatus() != StatusReserva.CONFIRMADA) {
            throw new RegraNegocioException("Somente reservas pendentes ou confirmadas podem ser convertidas em locação gratuita.");
        }
        ClienteFidelidade participacao = exigirParticipacao(reserva.getClienteId());
        if (temResgate(daos.getMovimentoPontosDAO().listarPorReserva(reservaId))) {
            throw new RegraNegocioException("Esta reserva já foi convertida em locação gratuita.");
        }
        int saldo = saldoValido(participacao);
        if (saldo <= 0) {
            throw new RegraNegocioException("O cliente não possui pontos válidos.");
        }
        int antecedencia = parametros.inteiro(Parametros.ANTECEDENCIA_LOCACAO_GRATUITA_DIAS);
        if (reserva.getRetiradaPrevista().isBefore(reserva.getCriadaEm().plusDays(antecedencia))
                || !reserva.getRetiradaPrevista().isAfter(agora())) {
            throw new RegraNegocioException("A locação gratuita exige reserva feita com pelo menos " + antecedencia
                    + " dias de antecedência da retirada.");
        }
        GrupoCarro grupo = daos.getGrupoCarroDAO().buscarPorId(reserva.getGrupoCarroId())
                .orElseThrow(() -> new RegraNegocioException("Grupo de carro não encontrado."));
        BigDecimal custoBasico = calculoTarifa.calcularValorBasico(grupo, reserva.getRetiradaPrevista(), reserva.getDevolucaoPrevista());
        int necessarios = custoBasico.divide(valorPonto(), 0, RoundingMode.CEILING).intValueExact();
        if (saldo < necessarios) {
            throw new RegraNegocioException("Saldo insuficiente: a locação gratuita exige " + necessarios
                    + " pontos e o cliente possui " + saldo + ".");
        }
        emTransacao(() -> {
            gravarResgate(participacao, necessarios, null, reservaId);
            auditar("RESGATE_LOCACAO_GRATUITA", "reserva", reservaId,
                    necessarios + " pontos; custo básico " + custoBasico.toPlainString());
        });
        notificarObservadores();
        return necessarios;
    }

    /**
     * Usa pontos para pagar parte do custo básico de uma locação devolvida (RF42, RN21; diagrama 16).
     * <p>
     * O valor coberto não pode passar da soma das diárias da nota fiscal, descontado
     * o que já foi coberto por pontos, nem do saldo ainda devido da nota.
     *
     * @param locacaoId locação devolvida, com nota emitida e ainda não encerrada
     * @param pontos    pontos a utilizar
     * @return valor em reais coberto pelos pontos
     */
    public BigDecimal usarPontosNaLocacao(Long locacaoId, int pontos) {
        exigir(locacaoId, "a locação");
        if (pontos <= 0) {
            throw new RegraNegocioException("Informe uma quantidade de pontos maior que zero.");
        }
        Locacao locacao = daos.getLocacaoDAO().buscarPorId(locacaoId)
                .orElseThrow(() -> new RegraNegocioException("Locação não encontrada."));
        if (!aguardaPagamento(locacao)) {
            throw new RegraNegocioException("Pontos só podem ser usados em locação devolvida, com nota fiscal emitida e ainda não encerrada.");
        }
        Long clienteId = clienteDaLocacao(locacao)
                .orElseThrow(() -> new RegraNegocioException("Contrato da locação não encontrado."));
        ClienteFidelidade participacao = exigirParticipacao(clienteId);
        int saldo = saldoValido(participacao);
        if (saldo <= 0) {
            throw new RegraNegocioException("O cliente não possui pontos válidos.");
        }
        if (pontos > saldo) {
            throw new RegraNegocioException("Saldo insuficiente: o cliente possui " + saldo + " pontos válidos.");
        }
        NotaFiscal nota = daos.getNotaFiscalDAO().buscarPorLocacao(locacaoId).orElseThrow();
        BigDecimal jaCoberto = valorCobertoPorPontos(locacaoId);
        BigDecimal limite = somaElegivel(nota).subtract(jaCoberto)
                .min(nota.getValorTotal().subtract(somaPagamentosConfirmados(nota)).subtract(jaCoberto))
                .max(BigDecimal.ZERO);
        BigDecimal valor = valorPonto().multiply(BigDecimal.valueOf(pontos)).setScale(2, RoundingMode.HALF_UP);
        if (valor.compareTo(limite) > 0) {
            int maximo = limite.divide(valorPonto(), 0, RoundingMode.FLOOR).intValue();
            throw new RegraNegocioException("Os pontos só cobrem o custo básico (diárias) ainda não pago: "
                    + "é possível usar no máximo " + maximo + " pontos nesta locação.");
        }
        emTransacao(() -> {
            gravarResgate(participacao, pontos, locacaoId, null);
            auditar("USO_PONTOS_LOCACAO", "locacao", locacaoId, pontos + " pontos = " + valor.toPlainString());
        });
        notificarObservadores();
        return valor;
    }

    /**
     * Valor em reais da locação coberto por pontos (RN21).
     * <p>
     * Soma os resgates feitos na própria locação e, se ela veio de uma reserva
     * gratuita, o custo básico coberto por aquele resgate, limitado às diárias da
     * nota fiscal.
     *
     * @param locacaoId locação
     * @return valor coberto por pontos; zero se não houver
     */
    public BigDecimal valorCobertoPorPontos(Long locacaoId) {
        BigDecimal zero = BigDecimal.ZERO.setScale(2);
        if (locacaoId == null) {
            return zero;
        }
        Optional<Locacao> locacao = daos.getLocacaoDAO().buscarPorId(locacaoId);
        if (locacao.isEmpty()) {
            return zero;
        }
        BigDecimal valorPonto = valorPonto();
        BigDecimal total = emReais(pontosResgatados(daos.getMovimentoPontosDAO().listarPorLocacao(locacaoId)), valorPonto);
        if (locacao.get().getReservaId() != null) {
            int pontosReserva = pontosResgatados(daos.getMovimentoPontosDAO().listarPorReserva(locacao.get().getReservaId()));
            if (pontosReserva > 0) {
                BigDecimal coberturaReserva = emReais(pontosReserva, valorPonto);
                Optional<NotaFiscal> nota = daos.getNotaFiscalDAO().buscarPorLocacao(locacaoId);
                if (nota.isPresent()) {
                    coberturaReserva = coberturaReserva.min(somaElegivel(nota.get()));
                }
                total = total.add(coberturaReserva);
            }
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Baixa os pontos vencidos (RN24).
     * <p>
     * Para cada lote ganho cuja validade passou e que ainda tem pontos não
     * consumidos, grava uma expiração com o restante.
     *
     * @return relatório com os pontos expirados por cliente
     */
    public RelatorioRotina expirarPontos() {
        RelatorioRotina relatorio = new RelatorioRotina("Expiração de pontos de fidelidade");
        LocalDateTime agora = agora();
        boolean alterou = false;
        for (ClienteFidelidade participacao : daos.getClienteFidelidadeDAO().listarTodos()) {
            List<Lote> vencidos = apurarLotes(daos.getMovimentoPontosDAO().listarPorClienteFidelidade(participacao.getId())).stream()
                    .filter(lote -> lote.restante > 0 && lote.vencidoEm(agora))
                    .toList();
            if (vencidos.isEmpty()) {
                continue;
            }
            int total = vencidos.stream().mapToInt(lote -> lote.restante).sum();
            emTransacao(() -> {
                for (Lote lote : vencidos) {
                    MovimentoPontos expiracao = new MovimentoPontos();
                    expiracao.setClienteFidelidadeId(participacao.getId());
                    expiracao.setTipo(TipoMovimentoPontos.EXPIRACAO);
                    expiracao.setPontos(-lote.restante);
                    expiracao.setOcorridoEm(agora);
                    daos.getMovimentoPontosDAO().inserir(expiracao);
                }
                auditar("EXPIRACAO_PONTOS", "cliente_fidelidade", participacao.getId(), total + " pontos expirados");
            });
            String nome = daos.getClienteDAO().buscarPorId(participacao.getClienteId())
                    .map(Cliente::getNome).orElse("Cliente " + participacao.getClienteId());
            relatorio.adicionar(nome + ": " + total + " ponto(s) expirado(s) em " + vencidos.size() + " lote(s).");
            alterou = true;
        }
        if (alterou) {
            notificarObservadores();
        }
        return relatorio;
    }

    /**
     * @return programa de fidelidade vigente
     */
    private ProgramaFidelidade programaAtivo() {
        return daos.getProgramaFidelidadeDAO().listarTodos().stream()
                .filter(p -> Boolean.TRUE.equals(p.getAtivo()))
                .findFirst()
                .orElseThrow(() -> new RegraNegocioException("Não há programa de fidelidade ativo."));
    }

    /**
     * @param clienteId cliente
     * @return participação ativa do cliente
     */
    private ClienteFidelidade exigirParticipacao(Long clienteId) {
        return daos.getClienteFidelidadeDAO().buscarAtivaPorCliente(clienteId)
                .orElseThrow(() -> new RegraNegocioException("O cliente não participa do programa de fidelidade."));
    }

    /**
     * Locações pagas em que o cliente foi o motorista principal, devolvidas nos últimos 12 meses (RN19).
     *
     * @param clienteId cliente
     * @return locações pagas no período
     */
    private List<Locacao> listarLocacoesPagasNoUltimoAno(Long clienteId) {
        LocalDateTime inicio = agora().minusMonths(12);
        return daos.getLocacaoDAO().listarPorCliente(clienteId).stream()
                .filter(l -> l.getDevolucaoReal() != null && !l.getDevolucaoReal().isBefore(inicio))
                .filter(l -> clienteDaLocacao(l).map(clienteId::equals).orElse(false))
                .filter(this::isPaga)
                .toList();
    }

    /**
     * @param locacao locação
     * @return cliente principal do contrato da locação, se houver contrato
     */
    private Optional<Long> clienteDaLocacao(Locacao locacao) {
        return daos.getContratoDAO().buscarPorLocacao(locacao.getId()).map(c -> c.getClientePrincipalId());
    }

    /**
     * Locação paga: encerrada, com nota emitida e quitada por pagamentos confirmados e pontos.
     *
     * @param locacao locação
     * @return {@code true} se a locação está paga
     */
    private boolean isPaga(Locacao locacao) {
        if (locacao.getStatus() != StatusLocacao.ENCERRADA) {
            return false;
        }
        Optional<NotaFiscal> nota = daos.getNotaFiscalDAO().buscarPorLocacao(locacao.getId());
        if (nota.isEmpty() || nota.get().getStatus() != StatusNotaFiscal.EMITIDA) {
            return false;
        }
        BigDecimal quitado = somaPagamentosConfirmados(nota.get()).add(valorCobertoPorPontos(locacao.getId()));
        return quitado.compareTo(nota.get().getValorTotal()) >= 0;
    }

    /**
     * Locação devolvida que aguarda pagamento: tem devolução, nota emitida e não foi encerrada nem cancelada.
     *
     * @param locacao locação
     * @return {@code true} se pontos ainda podem ser usados nela
     */
    private boolean aguardaPagamento(Locacao locacao) {
        if (locacao.getDevolucaoReal() == null
                || locacao.getStatus() == StatusLocacao.ENCERRADA || locacao.getStatus() == StatusLocacao.CANCELADA) {
            return false;
        }
        return daos.getNotaFiscalDAO().buscarPorLocacao(locacao.getId())
                .map(n -> n.getStatus() == StatusNotaFiscal.EMITIDA)
                .orElse(false);
    }

    /**
     * Locação gratuita: veio de uma reserva paga com pontos (RN23).
     *
     * @param locacao locação
     * @return {@code true} se a reserva de origem tem resgate de pontos
     */
    private boolean isGratuita(Locacao locacao) {
        return locacao.getReservaId() != null
                && temResgate(daos.getMovimentoPontosDAO().listarPorReserva(locacao.getReservaId()));
    }

    /**
     * @param locacaoId locação
     * @return {@code true} se a locação já gerou pontos
     */
    private boolean jaPontuou(Long locacaoId) {
        return daos.getMovimentoPontosDAO().listarPorLocacao(locacaoId).stream()
                .anyMatch(m -> m.getTipo() == TipoMovimentoPontos.GANHO);
    }

    /**
     * Grava o lote de pontos ganhos com uma locação (RN20, RN24).
     * <p>
     * Os pontos são o valor das diárias efetivamente pago em dinheiro ou cartão
     * multiplicado pela taxa do programa, arredondado para baixo.
     *
     * @param participacao conta de pontos
     * @param programa     programa que define a taxa de acúmulo
     * @param locacao      locação paga
     * @return pontos gerados; zero se não houver valor elegível
     */
    private int gerarPontos(ClienteFidelidade participacao, ProgramaFidelidade programa, Locacao locacao) {
        NotaFiscal nota = daos.getNotaFiscalDAO().buscarPorLocacao(locacao.getId()).orElse(null);
        if (nota == null) {
            return 0;
        }
        BigDecimal elegivelPago = somaElegivel(nota).subtract(valorCobertoPorPontos(locacao.getId())).max(BigDecimal.ZERO);
        int pontos = elegivelPago.multiply(programa.getPontosPorReal()).setScale(0, RoundingMode.FLOOR).intValue();
        if (pontos <= 0) {
            return 0;
        }
        MovimentoPontos ganho = new MovimentoPontos();
        ganho.setClienteFidelidadeId(participacao.getId());
        ganho.setLocacaoId(locacao.getId());
        ganho.setTipo(TipoMovimentoPontos.GANHO);
        ganho.setPontos(pontos);
        ganho.setOcorridoEm(agora());
        ganho.setValidadeEm(agora().plusYears(parametros.inteiro(Parametros.VALIDADE_PONTOS_ANOS)));
        daos.getMovimentoPontosDAO().inserir(ganho);
        return pontos;
    }

    /**
     * @param participacao conta de pontos
     * @param pontos       pontos usados, em valor positivo
     * @param locacaoId    locação em que os pontos foram usados, se for o caso
     * @param reservaId    reserva da locação gratuita, se for o caso
     */
    private void gravarResgate(ClienteFidelidade participacao, int pontos, Long locacaoId, Long reservaId) {
        MovimentoPontos resgate = new MovimentoPontos();
        resgate.setClienteFidelidadeId(participacao.getId());
        resgate.setLocacaoId(locacaoId);
        resgate.setReservaId(reservaId);
        resgate.setTipo(TipoMovimentoPontos.RESGATE);
        resgate.setPontos(-pontos);
        resgate.setOcorridoEm(agora());
        daos.getMovimentoPontosDAO().inserir(resgate);
    }

    /**
     * Soma dos itens da nota que podem ser pagos com pontos: as diárias (custo básico, RN21).
     *
     * @param nota nota fiscal
     * @return valor das diárias elegíveis
     */
    private BigDecimal somaElegivel(NotaFiscal nota) {
        return daos.getNotaFiscalItemDAO().listarPorNotaFiscal(nota.getId()).stream()
                .filter(i -> i.getTipo() == TipoItemNotaFiscal.DIARIA && Boolean.TRUE.equals(i.getElegivelPontos()))
                .map(NotaFiscalItem::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * @param nota nota fiscal
     * @return soma dos pagamentos confirmados da nota
     */
    private BigDecimal somaPagamentosConfirmados(NotaFiscal nota) {
        return daos.getPagamentoDAO().listarPorNotaFiscal(nota.getId()).stream()
                .filter(p -> p.getStatus() == StatusPagamento.CONFIRMADO)
                .map(Pagamento::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * @param movimentos movimentos de pontos
     * @return {@code true} se algum é um resgate
     */
    private static boolean temResgate(List<MovimentoPontos> movimentos) {
        return movimentos.stream().anyMatch(m -> m.getTipo() == TipoMovimentoPontos.RESGATE);
    }

    /**
     * @param movimentos movimentos de pontos
     * @return total de pontos resgatados, em valor positivo
     */
    private static int pontosResgatados(List<MovimentoPontos> movimentos) {
        return movimentos.stream()
                .filter(m -> m.getTipo() == TipoMovimentoPontos.RESGATE)
                .mapToInt(m -> -m.getPontos())
                .sum();
    }

    /**
     * @param pontos     quantidade de pontos
     * @param valorPonto valor em reais de um ponto
     * @return valor em reais correspondente
     */
    private static BigDecimal emReais(int pontos, BigDecimal valorPonto) {
        return valorPonto.multiply(BigDecimal.valueOf(pontos)).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * @return valor em reais de um ponto no resgate
     */
    private BigDecimal valorPonto() {
        return parametros.decimal(Parametros.VALOR_RESGATE_PONTO);
    }

    /**
     * @param participacao conta de pontos
     * @return pontos restantes nos lotes ainda não vencidos
     */
    private int saldoValido(ClienteFidelidade participacao) {
        LocalDateTime agora = agora();
        return apurarLotes(daos.getMovimentoPontosDAO().listarPorClienteFidelidade(participacao.getId())).stream()
                .filter(lote -> !lote.vencidoEm(agora))
                .mapToInt(lote -> lote.restante)
                .sum();
    }

    /**
     * Reconstrói os lotes de pontos de uma conta e quanto resta em cada um (RN24).
     * <p>
     * Créditos formam lotes. Cada expiração consome lotes já vencidos na data em
     * que ocorreu; os demais débitos consomem lotes ainda válidos naquela data,
     * sempre do mais antigo para o mais novo.
     *
     * @param movimentos movimentos da conta
     * @return lotes com o saldo restante
     */
    private static List<Lote> apurarLotes(List<MovimentoPontos> movimentos) {
        List<MovimentoPontos> ordenados = new ArrayList<>(movimentos);
        ordenados.sort(Comparator.comparing(MovimentoPontos::getOcorridoEm)
                .thenComparing(MovimentoPontos::getId, Comparator.nullsLast(Comparator.naturalOrder())));
        List<Lote> lotes = new ArrayList<>();
        for (MovimentoPontos movimento : ordenados) {
            if (movimento.getPontos() > 0) {
                lotes.add(new Lote(movimento));
                continue;
            }
            int debito = -movimento.getPontos();
            boolean expiracao = movimento.getTipo() == TipoMovimentoPontos.EXPIRACAO;
            for (Lote lote : lotes) {
                if (debito == 0) {
                    break;
                }
                if (lote.restante == 0 || lote.vencidoEm(movimento.getOcorridoEm()) != expiracao) {
                    continue;
                }
                int abatido = Math.min(debito, lote.restante);
                lote.restante -= abatido;
                debito -= abatido;
            }
        }
        return lotes;
    }

    /**
     * Lote de pontos creditados e quanto dele ainda não foi consumido.
     */
    private static final class Lote {

        /** Data de validade do lote; nula para créditos sem validade. */
        private final LocalDateTime validadeEm;
        /** Pontos ainda não consumidos. */
        private int restante;

        /**
         * @param credito movimento que originou o lote
         */
        private Lote(MovimentoPontos credito) {
            this.validadeEm = credito.getValidadeEm();
            this.restante = credito.getPontos();
        }

        /**
         * @param instante momento de referência
         * @return {@code true} se o lote já estava vencido no instante
         */
        private boolean vencidoEm(LocalDateTime instante) {
            return validadeEm != null && !validadeEm.isAfter(instante);
        }
    }
}
