package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.data.factory.DAOFactory;
import br.cefet.vocealuga.model.dto.customer.Cliente;
import br.cefet.vocealuga.model.dto.enums.StatusClienteFidelidade;
import br.cefet.vocealuga.model.dto.enums.StatusLocacao;
import br.cefet.vocealuga.model.dto.enums.StatusNotaFiscal;
import br.cefet.vocealuga.model.dto.enums.StatusPagamento;
import br.cefet.vocealuga.model.dto.enums.StatusReserva;
import br.cefet.vocealuga.model.dto.enums.TipoItemNotaFiscal;
import br.cefet.vocealuga.model.dto.enums.TipoMovimentoPontos;
import br.cefet.vocealuga.model.dto.finance.ClienteFidelidade;
import br.cefet.vocealuga.model.dto.finance.MovimentoPontos;
import br.cefet.vocealuga.model.dto.finance.NotaFiscal;
import br.cefet.vocealuga.model.dto.finance.NotaFiscalItem;
import br.cefet.vocealuga.model.dto.finance.Pagamento;
import br.cefet.vocealuga.model.dto.finance.ProgramaFidelidade;
import br.cefet.vocealuga.model.dto.fleet.GrupoCarro;
import br.cefet.vocealuga.model.dto.operation.AnaliseEntradaFidelidade;
import br.cefet.vocealuga.model.dto.operation.ParticipanteFidelidade;
import br.cefet.vocealuga.model.dto.operation.RelatorioRotina;
import br.cefet.vocealuga.model.dto.rental.Locacao;
import br.cefet.vocealuga.model.dto.rental.Reserva;
import br.cefet.vocealuga.model.shared.Parametros;
import br.cefet.vocealuga.model.shared.RegraNegocioException;
import br.cefet.vocealuga.model.shared.Sessao;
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
 * Cada lote de pontos ganhos (movimento GANHO) vale até a sua data de validade.
 * Resgates consomem primeiro os lotes mais antigos ainda válidos e cada
 * expiração baixa o restante de um lote vencido; o saldo válido é a soma do que
 * resta nos lotes não vencidos.
 */
public class FidelidadeModel extends ModeloBase {

    /** Cálculos de tarifa, usados para converter o custo básico em pontos. */
    private final CalculoTarifaModel calculoTarifa;

    /**
     * Cria o Model com a fábrica de DAOs, o relógio, a sessão e os cálculos de tarifa informados.
     *
     * @param daos          fábrica de DAOs
     * @param relogio       relógio de referência
     * @param sessao        sessão do usuário autenticado
     * @param calculoTarifa {@link #calculoTarifa}
     */
    public FidelidadeModel(DAOFactory daos, Clock relogio, Sessao sessao, CalculoTarifaModel calculoTarifa) {
        super(daos, relogio, sessao);
        this.calculoTarifa = calculoTarifa;
    }

    /**
     * Analisa se o cliente atende ao critério de entrada no programa.
     *
     * @param clienteId cliente analisado
     * @return quantidade de locações pagas no último ano, quantidade exigida e se já participa
     */
    public AnaliseEntradaFidelidade analisarEntrada(Long clienteId) {
        exigir(clienteId, "o cliente");
        ProgramaFidelidade programa = this.programaAtivo();
        boolean participa = this.daos.getClienteFidelidadeDAO().buscarPorClienteEPrograma(clienteId, programa.getId()).isPresent();
        return new AnaliseEntradaFidelidade(clienteId, this.listarLocacoesPagasNoUltimoAno(clienteId).size(),
                programa.getLocacoesQualificacao(), participa);
    }

