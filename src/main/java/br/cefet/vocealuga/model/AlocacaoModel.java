package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.data.factory.DAOFactory;
import br.cefet.vocealuga.model.dto.enums.OrigemCarro;
import br.cefet.vocealuga.model.dto.enums.StatusAlocacao;
import br.cefet.vocealuga.model.dto.enums.StatusCarro;
import br.cefet.vocealuga.model.dto.enums.StatusLocacao;
import br.cefet.vocealuga.model.dto.enums.StatusReserva;
import br.cefet.vocealuga.model.dto.enums.TipoAlocacao;
import br.cefet.vocealuga.model.dto.fleet.Carro;
import br.cefet.vocealuga.model.dto.fleet.GrupoCarro;
import br.cefet.vocealuga.model.dto.fleet.LocacaoCarroConcorrente;
import br.cefet.vocealuga.model.dto.fleet.LocadoraExterna;
import br.cefet.vocealuga.model.dto.fleet.Manutencao;
import br.cefet.vocealuga.model.dto.fleet.ModeloCarro;
import br.cefet.vocealuga.model.dto.operation.RelatorioRotina;
import br.cefet.vocealuga.model.dto.rental.AlocacaoReserva;
import br.cefet.vocealuga.model.dto.rental.Locacao;
import br.cefet.vocealuga.model.dto.rental.Reserva;
import br.cefet.vocealuga.model.shared.Parametros;
import br.cefet.vocealuga.model.shared.RegraNegocioException;
import br.cefet.vocealuga.model.shared.Sessao;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Alocação diária de carros para as reservas confirmadas e as decisões do gerente
 * quando não há carro (regras extremas).
 */
public class AlocacaoModel extends ModeloBase {

    /** Horas entre a devolução prevista e o novo início de uma revisão adiada. */
    private static final long FOLGA_REVISAO_ADIADA_HORAS = 1;

    /** Formato do dia usado no relatório. */
    private static final DateTimeFormatter FORMATO_DIA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    /** Formato de data e hora usado no relatório e na auditoria. */
    private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /**
     * Cria o Model com a fábrica de DAOs, o relógio e a sessão informados.
     *
     * @param daos    fábrica de DAOs
     * @param relogio relógio de referência
     * @param sessao  sessão do usuário autenticado
     */
    public AlocacaoModel(DAOFactory daos, Clock relogio, Sessao sessao) {
        super(daos, relogio, sessao);
    }

    /**
     * Executa a rotina de fim de dia que aloca carros às reservas confirmadas com
     * retirada na data informada.
     * <p>
     * Clientes do programa de fidelidade têm prioridade; em seguida vale
     * o horário de retirada. Para cada reserva são tentadas, nesta ordem: carro do
     * modelo ou grupo solicitado fora da parcela de locação imediata,
     * upgrade gratuito, carro da parcela de locação imediata, upgrade em
     * cascata, downgrade e carro com revisão adiável dentro da tolerância. Sem
     * nenhuma opção, a reserva continua confirmada e sem carro. Se houver carro livre
     * em outra filial, o relatório apenas sugere a transferência, que o gerente da
     * filial proprietária deve aprovar; do contrário, aguarda a decisão do
     * gerente. Cada reserva é tratada em sua própria transação.
     *
     * @param dataRetirada dia das retiradas a atender
     * @return relatório com uma linha por reserva
     */
    public RelatorioRotina executarAlocacao(LocalDate dataRetirada) {
        exigir(dataRetirada, "a data de retirada");
        RelatorioRotina relatorio = new RelatorioRotina("Alocação diária de carros - retiradas de " + dataRetirada.format(FORMATO_DIA));
        List<GrupoCarro> grupos = this.daos.getGrupoCarroDAO().listarPorOrdemUpgrade();
        int alocadas = 0;
        for (Reserva reserva : this.ordenarPorPrioridade(this.listarReservasSemCarro(dataRetirada))) {
            try {
                Alocacao resultado = this.emTransacao(() -> this.alocar(reserva, grupos));
                relatorio.adicionar(resultado.linha());
                if (resultado.alocada()) {
                    alocadas++;
                }
            } catch (RuntimeException e) {
                relatorio.adicionar("Reserva #" + reserva.getId() + ": não foi possível alocar (" + e.getMessage() + ").");
            }
        }
        this.auditar("ALOCACAO_DIARIA", "reserva", null,
                "Retiradas de " + dataRetirada.format(FORMATO_DIA) + ": " + alocadas + " reserva(s) alocada(s)");
        this.notificarObservadores();
        return relatorio;
    }

