package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.entity.AlocacaoReserva;
import br.cefet.vocealuga.model.entity.Carro;
import br.cefet.vocealuga.model.entity.GrupoCarro;
import br.cefet.vocealuga.model.entity.LocacaoCarroConcorrente;
import br.cefet.vocealuga.model.entity.Locacao;
import br.cefet.vocealuga.model.entity.LocadoraExterna;
import br.cefet.vocealuga.model.entity.Manutencao;
import br.cefet.vocealuga.model.entity.ModeloCarro;
import br.cefet.vocealuga.model.entity.Reserva;
import br.cefet.vocealuga.model.entity.TransferenciaCarro;
import br.cefet.vocealuga.model.entity.enums.OrigemCarro;
import br.cefet.vocealuga.model.entity.enums.StatusAlocacao;
import br.cefet.vocealuga.model.entity.enums.StatusCarro;
import br.cefet.vocealuga.model.entity.enums.StatusLocacao;
import br.cefet.vocealuga.model.entity.enums.StatusReserva;
import br.cefet.vocealuga.model.entity.enums.TipoAlocacao;
import br.cefet.vocealuga.model.entity.enums.TipoTransferencia;
import br.cefet.vocealuga.model.factory.DAOFactory;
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
 * <p>
 * Implementa o diagrama de atividades 03 (Alocação Diária de Carros para Reservas)
 * e os requisitos RF03, RF13, RF14, RF15, RF16, RF17 e RF29, com as regras RN02 a RN09.
 */
public class AlocacaoModel extends ModeloBase {

    /** Horas entre a devolução prevista e o novo início de uma revisão adiada (RN07). */
    private static final long FOLGA_REVISAO_ADIADA_HORAS = 1;

    /** Formato do dia usado no relatório. */
    private static final DateTimeFormatter FORMATO_DIA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    /** Formato de data e hora usado no relatório e na auditoria. */
    private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /**
     * @param daos    fábrica de DAOs
     * @param relogio relógio de referência
     * @param sessao  sessão do usuário autenticado
     */
    public AlocacaoModel(DAOFactory daos, Clock relogio, Sessao sessao) {
        super(daos, relogio, sessao);
    }

    /**
     * Executa a rotina de fim de dia que aloca carros às reservas confirmadas com
     * retirada na data informada (RF03, diagrama 03).
     * <p>
     * Clientes do programa de fidelidade têm prioridade (RF29, RN04); em seguida vale
     * o horário de retirada. Para cada reserva são tentadas, nesta ordem: carro do
     * modelo ou grupo solicitado fora da parcela de locação imediata (RN02, RN03),
     * upgrade gratuito (RN05, RF13), carro da parcela de locação imediata, upgrade em
     * cascata (RF14), downgrade (RN06, RF15), carro de outra filial (RN08, RF16) e
     * carro com revisão adiável dentro da tolerância (RN07, RN30). Sem nenhuma
     * opção, a reserva continua confirmada e sem carro, aguardando a decisão do
     * gerente. Cada reserva é tratada em sua própria transação.
     *
     * @param dataRetirada dia das retiradas a atender
     * @return relatório com uma linha por reserva
     */
    public RelatorioRotina executarAlocacao(LocalDate dataRetirada) {
        exigir(dataRetirada, "a data de retirada");
        RelatorioRotina relatorio = new RelatorioRotina("Alocação diária de carros - retiradas de " + dataRetirada.format(FORMATO_DIA));
        List<GrupoCarro> grupos = daos.getGrupoCarroDAO().listarPorOrdemUpgrade();
        int alocadas = 0;
        for (Reserva reserva : ordenarPorPrioridade(listarReservasSemCarro(dataRetirada))) {
            try {
                Alocacao resultado = emTransacao(() -> alocar(reserva, grupos));
                relatorio.adicionar(resultado.linha());
                if (resultado.alocada()) {
                    alocadas++;
                }
            } catch (RuntimeException e) {
                relatorio.adicionar("Reserva #" + reserva.getId() + ": não foi possível alocar (" + e.getMessage() + ").");
            }
        }
        auditar("ALOCACAO_DIARIA", "reserva", null,
                "Retiradas de " + dataRetirada.format(FORMATO_DIA) + ": " + alocadas + " reserva(s) alocada(s)");
        notificarObservadores();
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
        exigirGerente("adiar a retirada de uma reserva");
        Reserva reserva = buscarReservaSemCarro(reservaId);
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
        emTransacao(() -> {
            daos.getReservaDAO().atualizar(reserva);
            auditar("ADIAMENTO_RETIRADA", "reserva", reserva.getId(),
                    "Retirada anterior: " + anterior.format(FORMATO_DATA_HORA) + "; nova: " + novaRetirada.format(FORMATO_DATA_HORA));
        });
        notificarObservadores();
    }