    /**
     * Registra o cliente no programa de fidelidade.
     * <p>
     * Exige pelo menos a quantidade de locações pagas nos últimos 12 meses definida
     * no programa. Ao entrar, o cliente recebe os pontos das locações pagas que o
     * qualificaram e que ainda não geraram pontos.
     *
     * @param clienteId cliente a registrar
     * @return participação criada, com situação ATIVO
     */
    public ClienteFidelidade inscrever(Long clienteId) {
        exigir(clienteId, "o cliente");
        Cliente cliente = this.daos.getClienteDAO().buscarPorId(clienteId)
                .orElseThrow(() -> new RegraNegocioException("Cliente não encontrado."));
        ProgramaFidelidade programa = this.programaAtivo();
        Optional<ClienteFidelidade> existente = this.daos.getClienteFidelidadeDAO().buscarPorClienteEPrograma(clienteId, programa.getId());
        if (existente.isPresent()) {
            throw new RegraNegocioException("O cliente já está registrado no programa de fidelidade (situação: "
                    + existente.get().getStatus() + ").");
        }
        List<Locacao> pagas = this.listarLocacoesPagasNoUltimoAno(clienteId);
        if (pagas.size() < programa.getLocacoesQualificacao()) {
            throw new RegraNegocioException("O cliente não atende ao critério de entrada: possui " + pagas.size()
                    + " locação(ões) paga(s) no último ano e são exigidas " + programa.getLocacoesQualificacao() + ".");
        }
        ClienteFidelidade participacao = new ClienteFidelidade();
        participacao.setClienteId(clienteId);
        participacao.setProgramaFidelidadeId(programa.getId());
        participacao.setQualificadoEm(this.agora());
        participacao.setStatus(StatusClienteFidelidade.ATIVO);
        this.emTransacao(() -> {
            this.daos.getClienteFidelidadeDAO().inserir(participacao);
            int pontos = 0;
            for (Locacao locacao : pagas) {
                if (!this.isGratuita(locacao) && !this.jaPontuou(locacao.getId())) {
                    pontos += this.gerarPontos(participacao, programa, locacao);
                }
            }
            this.auditar("ENTRADA_FIDELIDADE", "cliente_fidelidade", participacao.getId(),
                    cliente.getNome() + "; " + pagas.size() + " locações pagas; " + pontos + " pontos iniciais");
        });
        this.notificarObservadores();
        return participacao;
    }

    /**
     * Gera os pontos de uma locação paga, se for o caso.
     * <p>
     * Só há pontos quando o cliente principal participa do programa, a locação está
     * paga, não foi gratuita e ainda não gerou pontos. Os pontos valem pelo
     * número de anos configurado. Em qualquer outro caso nada é feito.
     *
     * @param locacaoId locação cujo pagamento foi concluído
     */
    public void registrarPontosDaLocacao(Long locacaoId) {
        if (locacaoId == null) {
            return;
        }
        Optional<Locacao> locacao = this.daos.getLocacaoDAO().buscarPorId(locacaoId);
        if (locacao.isEmpty()) {
            return;
        }
        Optional<ClienteFidelidade> participacao = this.clienteDaLocacao(locacao.get())
                .flatMap(clienteId -> this.daos.getClienteFidelidadeDAO().buscarAtivaPorCliente(clienteId));
        if (participacao.isEmpty() || !this.isPaga(locacao.get()) || this.isGratuita(locacao.get()) || this.jaPontuou(locacaoId)) {
            return;
        }
        ProgramaFidelidade programa = this.daos.getProgramaFidelidadeDAO().buscarPorId(participacao.get().getProgramaFidelidadeId())
                .orElseThrow(() -> new RegraNegocioException("Programa de fidelidade não encontrado."));
        int pontos = this.emTransacao(() -> {
            int gerados = this.gerarPontos(participacao.get(), programa, locacao.get());
            if (gerados > 0) {
                this.auditar("GANHO_PONTOS", "movimento_pontos", locacaoId, gerados + " pontos pela locação " + locacaoId);
            }
            return gerados;
        });
        if (pontos > 0) {
            this.notificarObservadores();
        }
    }

    /**
     * Verifica se o cliente participa do programa com situação ATIVO (usado na prioridade).
     *
     * @param clienteId cliente
     * @return {@code true} se o cliente participa do programa com situação ATIVO (usado na prioridade)
     */
    public boolean isFidelizado(Long clienteId) {
        return clienteId != null && this.daos.getClienteFidelidadeDAO().buscarAtivaPorCliente(clienteId).isPresent();
    }

    /**
     * Saldo de pontos válidos do cliente.
     *
     * @param clienteId cliente
     * @return pontos de lotes não vencidos e ainda não consumidos; zero se o cliente não participa
     */
    public int consultarSaldo(Long clienteId) {
        return this.daos.getClienteFidelidadeDAO().buscarAtivaPorCliente(clienteId)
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
        return this.daos.getClienteFidelidadeDAO().buscarAtivaPorCliente(clienteId)
                .map(participacao -> this.daos.getMovimentoPontosDAO().listarPorClienteFidelidade(participacao.getId()))
                .orElse(List.of());
    }