    /**
     * Adia a retirada de uma reserva confirmada que ficou sem carro, decisão extrema
     * do gerente. O horário anterior fica registrado na auditoria.
     *
     * @param reservaId    reserva sem carro
     * @param novaRetirada novo horário de retirada, posterior ao atual e anterior à devolução prevista
     */
    public void adiarRetirada(Long reservaId, LocalDateTime novaRetirada) {
        this.exigirGerente("adiar a retirada de uma reserva");
        Reserva reserva = this.buscarReservaSemCarro(reservaId);
        exigir(novaRetirada, "o novo horário de retirada");
        LocalDateTime anterior = reserva.getRetiradaPrevista();
        if (!novaRetirada.isAfter(anterior)) {
            throw new RegraNegocioException("O novo horário de retirada deve ser posterior ao atual ("
                    + anterior.format(FORMATO_DATA_HORA) + ").");
        }
        if (!novaRetirada.isBefore(reserva.getDevolucaoPrevista())) {
            throw new RegraNegocioException("O novo horário de retirada deve ser anterior à devolução prevista ("
                    + reserva.getDevolucaoPrevista().format(FORMATO_DATA_HORA) + ").");
        }
        reserva.setRetiradaPrevista(novaRetirada);
        this.emTransacao(() -> {
            this.daos.getReservaDAO().atualizar(reserva);
            this.auditar("ADIAMENTO_RETIRADA", "reserva", reserva.getId(),
                    "Retirada anterior: " + anterior.format(FORMATO_DATA_HORA) + "; nova: " + novaRetirada.format(FORMATO_DATA_HORA));
        });
        this.notificarObservadores();
    }