    /**
     * Atende uma reserva confirmada sem carro com um carro alugado de concorrente,
     * decisão extrema do gerente (RN09, RF17).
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
        exigirGerente("autorizar o aluguel de carro de concorrente");
        Reserva reserva = buscarReservaSemCarro(reservaId);
        LocadoraExterna locadora = daos.getLocadoraExternaDAO().buscarPorId(exigir(locadoraExternaId, "a locadora concorrente"))
                .orElseThrow(() -> new RegraNegocioException("Locadora concorrente não encontrada."));
        ModeloCarro modelo = daos.getModeloCarroDAO().buscarPorId(exigir(modeloCarroId, "o modelo do carro"))
                .orElseThrow(() -> new RegraNegocioException("Modelo não encontrado."));
        if (ordemDoGrupo(modelo.getGrupoCarroId()) < ordemDoGrupo(reserva.getGrupoCarroId())) {
            throw new RegraNegocioException("O carro do concorrente deve ser do grupo reservado ou de grupo superior.");
        }
        String placaInformada = exigirTexto(placa, "a placa do carro").toUpperCase();
        if (daos.getCarroDAO().buscarPorPlaca(placaInformada).isPresent()) {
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
        emTransacao(() -> {
            daos.getCarroDAO().inserir(carro);
            Locacao locacao = new Locacao();
            locacao.setReservaId(reserva.getId());
            locacao.setCarroId(carro.getId());
            locacao.setFilialRetiradaId(reserva.getFilialRetiradaId());
            locacao.setFilialDevolucaoPrevistaId(reserva.getFilialDevolucaoPrevistaId());
            locacao.setRetiradaPrevista(reserva.getRetiradaPrevista());
            locacao.setDevolucaoPrevista(reserva.getDevolucaoPrevista());
            locacao.setStatus(StatusLocacao.PROGRAMADA);
            daos.getLocacaoDAO().inserir(locacao);
            LocacaoCarroConcorrente contratacao = new LocacaoCarroConcorrente();
            contratacao.setLocacaoId(locacao.getId());
            contratacao.setCarroId(carro.getId());
            contratacao.setLocadoraExternaId(locadora.getId());
            contratacao.setGerenteId(sessao.getUsuarioId());
            contratacao.setContratadaEm(agora());
            contratacao.setValor(valor == null ? null : valor.setScale(2, RoundingMode.HALF_UP));
            daos.getLocacaoCarroConcorrenteDAO().inserir(contratacao);
            registrarAlocacao(reserva, carro, TipoAlocacao.EXCECAO);
            auditar("ATENDIMENTO_CONCORRENTE", "locacao_carro_concorrente", contratacao.getId(),
                    "Reserva #" + reserva.getId() + " atendida com " + placaInformada + " de " + locadora.getNome());
        });
        notificarObservadores();
    }

    /**
     * @param dataRetirada dia da retirada
     * @return reservas confirmadas, ainda sem carro, com retirada no dia
     */
    public List<Reserva> listarReservasSemCarro(LocalDate dataRetirada) {
        exigir(dataRetirada, "a data de retirada");
        return daos.getReservaDAO().listarPorStatus(StatusReserva.CONFIRMADA).stream()
                .filter(r -> r.getRetiradaPrevista() != null && r.getRetiradaPrevista().toLocalDate().equals(dataRetirada))
                .toList();
    }

    /**
     * @return locadoras concorrentes cadastradas, para o atendimento por carro externo
     */
    public List<LocadoraExterna> listarLocadorasExternas() {
        return daos.getLocadoraExternaDAO().listarTodos();
    }