    /**
     * Lista participantes ativos do programa com o saldo de pontos válidos.
     *
     * @return participantes ativos do programa com o saldo de pontos válidos
     */
    public List<ParticipanteFidelidade> listarParticipantes() {
        List<ParticipanteFidelidade> participantes = new ArrayList<>();
        for (ClienteFidelidade participacao : this.daos.getClienteFidelidadeDAO().listarTodos()) {
            if (participacao.getStatus() != StatusClienteFidelidade.ATIVO) {
                continue;
            }
            this.daos.getClienteDAO().buscarPorId(participacao.getClienteId()).ifPresent(cliente ->
                    participantes.add(new ParticipanteFidelidade(participacao, cliente, this.saldoValido(participacao))));
        }
        participantes.sort(Comparator.comparing(p -> p.getCliente().getNome()));
        return participantes;
    }

    /**
     * Lista reservas pendentes ou confirmadas do cliente, candidatas a locação gratuita.
     *
     * @param clienteId cliente
     * @return reservas pendentes ou confirmadas do cliente, candidatas a locação gratuita
     */
    public List<Reserva> listarReservasParaResgate(Long clienteId) {
        return this.daos.getReservaDAO().listarPorCliente(clienteId).stream()
                .filter(r -> r.getStatus() == StatusReserva.PENDENTE || r.getStatus() == StatusReserva.CONFIRMADA)
                .toList();
    }

    /**
     * Lista locações do cliente já devolvidas, com nota emitida e ainda não encerradas.
     *
     * @param clienteId cliente
     * @return locações do cliente já devolvidas, com nota emitida e ainda não encerradas
     */
    public List<Locacao> listarLocacoesParaUsoDePontos(Long clienteId) {
        return this.daos.getLocacaoDAO().listarPorCliente(clienteId).stream()
                .filter(l -> this.clienteDaLocacao(l).map(clienteId::equals).orElse(false))
                .filter(this::aguardaPagamento)
                .toList();
    }