    /**
     * Atende uma reserva confirmada sem carro com um carro alugado de concorrente,
     * decisão extrema do gerente.
     * <p>
     * Cadastra o carro do concorrente, cria a locação programada ligada à reserva e
     * registra a contratação. O modelo deve ser do grupo reservado ou superior.
     *
     * @param reservaId         reserva sem carro
     * @param locadoraExternaId concorrente que fornece o carro
     * @param modeloCarroId     modelo do carro obtido
     * @param placa             placa do carro, obrigatória e única
     * @param valor             custo contratado, opcional
     */
    public void atenderComConcorrente(Long reservaId, Long locadoraExternaId, Long modeloCarroId, String placa, BigDecimal valor) {
        this.exigirGerente("autorizar o aluguel de carro de concorrente");
        Reserva reserva = this.buscarReservaSemCarro(reservaId);
        LocadoraExterna locadora = this.daos.getLocadoraExternaDAO().buscarPorId(exigir(locadoraExternaId, "a locadora concorrente"))
                .orElseThrow(() -> new RegraNegocioException("Locadora concorrente não encontrada."));
        ModeloCarro modelo = this.daos.getModeloCarroDAO().buscarPorId(exigir(modeloCarroId, "o modelo do carro"))
                .orElseThrow(() -> new RegraNegocioException("Modelo não encontrado."));
        if (this.ordemDoGrupo(modelo.getGrupoCarroId()) < this.ordemDoGrupo(reserva.getGrupoCarroId())) {
            throw new RegraNegocioException("O carro do concorrente deve ser do grupo reservado ou de grupo superior.");
        }
        String placaInformada = exigirTexto(placa, "a placa do carro").toUpperCase();
        if (this.daos.getCarroDAO().buscarPorPlaca(placaInformada).isPresent()) {
            throw new RegraNegocioException("Já existe carro cadastrado com a placa " + placaInformada + ".");
        }
        if (valor != null && valor.signum() < 0) {
            throw new RegraNegocioException("O valor contratado não pode ser negativo.");
        }
        Carro carro = new Carro();
        carro.setModeloCarroId(modelo.getId());
        carro.setPlaca(placaInformada);
        carro.setOrigem(OrigemCarro.CONCORRENTE);
        carro.setFilialPresencaId(reserva.getFilialRetiradaId());
        carro.setQuilometragemAtual(0);
        carro.setStatus(StatusCarro.RESERVADO);
        this.emTransacao(() -> {
            this.daos.getCarroDAO().inserir(carro);
            Locacao locacao = new Locacao();
            locacao.setReservaId(reserva.getId());
            locacao.setCarroId(carro.getId());
            locacao.setFilialRetiradaId(reserva.getFilialRetiradaId());
            locacao.setFilialDevolucaoPrevistaId(reserva.getFilialDevolucaoPrevistaId());
            locacao.setRetiradaPrevista(reserva.getRetiradaPrevista());
            locacao.setDevolucaoPrevista(reserva.getDevolucaoPrevista());
            locacao.setStatus(StatusLocacao.PROGRAMADA);
            this.daos.getLocacaoDAO().inserir(locacao);
            LocacaoCarroConcorrente contratacao = new LocacaoCarroConcorrente();
            contratacao.setLocacaoId(locacao.getId());
            contratacao.setCarroId(carro.getId());
            contratacao.setLocadoraExternaId(locadora.getId());
            contratacao.setGerenteId(this.sessao.getUsuarioId());
            contratacao.setContratadaEm(this.agora());
            contratacao.setValor(valor == null ? null : valor.setScale(2, RoundingMode.HALF_UP));
            this.daos.getLocacaoCarroConcorrenteDAO().inserir(contratacao);
            this.registrarAlocacao(reserva, carro, TipoAlocacao.EXCECAO);
            this.auditar("ATENDIMENTO_CONCORRENTE", "locacao_carro_concorrente", contratacao.getId(),
                    "Reserva #" + reserva.getId() + " atendida com " + placaInformada + " de " + locadora.getNome());
        });
        this.notificarObservadores();
    }

    /**
     * Lista reservas confirmadas, ainda sem carro, com retirada no dia.
     *
     * @param dataRetirada dia da retirada
     * @return reservas confirmadas, ainda sem carro, com retirada no dia
     */
    public List<Reserva> listarReservasSemCarro(LocalDate dataRetirada) {
        exigir(dataRetirada, "a data de retirada");
        return this.daos.getReservaDAO().listarPorStatus(StatusReserva.CONFIRMADA).stream()
                .filter(r -> r.getRetiradaPrevista() != null && r.getRetiradaPrevista().toLocalDate().equals(dataRetirada))
                .toList();
    }

    /**
     * Lista locadoras concorrentes cadastradas, para o atendimento por carro externo.
     *
     * @return locadoras concorrentes cadastradas, para o atendimento por carro externo
     */
    public List<LocadoraExterna> listarLocadorasExternas() {
        return this.daos.getLocadoraExternaDAO().listarTodos();
    }

    /**
     * Lista modelos do grupo reservado ou de grupos superiores, aceitos para carro de concorrente.
     *
     * @param reservaId reserva sem carro
     * @return modelos do grupo reservado ou de grupos superiores, aceitos para carro de concorrente
     */
    public List<ModeloCarro> listarModelosAceitosParaConcorrente(Long reservaId) {
        Reserva reserva = this.buscarReservaSemCarro(reservaId);
        int ordemReservada = this.ordemDoGrupo(reserva.getGrupoCarroId());
        return this.daos.getModeloCarroDAO().listarTodos().stream()
                .filter(m -> this.ordemDoGrupo(m.getGrupoCarroId()) >= ordemReservada)
                .toList();
    }

