package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.data.factory.DAOFactory;
import br.cefet.vocealuga.model.dto.enums.OrigemCarro;
import br.cefet.vocealuga.model.dto.enums.StatusCarro;
import br.cefet.vocealuga.model.dto.enums.StatusManutencao;
import br.cefet.vocealuga.model.dto.enums.TipoManutencao;
import br.cefet.vocealuga.model.dto.fleet.Carro;
import br.cefet.vocealuga.model.dto.fleet.CompraCarro;
import br.cefet.vocealuga.model.dto.fleet.EstacaoServico;
import br.cefet.vocealuga.model.dto.fleet.Manutencao;
import br.cefet.vocealuga.model.dto.fleet.ModeloCarro;
import br.cefet.vocealuga.model.dto.operation.RelatorioRotina;
import br.cefet.vocealuga.model.dto.operation.SituacaoRevisaoCarro;
import br.cefet.vocealuga.model.shared.Parametros;
import br.cefet.vocealuga.model.shared.RegraNegocioException;
import br.cefet.vocealuga.model.shared.Sessao;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Manutenção dos carros: agendamento de serviços, controle de duração e
 * controle de revisão periódica.
 */
public class ManutencaoModel extends ModeloBase {

    /** Horário de início das revisões agendadas automaticamente. */
    private static final LocalTime INICIO_EXPEDIENTE = LocalTime.of(8, 0);
    /** Horário de término previsto das revisões agendadas automaticamente. */
    private static final LocalTime FIM_EXPEDIENTE = LocalTime.of(17, 0);
    /** Quantidade de dias úteis procurados para encaixar uma revisão automática. */
    private static final int DIAS_PROCURA_AGENDA = 30;
    /** Formato de data usado nas mensagens e no relatório. */
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Cria o Model com a fábrica de DAOs, o relógio e a sessão informados.
     *
     * @param daos    fábrica de DAOs
     * @param relogio relógio de referência
     * @param sessao  sessão do usuário autenticado
     */
    public ManutencaoModel(DAOFactory daos, Clock relogio, Sessao sessao) {
        super(daos, relogio, sessao);
    }