    /**
     * Reserva uma locação gratuita com pontos.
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
        Reserva reserva = this.daos.getReservaDAO().buscarPorId(reservaId)
                .orElseThrow(() -> new RegraNegocioException("Reserva não encontrada."));
        if (reserva.getStatus() != StatusReserva.PENDENTE && reserva.getStatus() != StatusReserva.CONFIRMADA) {
            throw new RegraNegocioException("Somente reservas pendentes ou confirmadas podem ser convertidas em locação gratuita.");
        }
        ClienteFidelidade participacao = this.exigirParticipacao(reserva.getClienteId());
        if (temResgate(this.daos.getMovimentoPontosDAO().listarPorReserva(reservaId))) {
            throw new RegraNegocioException("Esta reserva já foi convertida em locação gratuita.");
        }
        int saldo = this.saldoValido(participacao);
        if (saldo <= 0) {
            throw new RegraNegocioException("O cliente não possui pontos válidos.");
        }
        int antecedencia = this.parametros.inteiro(Parametros.ANTECEDENCIA_LOCACAO_GRATUITA_DIAS);
        if (reserva.getRetiradaPrevista().isBefore(reserva.getCriadaEm().plusDays(antecedencia))
                || !reserva.getRetiradaPrevista().isAfter(this.agora())) {
            throw new RegraNegocioException("A locação gratuita exige reserva feita com pelo menos " + antecedencia
                    + " dias de antecedência da retirada.");
        }
        GrupoCarro grupo = this.daos.getGrupoCarroDAO().buscarPorId(reserva.getGrupoCarroId())
                .orElseThrow(() -> new RegraNegocioException("Grupo de carro não encontrado."));
        BigDecimal custoBasico = this.calculoTarifa.calcularValorBasico(grupo, reserva.getRetiradaPrevista(), reserva.getDevolucaoPrevista());
        int necessarios = custoBasico.divide(this.valorPonto(), 0, RoundingMode.CEILING).intValueExact();
        if (saldo < necessarios) {
            throw new RegraNegocioException("Saldo insuficiente: a locação gratuita exige " + necessarios
                    + " pontos e o cliente possui " + saldo + ".");
        }
        this.emTransacao(() -> {
            this.gravarResgate(participacao, necessarios, null, reservaId);
            this.auditar("RESGATE_LOCACAO_GRATUITA", "reserva", reservaId,
                    necessarios + " pontos; custo básico " + custoBasico.toPlainString());
        });
        this.notificarObservadores();
        return necessarios;
    }

    /**
     * Usa pontos para pagar parte do custo básico de uma locação devolvida.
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
        Locacao locacao = this.daos.getLocacaoDAO().buscarPorId(locacaoId)
                .orElseThrow(() -> new RegraNegocioException("Locação não encontrada."));
        if (!this.aguardaPagamento(locacao)) {
            throw new RegraNegocioException("Pontos só podem ser usados em locação devolvida, com nota fiscal emitida e ainda não encerrada.");
        }
        Long clienteId = this.clienteDaLocacao(locacao)
                .orElseThrow(() -> new RegraNegocioException("Contrato da locação não encontrado."));
        ClienteFidelidade participacao = this.exigirParticipacao(clienteId);
        int saldo = this.saldoValido(participacao);
        if (saldo <= 0) {
            throw new RegraNegocioException("O cliente não possui pontos válidos.");
        }
        if (pontos > saldo) {
            throw new RegraNegocioException("Saldo insuficiente: o cliente possui " + saldo + " pontos válidos.");
        }
        NotaFiscal nota = this.daos.getNotaFiscalDAO().buscarPorLocacao(locacaoId).orElseThrow();
        BigDecimal jaCoberto = this.valorCobertoPorPontos(locacaoId);
        BigDecimal limite = this.somaElegivel(nota).subtract(jaCoberto)
                .min(nota.getValorTotal().subtract(this.somaPagamentosConfirmados(nota)).subtract(jaCoberto))
                .max(BigDecimal.ZERO);
        BigDecimal valor = this.valorPonto().multiply(BigDecimal.valueOf(pontos)).setScale(2, RoundingMode.HALF_UP);
        if (valor.compareTo(limite) > 0) {
            int maximo = limite.divide(this.valorPonto(), 0, RoundingMode.FLOOR).intValue();
            throw new RegraNegocioException("Os pontos só cobrem o custo básico (diárias) ainda não pago: "
                    + "é possível usar no máximo " + maximo + " pontos nesta locação.");
        }
        this.emTransacao(() -> {
            this.gravarResgate(participacao, pontos, locacaoId, null);
            this.auditar("USO_PONTOS_LOCACAO", "locacao", locacaoId, pontos + " pontos = " + valor.toPlainString());
        });
        this.notificarObservadores();
        return valor;
    }

    /**
     * Valor em reais da locação coberto por pontos.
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
        Optional<Locacao> locacao = this.daos.getLocacaoDAO().buscarPorId(locacaoId);
        if (locacao.isEmpty()) {
            return zero;
        }
        BigDecimal valorPonto = this.valorPonto();
        BigDecimal total = emReais(pontosResgatados(this.daos.getMovimentoPontosDAO().listarPorLocacao(locacaoId)), valorPonto);
        if (locacao.get().getReservaId() != null) {
            int pontosReserva = pontosResgatados(this.daos.getMovimentoPontosDAO().listarPorReserva(locacao.get().getReservaId()));
            if (pontosReserva > 0) {
                BigDecimal coberturaReserva = emReais(pontosReserva, valorPonto);
                Optional<NotaFiscal> nota = this.daos.getNotaFiscalDAO().buscarPorLocacao(locacaoId);
                if (nota.isPresent()) {
                    coberturaReserva = coberturaReserva.min(this.somaElegivel(nota.get()));
                }
                total = total.add(coberturaReserva);
            }
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Baixa os pontos vencidos.
     * <p>
     * Para cada lote ganho cuja validade passou e que ainda tem pontos não
     * consumidos, grava uma expiração com o restante.
     *
     * @return relatório com os pontos expirados por cliente
     */
    public RelatorioRotina expirarPontos() {
        RelatorioRotina relatorio = new RelatorioRotina("Expiração de pontos de fidelidade");
        LocalDateTime agora = this.agora();
        boolean alterou = false;
        for (ClienteFidelidade participacao : this.daos.getClienteFidelidadeDAO().listarTodos()) {
            List<Lote> vencidos = apurarLotes(this.daos.getMovimentoPontosDAO().listarPorClienteFidelidade(participacao.getId())).stream()
                    .filter(lote -> lote.restante > 0 && lote.vencidoEm(agora))
                    .toList();
            if (vencidos.isEmpty()) {
                continue;
            }
            int total = vencidos.stream().mapToInt(lote -> lote.restante).sum();
            this.emTransacao(() -> {
                for (Lote lote : vencidos) {
                    MovimentoPontos expiracao = new MovimentoPontos();
                    expiracao.setClienteFidelidadeId(participacao.getId());
                    expiracao.setTipo(TipoMovimentoPontos.EXPIRACAO);
                    expiracao.setPontos(-lote.restante);
                    expiracao.setOcorridoEm(agora);
                    this.daos.getMovimentoPontosDAO().inserir(expiracao);
                }
                this.auditar("EXPIRACAO_PONTOS", "cliente_fidelidade", participacao.getId(), total + " pontos expirados");
            });
            String nome = this.daos.getClienteDAO().buscarPorId(participacao.getClienteId())
                    .map(Cliente::getNome).orElse("Cliente " + participacao.getClienteId());
            relatorio.adicionar(nome + ": " + total + " ponto(s) expirado(s) em " + vencidos.size() + " lote(s).");
            alterou = true;
        }
        if (alterou) {
            this.notificarObservadores();
        }
        return relatorio;
    }