    /**
     * Resultado da tentativa de alocar uma reserva.
     *
     * @param alocada {@code true} se um carro foi associado à reserva
     * @param linha   texto para o relatório da rotina
     */
    private record Alocacao(boolean alocada, String linha) {
    }

    /**
     * Ordena as reservas dando prioridade aos clientes fidelizados ativos
     * e, depois, ao horário de retirada.
     *
     * @param reservas reservas a ordenar
     * @return reservas na ordem de atendimento
     */
    private List<Reserva> ordenarPorPrioridade(List<Reserva> reservas) {
        Map<Long, Boolean> fidelizado = new HashMap<>();
        for (Reserva reserva : reservas) {
            fidelizado.computeIfAbsent(reserva.getClienteId(),
                    id -> this.daos.getClienteFidelidadeDAO().buscarAtivaPorCliente(id).isPresent());
        }
        return reservas.stream()
                .sorted(Comparator.comparing((Reserva r) -> !fidelizado.get(r.getClienteId()))
                        .thenComparing(Reserva::getRetiradaPrevista)
                        .thenComparing(Reserva::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    /**
     * Tenta alocar um carro à reserva.
     *
     * @param reserva reserva confirmada
     * @param grupos  grupos pela ordem de upgrade
     * @return resultado da tentativa
     */
    private Alocacao alocar(Reserva reserva, List<GrupoCarro> grupos) {
        GrupoCarro grupo = grupos.stream().filter(g -> g.getId().equals(reserva.getGrupoCarroId())).findFirst()
                .orElseThrow(() -> new RegraNegocioException("Grupo da reserva não encontrado."));
        String rotulo = "Reserva #" + reserva.getId() + " (grupo " + grupo.getCodigo() + ")";

        Carro carro = this.carroForaDaParcelaImediata(reserva, grupo.getId(), reserva.getModeloCarroId());
        if (carro != null) {
            this.registrarAlocacao(reserva, carro, TipoAlocacao.NORMAL);
            return new Alocacao(true, rotulo + ": carro " + carro + " alocado.");
        }
        for (GrupoCarro superior : superiores(grupos, grupo)) {
            carro = this.carroForaDaParcelaImediata(reserva, superior.getId(), null);
            if (carro != null) {
                this.registrarAlocacao(reserva, carro, TipoAlocacao.UPGRADE);
                return new Alocacao(true, rotulo + ": upgrade gratuito para o grupo " + superior.getCodigo()
                        + " com o carro " + carro + ".");
            }
        }
        List<Carro> livresDoGrupo = this.listarLivres(reserva, reserva.getFilialRetiradaId(), grupo.getId());
        if (!livresDoGrupo.isEmpty()) {
            carro = escolher(livresDoGrupo, reserva.getModeloCarroId());
            this.registrarAlocacao(reserva, carro, TipoAlocacao.EXCECAO);
            return new Alocacao(true, rotulo + ": carro " + carro + " retirado da parcela reservada para locação imediata.");
        }
        String cascata = this.tentarUpgradeEmCascata(reserva, grupo, grupos);
        if (cascata != null) {
            return new Alocacao(true, rotulo + ": " + cascata);
        }
        for (GrupoCarro inferior : inferiores(grupos, grupo)) {
            carro = this.carroForaDaParcelaImediata(reserva, inferior.getId(), null);
            if (carro != null) {
                this.registrarAlocacao(reserva, carro, TipoAlocacao.DOWNGRADE);
                return new Alocacao(true, rotulo + ": downgrade para o grupo " + inferior.getCodigo()
                        + " com o carro " + carro + " (tarifa do grupo inferior).");
            }
        }
        String revisao = this.tentarCarroComRevisaoAdiavel(reserva, grupo);
        if (revisao != null) {
            return new Alocacao(true, rotulo + ": " + revisao);
        }
        String outraFilial = this.sugerirCarroDeOutraFilial(reserva, grupo);
        if (outraFilial != null) {
            return new Alocacao(false, rotulo + ": sem carro na filial de retirada; " + outraFilial
                    + " Se não houver transferência, o gerente pode adiar a retirada ou alugar carro de concorrente.");
        }
        return new Alocacao(false, rotulo + ": sem carro disponível. Exige decisão do gerente:"
                + " adiar a retirada ou alugar carro de concorrente.");
    }

    /**
     * Escolhe um carro livre do grupo na filial de retirada sem consumir a parcela
     * reservada para locação imediata.
     *
     * @param reserva  reserva a atender
     * @param grupoId  grupo procurado
     * @param modeloId modelo preferido, opcional
     * @return carro de menor quilometragem, ou nulo se só restar a parcela de locação imediata
     */
    private Carro carroForaDaParcelaImediata(Reserva reserva, Long grupoId, Long modeloId) {
        List<Carro> livres = this.listarLivres(reserva, reserva.getFilialRetiradaId(), grupoId);
        if (livres.size() <= this.parcelaLocacaoImediata(reserva.getFilialRetiradaId(), grupoId, livres.size())) {
            return null;
        }
        return escolher(livres, modeloId);
    }

    /**
     * Calcula quantos carros do grupo ficam guardados para locação imediata:
     * o percentual parametrizado da cota, arredondado para cima, limitado aos livres.
     *
     * @param filialId filial
     * @param grupoId  grupo
     * @param livres   quantidade de carros livres do grupo
     * @return tamanho da parcela reservada para locação imediata
     */
    private int parcelaLocacaoImediata(Long filialId, Long grupoId, int livres) {
        int cota = this.daos.getFilialGrupoCotaDAO().buscar(filialId, grupoId)
                .map(c -> c.getCota() == null ? 0 : c.getCota())
                .orElse(0);
        BigDecimal percentual = this.parametros.decimal(Parametros.PERCENTUAL_RESERVA_IMEDIATA);
        int parcela = BigDecimal.valueOf(cota).multiply(percentual)
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.CEILING).intValue();
        return Math.min(parcela, livres);
    }

    /**
     * Upgrade em cascata: procura outra reserva alocada na mesma filial, com
     * período sobreposto e carro de grupo superior ao da reserva atual, que possa
     * subir para um carro livre de grupo ainda mais alto; o carro liberado vai para
     * a reserva atual.
     *
     * @param reserva reserva sem carro
     * @param grupo   grupo da reserva
     * @param grupos  grupos pela ordem de upgrade
     * @return descrição do que foi feito, ou nulo se não foi possível
     */
    private String tentarUpgradeEmCascata(Reserva reserva, GrupoCarro grupo, List<GrupoCarro> grupos) {
        for (Reserva outra : this.daos.getReservaDAO().listarPorStatus(StatusReserva.ALOCADA)) {
            if (Objects.equals(outra.getId(), reserva.getId())
                    || !Objects.equals(outra.getFilialRetiradaId(), reserva.getFilialRetiradaId())
                    || !outra.getRetiradaPrevista().isBefore(reserva.getDevolucaoPrevista())
                    || !outra.getDevolucaoPrevista().isAfter(reserva.getRetiradaPrevista())) {
                continue;
            }
            AlocacaoReserva alocacaoOutra = this.daos.getAlocacaoReservaDAO().buscarAtivaPorReserva(outra.getId()).orElse(null);
            if (alocacaoOutra == null) {
                continue;
            }
            Carro intermediario = this.daos.getCarroDAO().buscarPorId(alocacaoOutra.getCarroId()).orElse(null);
            if (intermediario == null) {
                continue;
            }
            GrupoCarro grupoIntermediario = this.grupoDoCarro(intermediario, grupos);
            if (grupoIntermediario == null || grupoIntermediario.getOrdemUpgrade() <= grupo.getOrdemUpgrade()
                    || !this.daos.getCarroDAO().estaLivreIgnorandoReserva(intermediario.getId(), outra.getId(),
                            reserva.getRetiradaPrevista(), reserva.getDevolucaoPrevista())) {
                continue;
            }
            for (GrupoCarro maisAlto : superiores(grupos, grupoIntermediario)) {
                Carro novo = this.carroForaDaParcelaImediata(outra, maisAlto.getId(), null);
                if (novo != null) {
                    alocacaoOutra.setStatus(StatusAlocacao.SUBSTITUIDA);
                    this.daos.getAlocacaoReservaDAO().atualizar(alocacaoOutra);
                    this.registrarAlocacao(outra, novo, TipoAlocacao.UPGRADE);
                    this.registrarAlocacao(reserva, intermediario, TipoAlocacao.UPGRADE);
                    return "upgrade em cascata: reserva #" + outra.getId() + " passou para o carro " + novo
                            + " (grupo " + maisAlto.getCodigo() + ") e o carro " + intermediario
                            + " (grupo " + grupoIntermediario.getCodigo() + ") foi alocado.";
                }
            }
        }
        return null;
    }

    /**
     * Procura carro livre do grupo em outra filial, com tempo para prepará-lo e
     * transportá-lo. Não transfere nada: a transferência depende da aprovação do
     * gerente da filial proprietária, que a faz pelo fluxo de solicitação de carros.
     * A reserva continua sem carro e é alocada normalmente na rodada seguinte,
     * depois que o carro chegar à filial de retirada.
     *
     * @param reserva reserva sem carro
     * @param grupo   grupo da reserva
     * @return sugestão para o relatório, ou nulo se não há carro em outra filial ou falta tempo
     */
    private String sugerirCarroDeOutraFilial(Reserva reserva, GrupoCarro grupo) {
        int horasPreparo = this.parametros.inteiro(Parametros.HORAS_PREPARO_TRANSFERENCIA);
        if (this.agora().plusHours(horasPreparo).isAfter(reserva.getRetiradaPrevista())) {
            return null;
        }
        List<Carro> deOutras = this.listarLivres(reserva, null, grupo.getId()).stream()
                .filter(c -> !Objects.equals(c.getFilialPresencaId(), reserva.getFilialRetiradaId()))
                .toList();
        if (deOutras.isEmpty()) {
            return null;
        }
        Carro carro = escolher(deOutras, reserva.getModeloCarroId());
        return "há o carro " + carro + " livre na filial #" + carro.getFilialPresencaId()
                + ". Solicite a transferência; o gerente dessa filial deve aprová-la.";
    }

    /**
     * Usa carro do grupo cujo único impedimento é uma revisão agendada, desde que o
     * uso até a devolução fique dentro da tolerância de atraso da revisão.
     * A revisão é adiada para depois da devolução prevista, mantendo a duração.
     *
     * @param reserva reserva sem carro
     * @param grupo   grupo da reserva
     * @return descrição do que foi feito, ou nulo se não foi possível
     */
    private String tentarCarroComRevisaoAdiavel(Reserva reserva, GrupoCarro grupo) {
        List<Carro> candidatos = this.daos.getCarroDAO().listarImpedidosSomentePorRevisaoAgendada(reserva.getFilialRetiradaId(),
                grupo.getId(), reserva.getRetiradaPrevista(), reserva.getDevolucaoPrevista());
        for (Carro carro : candidatos) {
            List<Manutencao> revisoes = this.daos.getManutencaoDAO().listarRevisoesAgendadasDoCarroNoPeriodo(carro.getId(),
                    reserva.getRetiradaPrevista(), reserva.getDevolucaoPrevista());
            if (revisoes.isEmpty() || !this.revisaoPodeSerAdiada(carro, reserva.getDevolucaoPrevista())) {
                continue;
            }
            LocalDateTime novoInicio = reserva.getDevolucaoPrevista().plusHours(FOLGA_REVISAO_ADIADA_HORAS);
            for (Manutencao revisao : revisoes) {
                Duration duracao = Duration.between(revisao.getInicioPrevisto(), revisao.getFimPrevisto());
                LocalDateTime inicioAnterior = revisao.getInicioPrevisto();
                revisao.setInicioPrevisto(novoInicio);
                revisao.setFimPrevisto(novoInicio.plus(duracao));
                this.daos.getManutencaoDAO().atualizar(revisao);
                this.auditar("ADIAMENTO_REVISAO", "manutencao", revisao.getId(),
                        "Início anterior: " + inicioAnterior.format(FORMATO_DATA_HORA) + "; novo: " + novoInicio.format(FORMATO_DATA_HORA));
            }
            this.registrarAlocacao(reserva, carro, TipoAlocacao.EXCECAO);
            return "carro " + carro + " alocado com a revisão adiada para " + novoInicio.format(FORMATO_DATA_HORA) + ".";
        }
        return null;
    }

    /**
     * Verifica se o carro pode rodar até a devolução sem ultrapassar o intervalo de
     * revisão acrescido da tolerância, em quilometragem e em tempo, contados
     * da última revisão concluída. A quilometragem na devolução é aproximada pela atual.
     *
     * @param carro     carro candidato
     * @param devolucao devolução prevista da reserva
     * @return {@code true} se o uso fica dentro da tolerância
     */
    private boolean revisaoPodeSerAdiada(Carro carro, LocalDateTime devolucao) {
        BigDecimal fator = BigDecimal.ONE.add(this.parametros.decimal(Parametros.TOLERANCIA_ATRASO_REVISAO_PERCENTUAL)
                .divide(BigDecimal.valueOf(100)));
        BigDecimal limiteKm = BigDecimal.valueOf(this.parametros.inteiro(Parametros.REVISAO_INTERVALO_KM)).multiply(fator);
        Manutencao ultima = this.daos.getManutencaoDAO().buscarUltimaRevisaoConcluida(carro.getId()).orElse(null);
        int kmBase = 0;
        if (ultima != null) {
            kmBase = ultima.getKmExecucao() != null ? ultima.getKmExecucao()
                    : ultima.getKmProgramado() != null ? ultima.getKmProgramado() : 0;
        }
        int kmAtual = carro.getQuilometragemAtual() == null ? 0 : carro.getQuilometragemAtual();
        if (BigDecimal.valueOf(kmAtual - kmBase).compareTo(limiteKm) > 0) {
            return false;
        }
        if (ultima == null) {
            return true;
        }
        LocalDateTime base = ultima.getFimReal() != null ? ultima.getFimReal() : ultima.getFimPrevisto();
        long minutosIntervalo = ChronoUnit.MINUTES.between(base, base.plusMonths(this.parametros.inteiro(Parametros.REVISAO_INTERVALO_MESES)));
        long minutosTolerados = BigDecimal.valueOf(minutosIntervalo).multiply(fator).setScale(0, RoundingMode.FLOOR).longValue();
        return !devolucao.isAfter(base.plusMinutes(minutosTolerados));
    }

    /**
     * Grava a alocação ativa, marca a reserva como alocada e o carro como reservado.
     *
     * @param reserva reserva atendida
     * @param carro   carro escolhido
     * @param tipo    forma de atendimento
     */
    private void registrarAlocacao(Reserva reserva, Carro carro, TipoAlocacao tipo) {
        AlocacaoReserva alocacao = new AlocacaoReserva();
        alocacao.setReservaId(reserva.getId());
        alocacao.setCarroId(carro.getId());
        alocacao.setFuncionarioId(this.sessao.getUsuarioId());
        alocacao.setTipo(tipo);
        alocacao.setStatus(StatusAlocacao.ATIVA);
        alocacao.setAlocadaEm(this.agora());
        this.daos.getAlocacaoReservaDAO().inserir(alocacao);
        reserva.setStatus(StatusReserva.ALOCADA);
        this.daos.getReservaDAO().atualizar(reserva);
        carro.setStatus(StatusCarro.RESERVADO);
        this.daos.getCarroDAO().atualizar(carro);
        this.auditar("ALOCACAO_RESERVA", "alocacao_reserva", alocacao.getId(),
                "Reserva #" + reserva.getId() + ", carro " + carro + ", tipo " + tipo.name());
    }

    /**
     * Lista carros livres no período da reserva, por menor quilometragem.
     *
     * @param reserva  reserva cujo período é consultado
     * @param filialId filial de presença; nulo consulta todas
     * @param grupoId  grupo procurado
     * @return carros livres no período da reserva, por menor quilometragem
     */
    private List<Carro> listarLivres(Reserva reserva, Long filialId, Long grupoId) {
        return this.daos.getCarroDAO().listarLivres(filialId, grupoId, reserva.getRetiradaPrevista(), reserva.getDevolucaoPrevista());
    }

    /**
     * Obtém o primeiro carro do modelo preferido, ou o primeiro da lista.
     *
     * @param livres   carros livres, por menor quilometragem
     * @param modeloId modelo preferido, opcional
     * @return o primeiro carro do modelo preferido, ou o primeiro da lista
     */
    private static Carro escolher(List<Carro> livres, Long modeloId) {
        if (modeloId != null) {
            for (Carro carro : livres) {
                if (modeloId.equals(carro.getModeloCarroId())) {
                    return carro;
                }
            }
        }
        return livres.get(0);
    }

    /**
     * Obtém grupos superiores, do mais próximo ao mais alto.
     *
     * @param grupos grupos pela ordem de upgrade
     * @param grupo  grupo de referência
     * @return grupos superiores, do mais próximo ao mais alto
     */
    private static List<GrupoCarro> superiores(List<GrupoCarro> grupos, GrupoCarro grupo) {
        return grupos.stream()
                .filter(g -> g.getOrdemUpgrade() > grupo.getOrdemUpgrade())
                .sorted(Comparator.comparing(GrupoCarro::getOrdemUpgrade))
                .toList();
    }

    /**
     * Obtém grupos inferiores, do mais próximo ao mais baixo.
     *
     * @param grupos grupos pela ordem de upgrade
     * @param grupo  grupo de referência
     * @return grupos inferiores, do mais próximo ao mais baixo
     */
    private static List<GrupoCarro> inferiores(List<GrupoCarro> grupos, GrupoCarro grupo) {
        return grupos.stream()
                .filter(g -> g.getOrdemUpgrade() < grupo.getOrdemUpgrade())
                .sorted(Comparator.comparing(GrupoCarro::getOrdemUpgrade).reversed())
                .toList();
    }

    /**
     * Obtém grupo do modelo do carro, ou nulo se não encontrado.
     *
     * @param carro  carro
     * @param grupos grupos cadastrados
     * @return grupo do modelo do carro, ou nulo se não encontrado
     */
    private GrupoCarro grupoDoCarro(Carro carro, List<GrupoCarro> grupos) {
        Long grupoId = this.daos.getModeloCarroDAO().buscarPorId(carro.getModeloCarroId())
                .map(ModeloCarro::getGrupoCarroId).orElse(null);
        return grupos.stream().filter(g -> g.getId().equals(grupoId)).findFirst().orElse(null);
    }

    /**
     * Obtém posição do grupo na ordem de upgrade.
     *
     * @param grupoId grupo
     * @return posição do grupo na ordem de upgrade
     */
    private int ordemDoGrupo(Long grupoId) {
        return this.daos.getGrupoCarroDAO().buscarPorId(grupoId)
                .map(GrupoCarro::getOrdemUpgrade)
                .orElseThrow(() -> new RegraNegocioException("Grupo de carros não encontrado."));
    }

    /**
     * Busca a reserva, se estiver confirmada e sem carro.
     *
     * @param reservaId reserva
     * @return a reserva, se estiver confirmada e sem carro
     */
    private Reserva buscarReservaSemCarro(Long reservaId) {
        Reserva reserva = this.daos.getReservaDAO().buscarPorId(exigir(reservaId, "a reserva"))
                .orElseThrow(() -> new RegraNegocioException("Reserva não encontrada."));
        if (reserva.getStatus() != StatusReserva.CONFIRMADA) {
            throw new RegraNegocioException("A operação só se aplica a reserva confirmada ainda sem carro. Situação atual: "
                    + reserva.getStatus().getDescricao() + ".");
        }
        return reserva;
    }
}