    /**
     * Agenda um serviço de manutenção para um carro.
     * <p>
     * O carro precisa existir e não estar vendido; a estação precisa estar ativa e
     * atender a filial do carro; o carro não pode ter outra manutenção em nenhum dos
     * dias do serviço nem locação ou reserva alocada no período. O carro fica
     * bloqueado em todos os dias do serviço, pois a consulta de carros livres
     * desconsidera carros com manutenção no período; se o serviço começa hoje, o
     * carro passa imediatamente para "em manutenção".
     *
     * @param carroId        carro
     * @param estacaoId      estação de serviço
     * @param tipo           revisão ou conserto
     * @param inicioPrevisto data e hora agendadas
     * @param fimPrevisto    término estimado
     * @param kmProgramado   quilometragem alvo da revisão; opcional
     * @return manutenção agendada
     */
    public Manutencao agendarManutencao(Long carroId, Long estacaoId, TipoManutencao tipo,
                                        LocalDateTime inicioPrevisto, LocalDateTime fimPrevisto, Integer kmProgramado) {
        exigir(carroId, "o carro");
        exigir(estacaoId, "a estação de serviço");
        exigir(tipo, "o tipo de manutenção");
        exigir(inicioPrevisto, "o início previsto");
        exigir(fimPrevisto, "o término previsto");
        Carro carro = this.daos.getCarroDAO().buscarPorId(carroId)
                .orElseThrow(() -> new RegraNegocioException("Agendamento recusado: carro inexistente."));
        if (carro.getStatus() == StatusCarro.VENDIDO) {
            throw new RegraNegocioException("Agendamento recusado: o carro " + carro + " já foi vendido.");
        }
        if (fimPrevisto.isBefore(inicioPrevisto)) {
            throw new RegraNegocioException("O término previsto não pode ser anterior ao início.");
        }
        if (inicioPrevisto.toLocalDate().isBefore(this.hoje())) {
            throw new RegraNegocioException("Não é possível agendar manutenção em data passada.");
        }
        if (kmProgramado != null && kmProgramado < 0) {
            throw new RegraNegocioException("A quilometragem programada não pode ser negativa.");
        }
        EstacaoServico estacao = this.daos.getEstacaoServicoDAO().buscarPorId(estacaoId)
                .orElseThrow(() -> new RegraNegocioException("Estação de serviço não encontrada."));
        if (!this.estacaoAtendeCarro(estacao, carro)) {
            throw new RegraNegocioException("Agendamento recusado: a estação " + estacao.getNome()
                    + " não está disponível para a filial do carro.");
        }
        if (this.temManutencaoNosDias(carroId, inicioPrevisto.toLocalDate(), fimPrevisto.toLocalDate())) {
            throw new RegraNegocioException("Agendamento recusado: o carro " + carro
                    + " já tem outra manutenção em um dos dias do serviço (RN18).");
        }
        if (this.daos.getCarroDAO().existeLocacaoOuAlocacaoDoCarroNoPeriodo(carroId, inicioPrevisto, fimPrevisto)) {
            throw new RegraNegocioException("Agendamento recusado: o carro " + carro
                    + " tem locação ou reserva alocada no período do serviço.");
        }
        Manutencao manutencao = new Manutencao();
        manutencao.setCarroId(carroId);
        manutencao.setEstacaoServicoId(estacaoId);
        manutencao.setTipo(tipo);
        manutencao.setStatus(StatusManutencao.AGENDADA);
        manutencao.setInicioPrevisto(inicioPrevisto);
        manutencao.setFimPrevisto(fimPrevisto);
        manutencao.setKmProgramado(kmProgramado);
        this.emTransacao(() -> {
            this.daos.getManutencaoDAO().inserir(manutencao);
            if (!inicioPrevisto.toLocalDate().isAfter(this.hoje())
                    && (carro.getStatus() == StatusCarro.DISPONIVEL || carro.getStatus() == StatusCarro.INDISPONIVEL)) {
                carro.setStatus(StatusCarro.EM_MANUTENCAO);
                this.daos.getCarroDAO().atualizar(carro);
            }
            this.auditar("AGENDAMENTO_MANUTENCAO", "manutencao", manutencao.getId(),
                    tipo + " do carro " + carro + " de " + inicioPrevisto + " a " + fimPrevisto + " na estação " + estacao.getNome());
        });
        this.notificarObservadores();
        return manutencao;
    }

    /**
     * Registra o início efetivo de uma manutenção agendada.
     *
     * @param manutencaoId manutenção
     */
    public void iniciarManutencao(Long manutencaoId) {
        Manutencao manutencao = this.buscar(manutencaoId);
        if (manutencao.getStatus() != StatusManutencao.AGENDADA) {
            throw new RegraNegocioException("Somente manutenção agendada pode ser iniciada.");
        }
        Carro carro = this.buscarCarro(manutencao.getCarroId());
        if (carro.getStatus() == StatusCarro.LOCADO) {
            throw new RegraNegocioException("O carro " + carro + " está locado e não pode entrar em manutenção.");
        }
        manutencao.setStatus(StatusManutencao.EM_ANDAMENTO);
        manutencao.setInicioReal(this.agora());
        carro.setStatus(StatusCarro.EM_MANUTENCAO);
        this.emTransacao(() -> {
            this.daos.getManutencaoDAO().atualizar(manutencao);
            this.daos.getCarroDAO().atualizar(carro);
            this.auditar("INICIO_MANUTENCAO", "manutencao", manutencao.getId(), "Carro " + carro);
        });
        this.notificarObservadores();
    }