    /**
     * Obtém programa de fidelidade vigente.
     *
     * @return programa de fidelidade vigente
     */
    private ProgramaFidelidade programaAtivo() {
        return this.daos.getProgramaFidelidadeDAO().listarTodos().stream()
                .filter(p -> Boolean.TRUE.equals(p.getAtivo()))
                .findFirst()
                .orElseThrow(() -> new RegraNegocioException("Não há programa de fidelidade ativo."));
    }

    /**
     * Obtém participação ativa do cliente.
     *
     * @param clienteId cliente
     * @return participação ativa do cliente
     */
    private ClienteFidelidade exigirParticipacao(Long clienteId) {
        return this.daos.getClienteFidelidadeDAO().buscarAtivaPorCliente(clienteId)
                .orElseThrow(() -> new RegraNegocioException("O cliente não participa do programa de fidelidade."));
    }

    /**
     * Locações pagas em que o cliente foi o motorista principal, devolvidas nos últimos 12 meses.
     *
     * @param clienteId cliente
     * @return locações pagas no período
     */
    private List<Locacao> listarLocacoesPagasNoUltimoAno(Long clienteId) {
        LocalDateTime inicio = this.agora().minusMonths(12);
        return this.daos.getLocacaoDAO().listarPorCliente(clienteId).stream()
                .filter(l -> l.getDevolucaoReal() != null && !l.getDevolucaoReal().isBefore(inicio))
                .filter(l -> this.clienteDaLocacao(l).map(clienteId::equals).orElse(false))
                .filter(this::isPaga)
                .toList();
    }

    /**
     * Obtém cliente principal do contrato da locação, se houver contrato.
     *
     * @param locacao locação
     * @return cliente principal do contrato da locação, se houver contrato
     */
    private Optional<Long> clienteDaLocacao(Locacao locacao) {
        return this.daos.getContratoDAO().buscarPorLocacao(locacao.getId()).map(c -> c.getClientePrincipalId());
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
        Optional<NotaFiscal> nota = this.daos.getNotaFiscalDAO().buscarPorLocacao(locacao.getId());
        if (nota.isEmpty() || nota.get().getStatus() != StatusNotaFiscal.EMITIDA) {
            return false;
        }
        BigDecimal quitado = this.somaPagamentosConfirmados(nota.get()).add(this.valorCobertoPorPontos(locacao.getId()));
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
        return this.daos.getNotaFiscalDAO().buscarPorLocacao(locacao.getId())
                .map(n -> n.getStatus() == StatusNotaFiscal.EMITIDA)
                .orElse(false);
    }

    /**
     * Locação gratuita: veio de uma reserva paga com pontos.
     *
     * @param locacao locação
     * @return {@code true} se a reserva de origem tem resgate de pontos
     */
    private boolean isGratuita(Locacao locacao) {
        return locacao.getReservaId() != null
                && temResgate(this.daos.getMovimentoPontosDAO().listarPorReserva(locacao.getReservaId()));
    }

    /**
     * Verifica se a locação já gerou pontos.
     *
     * @param locacaoId locação
     * @return {@code true} se a locação já gerou pontos
     */
    private boolean jaPontuou(Long locacaoId) {
        return this.daos.getMovimentoPontosDAO().listarPorLocacao(locacaoId).stream()
                .anyMatch(m -> m.getTipo() == TipoMovimentoPontos.GANHO);
    }