    /**
     * @param reservaId reserva sem carro
     * @return modelos do grupo reservado ou de grupos superiores, aceitos para carro de concorrente
     */
    public List<ModeloCarro> listarModelosAceitosParaConcorrente(Long reservaId) {
        Reserva reserva = buscarReservaSemCarro(reservaId);
        int ordemReservada = ordemDoGrupo(reserva.getGrupoCarroId());
        return daos.getModeloCarroDAO().listarTodos().stream()
                .filter(m -> ordemDoGrupo(m.getGrupoCarroId()) >= ordemReservada)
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
     * Ordena as reservas dando prioridade aos clientes fidelizados ativos (RF29, RN04)
     * e, depois, ao horário de retirada.
     *
     * @param reservas reservas a ordenar
     * @return reservas na ordem de atendimento
     */
    private List<Reserva> ordenarPorPrioridade(List<Reserva> reservas) {
        Map<Long, Boolean> fidelizado = new HashMap<>();
        for (Reserva reserva : reservas) {
            fidelizado.computeIfAbsent(reserva.getClienteId(),
                    id -> daos.getClienteFidelidadeDAO().buscarAtivaPorCliente(id).isPresent());
        }
        return reservas.stream()
                .sorted(Comparator.comparing((Reserva r) -> !fidelizado.get(r.getClienteId()))
                        .thenComparing(Reserva::getRetiradaPrevista)
                        .thenComparing(Reserva::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    /**
     * Tenta alocar um carro à reserva na ordem do diagrama 03.
     *
     * @param reserva reserva confirmada
     * @param grupos  grupos pela ordem de upgrade
     * @return resultado da tentativa
     */
    private Alocacao alocar(Reserva reserva, List<GrupoCarro> grupos) {
        GrupoCarro grupo = grupos.stream().filter(g -> g.getId().equals(reserva.getGrupoCarroId())).findFirst()
                .orElseThrow(() -> new RegraNegocioException("Grupo da reserva não encontrado."));
        String rotulo = "Reserva #" + reserva.getId() + " (grupo " + grupo.getCodigo() + ")";

        Carro carro = carroForaDaParcelaImediata(reserva, grupo.getId(), reserva.getModeloCarroId());
        if (carro != null) {
            registrarAlocacao(reserva, carro, TipoAlocacao.NORMAL);
            return new Alocacao(true, rotulo + ": carro " + carro + " alocado.");
        }
        for (GrupoCarro superior : superiores(grupos, grupo)) {
            carro = carroForaDaParcelaImediata(reserva, superior.getId(), null);
            if (carro != null) {
                registrarAlocacao(reserva, carro, TipoAlocacao.UPGRADE);
                return new Alocacao(true, rotulo + ": upgrade gratuito para o grupo " + superior.getCodigo()
                        + " com o carro " + carro + ".");
            }
        }
        List<Carro> livresDoGrupo = listarLivres(reserva, reserva.getFilialRetiradaId(), grupo.getId());
        if (!livresDoGrupo.isEmpty()) {
            carro = escolher(livresDoGrupo, reserva.getModeloCarroId());
            registrarAlocacao(reserva, carro, TipoAlocacao.EXCECAO);
            return new Alocacao(true, rotulo + ": carro " + carro + " retirado da parcela reservada para locação imediata.");
        }
        String cascata = tentarUpgradeEmCascata(reserva, grupo, grupos);
        if (cascata != null) {
            return new Alocacao(true, rotulo + ": " + cascata);
        }
        for (GrupoCarro inferior : inferiores(grupos, grupo)) {
            carro = carroForaDaParcelaImediata(reserva, inferior.getId(), null);
            if (carro != null) {
                registrarAlocacao(reserva, carro, TipoAlocacao.DOWNGRADE);
                return new Alocacao(true, rotulo + ": downgrade para o grupo " + inferior.getCodigo()
                        + " com o carro " + carro + " (tarifa do grupo inferior).");
            }
        }
        String outraFilial = tentarCarroDeOutraFilial(reserva, grupo);
        if (outraFilial != null) {
            return new Alocacao(true, rotulo + ": " + outraFilial);
        }
        String revisao = tentarCarroComRevisaoAdiavel(reserva, grupo);
        if (revisao != null) {
            return new Alocacao(true, rotulo + ": " + revisao);
        }
        return new Alocacao(false, rotulo + ": sem carro disponível. Exige decisão do gerente:"
                + " adiar a retirada ou alugar carro de concorrente.");
    }

    /**
     * Escolhe um carro livre do grupo na filial de retirada sem consumir a parcela
     * reservada para locação imediata (RN02, RN03).
     *
     * @param reserva  reserva a atender
     * @param grupoId  grupo procurado
     * @param modeloId modelo preferido, opcional
     * @return carro de menor quilometragem, ou nulo se só restar a parcela de locação imediata
     */
    private Carro carroForaDaParcelaImediata(Reserva reserva, Long grupoId, Long modeloId) {
        List<Carro> livres = listarLivres(reserva, reserva.getFilialRetiradaId(), grupoId);
        if (livres.size() <= parcelaLocacaoImediata(reserva.getFilialRetiradaId(), grupoId, livres.size())) {
            return null;
        }
        return escolher(livres, modeloId);
    }

    /**
     * Calcula quantos carros do grupo ficam guardados para locação imediata (RN03):
     * o percentual parametrizado da cota, arredondado para cima, limitado aos livres.
     *
     * @param filialId filial
     * @param grupoId  grupo
     * @param livres   quantidade de carros livres do grupo
     * @return tamanho da parcela reservada para locação imediata
     */
    private int parcelaLocacaoImediata(Long filialId, Long grupoId, int livres) {
        int cota = daos.getFilialGrupoCotaDAO().buscar(filialId, grupoId)
                .map(c -> c.getCota() == null ? 0 : c.getCota())
                .orElse(0);
        BigDecimal percentual = parametros.decimal(Parametros.PERCENTUAL_RESERVA_IMEDIATA);
        int parcela = BigDecimal.valueOf(cota).multiply(percentual)
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.CEILING).intValue();
        return Math.min(parcela, livres);
    }

    /**
     * Upgrade em cascata (RF14): procura outra reserva alocada na mesma filial, com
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
        for (Reserva outra : daos.getReservaDAO().listarPorStatus(StatusReserva.ALOCADA)) {
            if (Objects.equals(outra.getId(), reserva.getId())
                    || !Objects.equals(outra.getFilialRetiradaId(), reserva.getFilialRetiradaId())
                    || !outra.getRetiradaPrevista().isBefore(reserva.getDevolucaoPrevista())
                    || !outra.getDevolucaoPrevista().isAfter(reserva.getRetiradaPrevista())) {
                continue;
            }
            AlocacaoReserva alocacaoOutra = daos.getAlocacaoReservaDAO().buscarAtivaPorReserva(outra.getId()).orElse(null);
            if (alocacaoOutra == null) {
                continue;
            }
            Carro intermediario = daos.getCarroDAO().buscarPorId(alocacaoOutra.getCarroId()).orElse(null);
            if (intermediario == null) {
                continue;
            }
            GrupoCarro grupoIntermediario = grupoDoCarro(intermediario, grupos);
            if (grupoIntermediario == null || grupoIntermediario.getOrdemUpgrade() <= grupo.getOrdemUpgrade()
                    || !daos.getCarroDAO().estaLivreIgnorandoReserva(intermediario.getId(), outra.getId(),
                            reserva.getRetiradaPrevista(), reserva.getDevolucaoPrevista())) {
                continue;
            }
            for (GrupoCarro maisAlto : superiores(grupos, grupoIntermediario)) {
                Carro novo = carroForaDaParcelaImediata(outra, maisAlto.getId(), null);
                if (novo != null) {
                    alocacaoOutra.setStatus(StatusAlocacao.SUBSTITUIDA);
                    daos.getAlocacaoReservaDAO().atualizar(alocacaoOutra);
                    registrarAlocacao(outra, novo, TipoAlocacao.UPGRADE);
                    registrarAlocacao(reserva, intermediario, TipoAlocacao.UPGRADE);
                    return "upgrade em cascata: reserva #" + outra.getId() + " passou para o carro " + novo
                            + " (grupo " + maisAlto.getCodigo() + ") e o carro " + intermediario
                            + " (grupo " + grupoIntermediario.getCodigo() + ") foi alocado.";
                }
            }
        }
        return null;
    }

    /**
     * Usa carro livre do grupo em outra filial quando há tempo para prepará-lo e
     * transportá-lo (RN08, RF16). A propriedade passa à filial de retirada (RN13).
     *
     * @param reserva reserva sem carro
     * @param grupo   grupo da reserva
     * @return descrição do que foi feito, ou nulo se não foi possível
     */
    private String tentarCarroDeOutraFilial(Reserva reserva, GrupoCarro grupo) {
        int horasPreparo = parametros.inteiro(Parametros.HORAS_PREPARO_TRANSFERENCIA);
        if (agora().plusHours(horasPreparo).isAfter(reserva.getRetiradaPrevista())) {
            return null;
        }
        List<Carro> deOutras = listarLivres(reserva, null, grupo.getId()).stream()
                .filter(c -> !Objects.equals(c.getFilialPresencaId(), reserva.getFilialRetiradaId()))
                .toList();
        if (deOutras.isEmpty()) {
            return null;
        }
        Carro carro = escolher(deOutras, reserva.getModeloCarroId());
        Long origem = carro.getFilialPresencaId();
        TransferenciaCarro transferencia = new TransferenciaCarro();
        transferencia.setCarroId(carro.getId());
        transferencia.setFilialOrigemId(origem);
        transferencia.setFilialDestinoId(reserva.getFilialRetiradaId());
        transferencia.setTipo(TipoTransferencia.ENTRE_FILIAIS);
        transferencia.setOcorridaEm(agora());
        daos.getTransferenciaCarroDAO().inserir(transferencia);
        carro.setFilialProprietariaId(reserva.getFilialRetiradaId());
        carro.setFilialPresencaId(reserva.getFilialRetiradaId());
        registrarAlocacao(reserva, carro, TipoAlocacao.OUTRA_FILIAL);
        return "carro " + carro + " transferido da filial #" + origem + " para a filial de retirada.";
    }

    /**
     * Usa carro do grupo cujo único impedimento é uma revisão agendada, desde que o
     * uso até a devolução fique dentro da tolerância de atraso da revisão (RN07, RN30).
     * A revisão é adiada para depois da devolução prevista, mantendo a duração.
     *
     * @param reserva reserva sem carro
     * @param grupo   grupo da reserva
     * @return descrição do que foi feito, ou nulo se não foi possível
     */
    private String tentarCarroComRevisaoAdiavel(Reserva reserva, GrupoCarro grupo) {
        List<Carro> candidatos = daos.getCarroDAO().listarImpedidosSomentePorRevisaoAgendada(reserva.getFilialRetiradaId(),
                grupo.getId(), reserva.getRetiradaPrevista(), reserva.getDevolucaoPrevista());
        for (Carro carro : candidatos) {
            List<Manutencao> revisoes = daos.getManutencaoDAO().listarRevisoesAgendadasDoCarroNoPeriodo(carro.getId(),
                    reserva.getRetiradaPrevista(), reserva.getDevolucaoPrevista());
            if (revisoes.isEmpty() || !revisaoPodeSerAdiada(carro, reserva.getDevolucaoPrevista())) {
                continue;
            }
            LocalDateTime novoInicio = reserva.getDevolucaoPrevista().plusHours(FOLGA_REVISAO_ADIADA_HORAS);
            for (Manutencao revisao : revisoes) {
                Duration duracao = Duration.between(revisao.getInicioPrevisto(), revisao.getFimPrevisto());
                LocalDateTime inicioAnterior = revisao.getInicioPrevisto();
                revisao.setInicioPrevisto(novoInicio);
                revisao.setFimPrevisto(novoInicio.plus(duracao));
                daos.getManutencaoDAO().atualizar(revisao);
                auditar("ADIAMENTO_REVISAO", "manutencao", revisao.getId(),
                        "Início anterior: " + inicioAnterior.format(FORMATO_DATA_HORA) + "; novo: " + novoInicio.format(FORMATO_DATA_HORA));
            }
            registrarAlocacao(reserva, carro, TipoAlocacao.EXCECAO);
            return "carro " + carro + " alocado com a revisão adiada para " + novoInicio.format(FORMATO_DATA_HORA) + ".";
        }
        return null;
    }

    /**
     * Verifica se o carro pode rodar até a devolução sem ultrapassar o intervalo de
     * revisão acrescido da tolerância (RN30), em quilometragem e em tempo, contados
     * da última revisão concluída. A quilometragem na devolução é aproximada pela atual.
     *
     * @param carro     carro candidato
     * @param devolucao devolução prevista da reserva
     * @return {@code true} se o uso fica dentro da tolerância
     */
    private boolean revisaoPodeSerAdiada(Carro carro, LocalDateTime devolucao) {
        BigDecimal fator = BigDecimal.ONE.add(parametros.decimal(Parametros.TOLERANCIA_ATRASO_REVISAO_PERCENTUAL)
                .divide(BigDecimal.valueOf(100)));
        BigDecimal limiteKm = BigDecimal.valueOf(parametros.inteiro(Parametros.REVISAO_INTERVALO_KM)).multiply(fator);
        Manutencao ultima = daos.getManutencaoDAO().buscarUltimaRevisaoConcluida(carro.getId()).orElse(null);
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
        long minutosIntervalo = ChronoUnit.MINUTES.between(base, base.plusMonths(parametros.inteiro(Parametros.REVISAO_INTERVALO_MESES)));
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
        alocacao.setFuncionarioId(sessao.getUsuarioId());
        alocacao.setTipo(tipo);
        alocacao.setStatus(StatusAlocacao.ATIVA);
        alocacao.setAlocadaEm(agora());
        daos.getAlocacaoReservaDAO().inserir(alocacao);
        reserva.setStatus(StatusReserva.ALOCADA);
        daos.getReservaDAO().atualizar(reserva);
        carro.setStatus(StatusCarro.RESERVADO);
        daos.getCarroDAO().atualizar(carro);
        auditar("ALOCACAO_RESERVA", "alocacao_reserva", alocacao.getId(),
                "Reserva #" + reserva.getId() + ", carro " + carro + ", tipo " + tipo.name());
    }

    /**
     * @param reserva  reserva cujo período é consultado
     * @param filialId filial de presença; nulo consulta todas
     * @param grupoId  grupo procurado
     * @return carros livres no período da reserva, por menor quilometragem (RN02)
     */
    private List<Carro> listarLivres(Reserva reserva, Long filialId, Long grupoId) {
        return daos.getCarroDAO().listarLivres(filialId, grupoId, reserva.getRetiradaPrevista(), reserva.getDevolucaoPrevista());
    }

    /**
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
     * @param carro  carro
     * @param grupos grupos cadastrados
     * @return grupo do modelo do carro, ou nulo se não encontrado
     */
    private GrupoCarro grupoDoCarro(Carro carro, List<GrupoCarro> grupos) {
        Long grupoId = daos.getModeloCarroDAO().buscarPorId(carro.getModeloCarroId())
                .map(ModeloCarro::getGrupoCarroId).orElse(null);
        return grupos.stream().filter(g -> g.getId().equals(grupoId)).findFirst().orElse(null);
    }

    /**
     * @param grupoId grupo
     * @return posição do grupo na ordem de upgrade
     */
    private int ordemDoGrupo(Long grupoId) {
        return daos.getGrupoCarroDAO().buscarPorId(grupoId)
                .map(GrupoCarro::getOrdemUpgrade)
                .orElseThrow(() -> new RegraNegocioException("Grupo de carros não encontrado."));
    }

    /**
     * @param reservaId reserva
     * @return a reserva, se estiver confirmada e sem carro
     */
    private Reserva buscarReservaSemCarro(Long reservaId) {
        Reserva reserva = daos.getReservaDAO().buscarPorId(exigir(reservaId, "a reserva"))
                .orElseThrow(() -> new RegraNegocioException("Reserva não encontrada."));
        if (reserva.getStatus() != StatusReserva.CONFIRMADA) {
            throw new RegraNegocioException("A operação só se aplica a reserva confirmada ainda sem carro. Situação atual: "
                    + reserva.getStatus().getDescricao() + ".");
        }
        return reserva;
    }
}