    /**
     * Conclui uma manutenção em andamento, registrando duração e quilometragem.
     * <p>
     * O término real não pode ser anterior ao início real nem posterior ao momento
     * atual. A quilometragem do carro é atualizada se a leitura for maior, e o carro
     * volta a ficar disponível se não houver outra manutenção em andamento.
     *
     * @param manutencaoId manutenção
     * @param kmExecucao   leitura do hodômetro ao concluir
     * @param fimReal      término efetivo; nulo usa o momento atual
     */
    public void concluirManutencao(Long manutencaoId, Integer kmExecucao, LocalDateTime fimReal) {
        exigir(kmExecucao, "a quilometragem de execução");
        Manutencao manutencao = this.buscar(manutencaoId);
        if (manutencao.getStatus() != StatusManutencao.EM_ANDAMENTO) {
            throw new RegraNegocioException("Somente manutenção em andamento pode ser concluída.");
        }
        LocalDateTime termino = fimReal == null ? this.agora() : fimReal;
        if (termino.isBefore(manutencao.getInicioReal())) {
            throw new RegraNegocioException("O término real não pode ser anterior ao início real ("
                    + manutencao.getInicioReal().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) + ").");
        }
        if (termino.isAfter(this.agora())) {
            throw new RegraNegocioException("O término real não pode estar no futuro.");
        }
        if (kmExecucao < 0) {
            throw new RegraNegocioException("A quilometragem de execução não pode ser negativa.");
        }
        Carro carro = this.buscarCarro(manutencao.getCarroId());
        manutencao.setStatus(StatusManutencao.CONCLUIDA);
        manutencao.setFimReal(termino);
        manutencao.setKmExecucao(kmExecucao);
        if (carro.getQuilometragemAtual() == null || kmExecucao > carro.getQuilometragemAtual()) {
            carro.setQuilometragemAtual(kmExecucao);
        }
        this.emTransacao(() -> {
            this.daos.getManutencaoDAO().atualizar(manutencao);
            this.liberarCarroSeSemServico(carro, manutencao.getId());
            this.daos.getCarroDAO().atualizar(carro);
            this.auditar("CONCLUSAO_MANUTENCAO", "manutencao", manutencao.getId(),
                    "Carro " + carro + ", " + kmExecucao + " km, duração de "
                            + ChronoUnit.HOURS.between(manutencao.getInicioReal(), termino) + " h");
        });
        this.notificarObservadores();
    }

    /**
     * Cancela uma manutenção agendada e libera o carro, se ele estava bloqueado por ela.
     *
     * @param manutencaoId manutenção
     */
    public void cancelarManutencao(Long manutencaoId) {
        Manutencao manutencao = this.buscar(manutencaoId);
        if (manutencao.getStatus() != StatusManutencao.AGENDADA) {
            throw new RegraNegocioException("Somente manutenção agendada pode ser cancelada; manutenção em andamento deve ser concluída.");
        }
        Carro carro = this.buscarCarro(manutencao.getCarroId());
        manutencao.setStatus(StatusManutencao.CANCELADA);
        this.emTransacao(() -> {
            this.daos.getManutencaoDAO().atualizar(manutencao);
            if (this.liberarCarroSeSemServico(carro, manutencao.getId())) {
                this.daos.getCarroDAO().atualizar(carro);
            }
            this.auditar("CANCELAMENTO_MANUTENCAO", "manutencao", manutencao.getId(), "Carro " + carro);
        });
        this.notificarObservadores();
    }

    /**
     * Rotina de controle de manutenção periódica.
     * <p>
     * Para cada carro próprio da frota ativa, verifica se a revisão venceu por tempo
     * ou quilometragem desde a última revisão concluída (ou desde a compra). Havendo
     * falta de carros do grupo na filial e estando o atraso dentro da tolerância, a
     * revisão é adiada; caso contrário, é agendada automaticamente para o próximo
     * dia útil, o que bloqueia o carro. Carros com conserto pendente são relatados
     * como bloqueados para locação.
     *
     * @return relatório com uma linha por situação encontrada
     */
    public RelatorioRotina verificarManutencaoPeriodica() {
        RelatorioRotina relatorio = new RelatorioRotina("Controle de manutenção periódica");
        int intervaloMeses = this.parametros.inteiro(Parametros.REVISAO_INTERVALO_MESES);
        int intervaloKm = this.parametros.inteiro(Parametros.REVISAO_INTERVALO_KM);
        int tolerancia = this.parametros.inteiro(Parametros.TOLERANCIA_ATRASO_REVISAO_PERCENTUAL);
        boolean alterou = false;
        for (Carro carro : this.listarCarrosAtivos()) {
            List<Manutencao> manutencoes = this.daos.getManutencaoDAO().listarPorCarro(carro.getId());
            SituacaoRevisaoCarro situacao = this.calcularSituacao(carro, manutencoes, intervaloMeses, intervaloKm);
            boolean vencida = situacao.getKmRestantes() <= 0
                    || (situacao.getDiasRestantes() != null && situacao.getDiasRestantes() <= 0);
            Optional<Manutencao> revisaoPendente = pendente(manutencoes, TipoManutencao.REVISAO);
            if (vencida && revisaoPendente.isPresent()) {
                relatorio.adicionar("Carro " + carro + ": revisão periódica já agendada para "
                        + revisaoPendente.get().getInicioPrevisto().format(DATA) + ".");
            } else if (vencida) {
                if (this.existeFaltaDeCarros(carro) && this.dentroDaTolerancia(situacao, intervaloKm, tolerancia)) {
                    relatorio.adicionar("Carro " + carro + ": revisão adiada dentro da tolerância de " + tolerancia
                            + "% por falta de carros do grupo na filial; limite de "
                            + this.limiteTolerado(situacao, intervaloKm, tolerancia) + ".");
                } else {
                    relatorio.adicionar(this.agendarRevisaoAutomatica(carro, situacao.getProximoKm()));
                    alterou = true;
                }
            }
            if (pendente(manutencoes, TipoManutencao.CONSERTO).isPresent()) {
                relatorio.adicionar("Carro " + carro + ": bloqueado para locação por conserto pendente.");
            }
        }
        if (alterou) {
            this.notificarObservadores();
        }
        return relatorio;
    }

    /**
     * Lista manutenções na situação, pela data de início prevista.
     *
     * @param status situação desejada; nulo lista todas
     * @return manutenções na situação, pela data de início prevista
     */
    public List<Manutencao> listarManutencoes(StatusManutencao status) {
        return this.daos.getManutencaoDAO().listarPorStatus(status);
    }

    /**
     * Lista manutenções do carro, da mais recente para a mais antiga.
     *
     * @param carroId carro
     * @return manutenções do carro, da mais recente para a mais antiga
     */
    public List<Manutencao> listarManutencoesDoCarro(Long carroId) {
        return this.daos.getManutencaoDAO().listarPorCarro(carroId);
    }

    /**
     * Lista estações ativas que atendem a filial.
     *
     * @param filialId filial
     * @return estações ativas que atendem a filial
     */
    public List<EstacaoServico> listarEstacoesDaFilial(Long filialId) {
        return this.daos.getEstacaoServicoDAO().listarAtivasQueAtendemFilial(filialId);
    }

    /**
     * Lista as estações que podem receber o carro, conforme a filial em que ele está.
     *
     * @param carroId carro
     * @return estações ativas que atendem a filial do carro
     */
    public List<EstacaoServico> listarEstacoesParaCarro(Long carroId) {
        Long filialId = filialDoCarro(this.buscarCarro(carroId));
        return filialId == null ? List.of() : this.listarEstacoesDaFilial(filialId);
    }

    /**
     * Lista todas as estações de serviço, usadas para exibir nomes nas listagens.
     *
     * @return todas as estações de serviço, usadas para exibir nomes nas listagens
     */
    public List<EstacaoServico> listarEstacoes() {
        return this.daos.getEstacaoServicoDAO().listarTodos();
    }

    /**
     * Lista carros próprios que não foram vendidos.
     *
     * @return carros próprios que não foram vendidos
     */
    public List<Carro> listarCarrosAtivos() {
        return this.daos.getCarroDAO().listarTodos().stream()
                .filter(c -> c.getOrigem() == OrigemCarro.PROPRIO && c.getStatus() != StatusCarro.VENDIDO)
                .toList();
    }

    /**
     * Consulta a situação de revisão de cada carro da frota ativa: data e
     * quilometragem da última revisão e quanto falta para a próxima.
     *
     * @return situação de revisão dos carros
     */
    public List<SituacaoRevisaoCarro> listarSituacaoRevisao() {
        int intervaloMeses = this.parametros.inteiro(Parametros.REVISAO_INTERVALO_MESES);
        int intervaloKm = this.parametros.inteiro(Parametros.REVISAO_INTERVALO_KM);
        List<SituacaoRevisaoCarro> situacoes = new ArrayList<>();
        for (Carro carro : this.listarCarrosAtivos()) {
            situacoes.add(this.calcularSituacao(carro, this.daos.getManutencaoDAO().listarPorCarro(carro.getId()),
                    intervaloMeses, intervaloKm));
        }
        return situacoes;
    }

    /**
     * Calcula a referência e o vencimento da revisão de um carro.
     *
     * @param carro          carro
     * @param manutencoes    manutenções do carro
     * @param intervaloMeses intervalo de revisão em meses
     * @param intervaloKm    intervalo de revisão em quilômetros
     * @return situação de revisão
     */
    private SituacaoRevisaoCarro calcularSituacao(Carro carro, List<Manutencao> manutencoes,
                                                  int intervaloMeses, int intervaloKm) {
        Optional<Manutencao> ultima = manutencoes.stream()
                .filter(m -> m.getTipo() == TipoManutencao.REVISAO && m.getStatus() == StatusManutencao.CONCLUIDA
                        && m.getFimReal() != null)
                .max(Comparator.comparing(Manutencao::getFimReal));
        String origem;
        LocalDate dataReferencia;
        int kmReferencia;
        if (ultima.isPresent()) {
            origem = "Última revisão";
            dataReferencia = ultima.get().getFimReal().toLocalDate();
            kmReferencia = ultima.get().getKmExecucao() == null ? 0 : ultima.get().getKmExecucao();
        } else {
            origem = "Compra";
            dataReferencia = this.daos.getCompraCarroDAO().buscarPorCarro(carro.getId())
                    .map(CompraCarro::getCompradoEm).orElse(null);
            kmReferencia = 0;
        }
        int kmAtual = carro.getQuilometragemAtual() == null ? 0 : carro.getQuilometragemAtual();
        LocalDate proximaData = dataReferencia == null ? null : dataReferencia.plusMonths(intervaloMeses);
        Long diasRestantes = proximaData == null ? null : ChronoUnit.DAYS.between(this.hoje(), proximaData);
        int proximoKm = kmReferencia + intervaloKm;
        int kmRestantes = proximoKm - kmAtual;
        String descricao;
        if (pendente(manutencoes, TipoManutencao.CONSERTO).isPresent()) {
            descricao = "Em conserto";
        } else if (pendente(manutencoes, TipoManutencao.REVISAO).isPresent()) {
            descricao = "Revisão agendada";
        } else if (kmRestantes <= 0 || (diasRestantes != null && diasRestantes <= 0)) {
            descricao = "Revisão vencida";
        } else {
            descricao = "Em dia";
        }
        return new SituacaoRevisaoCarro(carro, origem, dataReferencia, kmReferencia, proximaData, proximoKm,
                diasRestantes, kmRestantes, descricao);
    }

    /**
     * Verifica se falta carro do grupo na filial do carro para atender aluguéis:
     * nenhum carro livre hoje, ou menos livres que a cota do grupo.
     *
     * @param carro carro com revisão vencida
     * @return {@code true} se há falta de carros
     */
    private boolean existeFaltaDeCarros(Carro carro) {
        Long filialId = filialDoCarro(carro);
        Optional<ModeloCarro> modelo = this.daos.getModeloCarroDAO().buscarPorId(carro.getModeloCarroId());
        if (filialId == null || modelo.isEmpty()) {
            return false;
        }
        Long grupoId = modelo.get().getGrupoCarroId();
        int livres = this.daos.getCarroDAO().listarLivres(filialId, grupoId, this.agora(), this.hoje().plusDays(1).atStartOfDay()).size();
        int cota = this.daos.getFilialGrupoCotaDAO().buscar(filialId, grupoId).map(c -> c.getCota()).orElse(0);
        return livres == 0 || livres < cota;
    }

    /**
     * Verifica se o atraso da revisão está dentro da tolerância de tempo e de
     * quilometragem.
     *
     * @param situacao    situação de revisão do carro
     * @param intervaloKm intervalo de revisão em quilômetros
     * @param tolerancia  percentual de tolerância
     * @return {@code true} se ainda é possível adiar a revisão
     */
    private boolean dentroDaTolerancia(SituacaoRevisaoCarro situacao, int intervaloKm, int tolerancia) {
        boolean kmDentro = -situacao.getKmRestantes() <= (long) intervaloKm * tolerancia / 100;
        if (situacao.getProximaData() == null) {
            return kmDentro;
        }
        return kmDentro && !this.hoje().isAfter(this.dataLimiteTolerada(situacao, tolerancia));
    }

    /**
     * Obtém última data em que a revisão ainda pode ser adiada.
     *
     * @param situacao   situação de revisão do carro
     * @param tolerancia percentual de tolerância
     * @return última data em que a revisão ainda pode ser adiada
     */
    private LocalDate dataLimiteTolerada(SituacaoRevisaoCarro situacao, int tolerancia) {
        long diasIntervalo = ChronoUnit.DAYS.between(situacao.getDataReferencia(), situacao.getProximaData());
        return situacao.getProximaData().plusDays(diasIntervalo * tolerancia / 100);
    }

    /**
     * Obtém descrição do limite de adiamento, em data e quilometragem.
     *
     * @param situacao    situação de revisão do carro
     * @param intervaloKm intervalo de revisão em quilômetros
     * @param tolerancia  percentual de tolerância
     * @return descrição do limite de adiamento, em data e quilometragem
     */
    private String limiteTolerado(SituacaoRevisaoCarro situacao, int intervaloKm, int tolerancia) {
        int kmLimite = situacao.getProximoKm() + intervaloKm * tolerancia / 100;
        if (situacao.getProximaData() == null) {
            return kmLimite + " km";
        }
        return this.dataLimiteTolerada(situacao, tolerancia).format(DATA) + " ou " + kmLimite + " km";
    }

    /**
     * Agenda a revisão periódica no próximo dia útil livre, na primeira estação
     * ativa que atende a filial do carro, respeitando o limite de uma manutenção por carro por dia.
     *
     * @param carro        carro com revisão vencida
     * @param kmProgramado quilometragem alvo da revisão
     * @return linha do relatório descrevendo o resultado
     */
    private String agendarRevisaoAutomatica(Carro carro, int kmProgramado) {
        Long filialId = filialDoCarro(carro);
        List<EstacaoServico> estacoes = filialId == null ? List.of()
                : this.daos.getEstacaoServicoDAO().listarAtivasQueAtendemFilial(filialId);
        if (estacoes.isEmpty()) {
            return "Carro " + carro + ": revisão vencida, mas não há estação de serviço ativa que atenda a filial do carro.";
        }
        LocalDate dia = proximoDiaUtil(this.hoje());
        for (int tentativa = 0; tentativa < DIAS_PROCURA_AGENDA; tentativa++) {
            LocalDateTime inicio = dia.atTime(INICIO_EXPEDIENTE);
            LocalDateTime fim = dia.atTime(FIM_EXPEDIENTE);
            if (!this.temManutencaoNosDias(carro.getId(), dia, dia)
                    && !this.daos.getCarroDAO().existeLocacaoOuAlocacaoDoCarroNoPeriodo(carro.getId(), inicio, fim)) {
                EstacaoServico estacao = estacoes.get(0);
                Manutencao revisao = new Manutencao();
                revisao.setCarroId(carro.getId());
                revisao.setEstacaoServicoId(estacao.getId());
                revisao.setTipo(TipoManutencao.REVISAO);
                revisao.setStatus(StatusManutencao.AGENDADA);
                revisao.setInicioPrevisto(inicio);
                revisao.setFimPrevisto(fim);
                revisao.setKmProgramado(kmProgramado);
                String descricao = "Carro " + carro + ": bloqueado para revisão em " + dia.format(DATA)
                        + " na estação " + estacao.getNome() + ".";
                this.emTransacao(() -> {
                    this.daos.getManutencaoDAO().inserir(revisao);
                    this.auditar("AGENDAMENTO_REVISAO_PERIODICA", "manutencao", revisao.getId(), descricao);
                });
                return descricao;
            }
            dia = proximoDiaUtil(dia);
        }
        return "Carro " + carro + ": revisão vencida, mas não há dia livre nos próximos " + DIAS_PROCURA_AGENDA
                + " dias úteis; agende manualmente.";
    }

    /**
     * Obtém primeiro dia de segunda a sexta posterior à data.
     *
     * @param dia data de partida
     * @return primeiro dia de segunda a sexta posterior à data
     */
    private static LocalDate proximoDiaUtil(LocalDate dia) {
        LocalDate proximo = dia.plusDays(1);
        while (proximo.getDayOfWeek() == DayOfWeek.SATURDAY || proximo.getDayOfWeek() == DayOfWeek.SUNDAY) {
            proximo = proximo.plusDays(1);
        }
        return proximo;
    }

    /**
     * Verifica se o carro já tem manutenção agendada ou em andamento em algum dia do
     * intervalo (uma manutenção por carro por dia). Para manutenção em
     * andamento que já passou do término previsto, considera-se que ela ocupa até hoje.
     *
     * @param carroId      carro
     * @param primeiroDia  primeiro dia do serviço
     * @param ultimoDia    último dia do serviço
     * @return {@code true} se há conflito
     */
    private boolean temManutencaoNosDias(Long carroId, LocalDate primeiroDia, LocalDate ultimoDia) {
        for (Manutencao m : this.daos.getManutencaoDAO().listarPorCarro(carroId)) {
            if (!aberta(m)) {
                continue;
            }
            LocalDate inicio = m.getInicioPrevisto().toLocalDate();
            LocalDate fim = m.getFimPrevisto().toLocalDate();
            if (m.getStatus() == StatusManutencao.EM_ANDAMENTO && fim.isBefore(this.hoje())) {
                fim = this.hoje();
            }
            if (!inicio.isAfter(ultimoDia) && !fim.isBefore(primeiroDia)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Devolve o carro à disponibilidade se ele estava em manutenção e não há outra
     * manutenção em andamento.
     *
     * @param carro     carro da manutenção encerrada
     * @param ignorarId manutenção que acabou de ser encerrada
     * @return {@code true} se o status do carro foi alterado
     */
    private boolean liberarCarroSeSemServico(Carro carro, Long ignorarId) {
        if (carro.getStatus() != StatusCarro.EM_MANUTENCAO) {
            return false;
        }
        boolean outraEmAndamento = this.daos.getManutencaoDAO().listarPorCarro(carro.getId()).stream()
                .anyMatch(m -> m.getStatus() == StatusManutencao.EM_ANDAMENTO && !Objects.equals(m.getId(), ignorarId));
        if (outraEmAndamento) {
            return false;
        }
        carro.setStatus(StatusCarro.DISPONIVEL);
        return true;
    }

    /**
     * Verifica se a estação está ativa e atende a filial do carro.
     *
     * @param estacao estação de serviço
     * @param carro   carro a atender
     * @return {@code true} se a estação está ativa e atende a filial do carro
     */
    private boolean estacaoAtendeCarro(EstacaoServico estacao, Carro carro) {
        Long filialId = filialDoCarro(carro);
        return Boolean.TRUE.equals(estacao.getAtiva()) && filialId != null
                && this.daos.getEstacaoServicoDAO().listarAtivasQueAtendemFilial(filialId).stream()
                .anyMatch(e -> Objects.equals(e.getId(), estacao.getId()));
    }

    /**
     * Obtém primeira manutenção agendada ou em andamento do tipo, se houver.
     *
     * @param manutencoes manutenções do carro
     * @param tipo        tipo procurado
     * @return primeira manutenção agendada ou em andamento do tipo, se houver
     */
    private static Optional<Manutencao> pendente(List<Manutencao> manutencoes, TipoManutencao tipo) {
        return manutencoes.stream().filter(m -> m.getTipo() == tipo && aberta(m)).findFirst();
    }

    /**
     * Verifica se está agendada ou em andamento.
     *
     * @param manutencao manutenção
     * @return {@code true} se está agendada ou em andamento
     */
    private static boolean aberta(Manutencao manutencao) {
        return manutencao.getStatus() == StatusManutencao.AGENDADA || manutencao.getStatus() == StatusManutencao.EM_ANDAMENTO;
    }

    /**
     * Obtém filial onde o carro está ou, se estiver fora, a filial proprietária.
     *
     * @param carro carro
     * @return filial onde o carro está ou, se estiver fora, a filial proprietária
     */
    private static Long filialDoCarro(Carro carro) {
        return carro.getFilialPresencaId() != null ? carro.getFilialPresencaId() : carro.getFilialProprietariaId();
    }

    /**
     * Busca a manutenção.
     *
     * @param id manutenção
     * @return a manutenção
     */
    private Manutencao buscar(Long id) {
        exigir(id, "a manutenção");
        return this.daos.getManutencaoDAO().buscarPorId(id)
                .orElseThrow(() -> new RegraNegocioException("Manutenção não encontrada."));
    }

    /**
     * Busca o carro.
     *
     * @param id carro
     * @return o carro
     */
    private Carro buscarCarro(Long id) {
        return this.daos.getCarroDAO().buscarPorId(id)
                .orElseThrow(() -> new RegraNegocioException("Carro não encontrado."));
    }
}