    /**
     * Grava o lote de pontos ganhos com uma locação.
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
        NotaFiscal nota = this.daos.getNotaFiscalDAO().buscarPorLocacao(locacao.getId()).orElse(null);
        if (nota == null) {
            return 0;
        }
        BigDecimal elegivelPago = this.somaElegivel(nota).subtract(this.valorCobertoPorPontos(locacao.getId())).max(BigDecimal.ZERO);
        int pontos = elegivelPago.multiply(programa.getPontosPorReal()).setScale(0, RoundingMode.FLOOR).intValue();
        if (pontos <= 0) {
            return 0;
        }
        MovimentoPontos ganho = new MovimentoPontos();
        ganho.setClienteFidelidadeId(participacao.getId());
        ganho.setLocacaoId(locacao.getId());
        ganho.setTipo(TipoMovimentoPontos.GANHO);
        ganho.setPontos(pontos);
        ganho.setOcorridoEm(this.agora());
        ganho.setValidadeEm(this.agora().plusYears(this.parametros.inteiro(Parametros.VALIDADE_PONTOS_ANOS)));
        this.daos.getMovimentoPontosDAO().inserir(ganho);
        return pontos;
    }

    /**
     * Grava o movimento de resgate de pontos da conta.
     *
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
        resgate.setOcorridoEm(this.agora());
        this.daos.getMovimentoPontosDAO().inserir(resgate);
    }

    /**
     * Soma dos itens da nota que podem ser pagos com pontos: as diárias (custo básico).
     *
     * @param nota nota fiscal
     * @return valor das diárias elegíveis
     */
    private BigDecimal somaElegivel(NotaFiscal nota) {
        return this.daos.getNotaFiscalItemDAO().listarPorNotaFiscal(nota.getId()).stream()
                .filter(i -> i.getTipo() == TipoItemNotaFiscal.DIARIA && Boolean.TRUE.equals(i.getElegivelPontos()))
                .map(NotaFiscalItem::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Obtém soma dos pagamentos confirmados da nota.
     *
     * @param nota nota fiscal
     * @return soma dos pagamentos confirmados da nota
     */
    private BigDecimal somaPagamentosConfirmados(NotaFiscal nota) {
        return this.daos.getPagamentoDAO().listarPorNotaFiscal(nota.getId()).stream()
                .filter(p -> p.getStatus() == StatusPagamento.CONFIRMADO)
                .map(Pagamento::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Verifica se algum é um resgate.
     *
     * @param movimentos movimentos de pontos
     * @return {@code true} se algum é um resgate
     */
    private static boolean temResgate(List<MovimentoPontos> movimentos) {
        return movimentos.stream().anyMatch(m -> m.getTipo() == TipoMovimentoPontos.RESGATE);
    }

    /**
     * Obtém total de pontos resgatados, em valor positivo.
     *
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
     * Obtém valor em reais correspondente.
     *
     * @param pontos     quantidade de pontos
     * @param valorPonto valor em reais de um ponto
     * @return valor em reais correspondente
     */
    private static BigDecimal emReais(int pontos, BigDecimal valorPonto) {
        return valorPonto.multiply(BigDecimal.valueOf(pontos)).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Obtém valor em reais de um ponto no resgate.
     *
     * @return valor em reais de um ponto no resgate
     */
    private BigDecimal valorPonto() {
        return this.parametros.decimal(Parametros.VALOR_RESGATE_PONTO);
    }

    /**
     * Obtém pontos restantes nos lotes ainda não vencidos.
     *
     * @param participacao conta de pontos
     * @return pontos restantes nos lotes ainda não vencidos
     */
    private int saldoValido(ClienteFidelidade participacao) {
        LocalDateTime agora = this.agora();
        return apurarLotes(this.daos.getMovimentoPontosDAO().listarPorClienteFidelidade(participacao.getId())).stream()
                .filter(lote -> !lote.vencidoEm(agora))
                .mapToInt(lote -> lote.restante)
                .sum();
    }

    /**
     * Reconstrói os lotes de pontos de uma conta e quanto resta em cada um.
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
         * Cria o lote a partir do movimento de crédito informado.
         *
         * @param credito movimento que originou o lote
         */
        private Lote(MovimentoPontos credito) {
            this.validadeEm = credito.getValidadeEm();
            this.restante = credito.getPontos();
        }

        /**
         * Verifica se o lote já estava vencido no instante.
         *
         * @param instante momento de referência
         * @return {@code true} se o lote já estava vencido no instante
         */
        private boolean vencidoEm(LocalDateTime instante) {
            return this.validadeEm != null && !this.validadeEm.isAfter(instante);
        }
    }
}
