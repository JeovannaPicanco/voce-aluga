package br.cefet.vocealuga.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.cefet.vocealuga.model.dto.admin.Auditoria;
import br.cefet.vocealuga.model.dto.admin.FilialGrupoCota;
import br.cefet.vocealuga.model.dto.enums.OrigemCarro;
import br.cefet.vocealuga.model.dto.enums.PapelFuncionario;
import br.cefet.vocealuga.model.dto.enums.StatusAlocacao;
import br.cefet.vocealuga.model.dto.enums.StatusCarro;
import br.cefet.vocealuga.model.dto.enums.StatusLocacao;
import br.cefet.vocealuga.model.dto.enums.StatusManutencao;
import br.cefet.vocealuga.model.dto.enums.StatusReserva;
import br.cefet.vocealuga.model.dto.enums.TipoAlocacao;
import br.cefet.vocealuga.model.dto.enums.TipoManutencao;
import br.cefet.vocealuga.model.dto.enums.TipoTransferencia;
import br.cefet.vocealuga.model.dto.finance.ClienteFidelidade;
import br.cefet.vocealuga.model.dto.fleet.Carro;
import br.cefet.vocealuga.model.dto.fleet.GrupoCarro;
import br.cefet.vocealuga.model.dto.fleet.LocacaoCarroConcorrente;
import br.cefet.vocealuga.model.dto.fleet.LocadoraExterna;
import br.cefet.vocealuga.model.dto.fleet.Manutencao;
import br.cefet.vocealuga.model.dto.fleet.ModeloCarro;
import br.cefet.vocealuga.model.dto.fleet.TransferenciaCarro;
import br.cefet.vocealuga.model.dto.operation.RelatorioRotina;
import br.cefet.vocealuga.model.dto.rental.AlocacaoReserva;
import br.cefet.vocealuga.model.dto.rental.Locacao;
import br.cefet.vocealuga.model.dto.rental.Reserva;
import br.cefet.vocealuga.model.shared.RegraNegocioException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * Testes de {@link AlocacaoModel}: alocação diária (diagrama 03) e regras extremas
 * do gerente (adiamento e carro de concorrente).
 */
class AlocacaoModelTest {

    /** Dia seguinte ao instante fixo dos testes. */
    private static final LocalDate AMANHA = Cenario.AGORA.toLocalDate().plusDays(1);
    /** Retirada prevista usada nas reservas dos testes. */
    private static final LocalDateTime RETIRADA = AMANHA.atTime(10, 0);
    /** Devolução prevista usada nos testes. */
    private static final LocalDateTime DEVOLUCAO = AMANHA.plusDays(3).atTime(10, 0);

    /** Ambiente com DAOs simulados. */
    private Cenario cenario;
    /** Model em teste. */
    private AlocacaoModel model;
    /** Grupos cadastrados no DAO simulado, por ordem de upgrade. */
    private final List<GrupoCarro> grupos = new ArrayList<>();

    /**
     * Monta o cenário com os DAOs simulados antes de cada teste.
     */
    @BeforeEach
    void preparar() {
    /** Ambiente com DAOs simulados. */
        cenario = new Cenario();
    /** Model em teste. */
        model = new AlocacaoModel(cenario.daos, cenario.relogio, cenario.sessao);
        grupos.add(grupo(1L, "A"));
        grupos.add(grupo(2L, "B"));
        grupos.add(grupo(3L, "C"));
        when(cenario.grupoCarroDAO.listarPorOrdemUpgrade()).thenReturn(grupos);
        for (GrupoCarro grupo : grupos) {
            when(cenario.grupoCarroDAO.buscarPorId(grupo.getId())).thenReturn(Optional.of(grupo));
            definirCota(grupo.getId(), 2);
            ModeloCarro modelo = new ModeloCarro();
            modelo.setId(grupo.getId() * 10);
            modelo.setGrupoCarroId(grupo.getId());
            modelo.setNome("Modelo " + grupo.getCodigo());
            when(cenario.modeloCarroDAO.buscarPorId(modelo.getId())).thenReturn(Optional.of(modelo));
        }
        when(cenario.clienteFidelidadeDAO.buscarAtivaPorCliente(any())).thenReturn(Optional.empty());
    }

    /**
     * Cria um grupo com ordem de upgrade igual ao identificador.
     *
     * @param id     identificador e ordem de upgrade
     * @param codigo código do grupo
     * @return grupo montado
     */
    private static GrupoCarro grupo(Long id, String codigo) {
        GrupoCarro grupo = new GrupoCarro();
        grupo.setId(id);
        grupo.setCodigo(codigo);
        grupo.setOrdemUpgrade(id.intValue());
        return grupo;
    }

    /**
     * Define a cota do grupo na filial 1.
     *
     * @param grupoId grupo
     * @param cota    quantidade alvo
     */
    private void definirCota(Long grupoId, int cota) {
        FilialGrupoCota registro = new FilialGrupoCota();
        registro.setFilialId(1L);
        registro.setGrupoCarroId(grupoId);
        registro.setCota(cota);
        when(cenario.filialGrupoCotaDAO.buscar(1L, grupoId)).thenReturn(Optional.of(registro));
    }

    /**
     * Cria um carro próprio disponível.
     *
     * @param id       identificador do carro e do modelo
     * @param grupoId  grupo do modelo
     * @param filialId filial proprietária e de presença
     * @param km       quilometragem atual
     * @return carro montado
     */
    private static Carro carro(Long id, Long grupoId, Long filialId, int km) {
        Carro carro = new Carro();
        carro.setId(id);
        carro.setModeloCarroId(grupoId * 10);
        carro.setPlaca("CAR" + id);
        carro.setOrigem(OrigemCarro.PROPRIO);
        carro.setFilialProprietariaId(filialId);
        carro.setFilialPresencaId(filialId);
        carro.setQuilometragemAtual(km);
        carro.setStatus(StatusCarro.DISPONIVEL);
        return carro;
    }

    /**
     * Cria uma reserva confirmada na filial 1.
     *
     * @param id        identificador
     * @param grupoId   grupo reservado
     * @param retirada  retirada prevista
     * @param devolucao devolução prevista
     * @return reserva montada
     */
    private Reserva reserva(Long id, Long grupoId, LocalDateTime retirada, LocalDateTime devolucao) {
        Reserva reserva = new Reserva();
        reserva.setId(id);
        reserva.setClienteId(id * 100);
        reserva.setFilialRetiradaId(1L);
        reserva.setFilialDevolucaoPrevistaId(1L);
        reserva.setGrupoCarroId(grupoId);
        reserva.setRetiradaPrevista(retirada);
        reserva.setDevolucaoPrevista(devolucao);
        reserva.setStatus(StatusReserva.CONFIRMADA);
        when(cenario.reservaDAO.buscarPorId(id)).thenReturn(Optional.of(reserva));
        return reserva;
    }

    /**
     * Faz o DAO devolver as reservas confirmadas informadas.
     *
     * @param reservas reservas da data
     */
    private void confirmadas(Reserva... reservas) {
        when(cenario.reservaDAO.listarPorStatus(StatusReserva.CONFIRMADA)).thenReturn(List.of(reservas));
    }

    /**
     * Faz o DAO devolver os carros livres de um grupo na filial e período.
     *
     * @param filialId filial de presença
     * @param grupoId  grupo
     * @param inicio   início do período
     * @param fim      fim do período
     * @param carros   carros livres
     */
    private void livres(Long filialId, Long grupoId, LocalDateTime inicio, LocalDateTime fim, Carro... carros) {
        when(cenario.carroDAO.listarLivres(filialId, grupoId, inicio, fim)).thenReturn(List.of(carros));
    }

    /**
     * @param quantidade número de inserções esperadas
     * @return alocações gravadas, na ordem
     */
    private List<AlocacaoReserva> alocacoesInseridas(int quantidade) {
        ArgumentCaptor<AlocacaoReserva> captor = ArgumentCaptor.forClass(AlocacaoReserva.class);
        verify(cenario.alocacaoReservaDAO, times(quantidade)).inserir(captor.capture());
        return captor.getAllValues();
    }

    /**
     * Aloca carro do modelo solicitado, marca reserva alocada e carro reservado.
     */
    @Test
    @DisplayName("CT-ALO-01: aloca carro do modelo solicitado, marca reserva alocada e carro reservado")
    void alocaModeloSolicitado() {
        Reserva reserva = reserva(1L, 1L, RETIRADA, DEVOLUCAO);
        reserva.setModeloCarroId(10L);
        Carro outroModelo = carro(5L, 1L, 1L, 1000);
        outroModelo.setModeloCarroId(11L);
        Carro doModelo = carro(6L, 1L, 1L, 3000);
        livres(1L, 1L, RETIRADA, DEVOLUCAO, outroModelo, doModelo, carro(7L, 1L, 1L, 5000));
        confirmadas(reserva);

        RelatorioRotina relatorio = model.executarAlocacao(AMANHA);

        AlocacaoReserva alocacao = alocacoesInseridas(1).get(0);
        assertEquals(6L, alocacao.getCarroId());
        assertEquals(TipoAlocacao.NORMAL, alocacao.getTipo());
        assertEquals(StatusAlocacao.ATIVA, alocacao.getStatus());
        assertEquals(2L, alocacao.getFuncionarioId());
        assertEquals(StatusReserva.ALOCADA, reserva.getStatus());
        assertEquals(StatusCarro.RESERVADO, doModelo.getStatus());
        assertEquals(1, relatorio.getLinhas().size());
    }

    /**
     * Sem o modelo solicitado, aloca carro do grupo com menor quilometragem (RN02).
     */
    @Test
    @DisplayName("CT-ALO-02: sem o modelo solicitado, aloca carro do grupo com menor quilometragem (RN02)")
    void alocaGrupoMenorKm() {
        Reserva reserva = reserva(1L, 1L, RETIRADA, DEVOLUCAO);
        reserva.setModeloCarroId(99L);
        livres(1L, 1L, RETIRADA, DEVOLUCAO, carro(5L, 1L, 1L, 1000), carro(6L, 1L, 1L, 3000));
        confirmadas(reserva);

        model.executarAlocacao(AMANHA);

        AlocacaoReserva alocacao = alocacoesInseridas(1).get(0);
        assertEquals(5L, alocacao.getCarroId());
        assertEquals(TipoAlocacao.NORMAL, alocacao.getTipo());
    }

    /**
     * Preserva a parcela para locação imediata e faz upgrade gratuito (RN03, RN05).
     */
    @Test
    @DisplayName("CT-ALO-03: preserva a parcela para locação imediata e faz upgrade gratuito (RN03, RN05)")
    void preservaParcelaImediataEFazUpgrade() {
        Reserva reserva = reserva(1L, 1L, RETIRADA, DEVOLUCAO);
        livres(1L, 1L, RETIRADA, DEVOLUCAO, carro(5L, 1L, 1L, 1000));
        livres(1L, 2L, RETIRADA, DEVOLUCAO, carro(8L, 2L, 1L, 2000), carro(9L, 2L, 1L, 4000));
        confirmadas(reserva);

        RelatorioRotina relatorio = model.executarAlocacao(AMANHA);

        AlocacaoReserva alocacao = alocacoesInseridas(1).get(0);
        assertEquals(8L, alocacao.getCarroId());
        assertEquals(TipoAlocacao.UPGRADE, alocacao.getTipo());
        assertTrue(relatorio.getLinhas().get(0).contains("upgrade gratuito"));
    }

    /**
     * Sem upgrade possível, usa carro da parcela de locação imediata como exceção.
     */
    @Test
    @DisplayName("CT-ALO-04: sem upgrade possível, usa carro da parcela de locação imediata como exceção")
    void usaParcelaImediata() {
        Reserva reserva = reserva(1L, 1L, RETIRADA, DEVOLUCAO);
        livres(1L, 1L, RETIRADA, DEVOLUCAO, carro(5L, 1L, 1L, 1000));
        livres(1L, 2L, RETIRADA, DEVOLUCAO, carro(8L, 2L, 1L, 2000));
        confirmadas(reserva);

        model.executarAlocacao(AMANHA);

        AlocacaoReserva alocacao = alocacoesInseridas(1).get(0);
        assertEquals(5L, alocacao.getCarroId());
        assertEquals(TipoAlocacao.EXCECAO, alocacao.getTipo());
    }

    /**
     * Upgrade em cascata realoca outra reserva para grupo mais alto e usa o carro liberado (RF14).
     */
    @Test
    @DisplayName("CT-ALO-05: upgrade em cascata realoca outra reserva para grupo mais alto e usa o carro liberado (RF14)")
    void upgradeEmCascata() {
        Reserva atual = reserva(1L, 1L, RETIRADA, DEVOLUCAO);
        LocalDateTime retiradaOutra = RETIRADA.minusDays(1);
        Reserva outra = reserva(2L, 2L, retiradaOutra, RETIRADA.plusDays(1));
        outra.setStatus(StatusReserva.ALOCADA);
        Carro intermediario = carro(8L, 2L, 1L, 2000);
        intermediario.setStatus(StatusCarro.RESERVADO);
        AlocacaoReserva alocacaoOutra = new AlocacaoReserva();
        alocacaoOutra.setReservaId(2L);
        alocacaoOutra.setCarroId(8L);
        alocacaoOutra.setStatus(StatusAlocacao.ATIVA);
        when(cenario.reservaDAO.listarPorStatus(StatusReserva.ALOCADA)).thenReturn(List.of(outra));
        when(cenario.alocacaoReservaDAO.buscarAtivaPorReserva(2L)).thenReturn(Optional.of(alocacaoOutra));
        when(cenario.carroDAO.buscarPorId(8L)).thenReturn(Optional.of(intermediario));
        when(cenario.carroDAO.estaLivreIgnorandoReserva(8L, 2L, RETIRADA, DEVOLUCAO)).thenReturn(true);
        Carro maisAlto = carro(12L, 3L, 1L, 500);
        livres(1L, 3L, retiradaOutra, RETIRADA.plusDays(1), maisAlto, carro(13L, 3L, 1L, 900));
        confirmadas(atual);

        RelatorioRotina relatorio = model.executarAlocacao(AMANHA);

        assertEquals(StatusAlocacao.SUBSTITUIDA, alocacaoOutra.getStatus());
        List<AlocacaoReserva> novas = alocacoesInseridas(2);
        assertEquals(2L, novas.get(0).getReservaId());
        assertEquals(12L, novas.get(0).getCarroId());
        assertEquals(TipoAlocacao.UPGRADE, novas.get(0).getTipo());
        assertEquals(1L, novas.get(1).getReservaId());
        assertEquals(8L, novas.get(1).getCarroId());
        assertEquals(TipoAlocacao.UPGRADE, novas.get(1).getTipo());
        assertEquals(StatusReserva.ALOCADA, atual.getStatus());
        assertTrue(relatorio.getLinhas().get(0).contains("cascata"));
    }

    /**
     * Sem carro do grupo nem superior, faz downgrade para grupo inferior (RN06).
     */
    @Test
    @DisplayName("CT-ALO-06: sem carro do grupo nem superior, faz downgrade para grupo inferior (RN06)")
    void downgrade() {
        Reserva reserva = reserva(1L, 2L, RETIRADA, DEVOLUCAO);
        livres(1L, 1L, RETIRADA, DEVOLUCAO, carro(5L, 1L, 1L, 1000), carro(6L, 1L, 1L, 2000));
        confirmadas(reserva);

        model.executarAlocacao(AMANHA);

        AlocacaoReserva alocacao = alocacoesInseridas(1).get(0);
        assertEquals(5L, alocacao.getCarroId());
        assertEquals(TipoAlocacao.DOWNGRADE, alocacao.getTipo());
    }

    /**
     * Com carro livre em outra filial e tempo de preparo, apenas sugere a transferência,
     * que depende da aprovação do gerente da filial proprietária (RN08, RN13, RF16).
     */
    @Test
    @DisplayName("CT-ALO-07: com carro em outra filial e tempo de preparo, só sugere a transferência (RN08, RN13, RF16)")
    void carroDeOutraFilial() {
        Reserva reserva = reserva(1L, 1L, RETIRADA, DEVOLUCAO);
        Carro deFora = carro(20L, 1L, 2L, 1500);
        livres(null, 1L, RETIRADA, DEVOLUCAO, deFora);
        confirmadas(reserva);

        RelatorioRotina relatorio = model.executarAlocacao(AMANHA);

        verify(cenario.transferenciaCarroDAO, never()).inserir(any());
        verify(cenario.alocacaoReservaDAO, never()).inserir(any());
        assertEquals(2L, deFora.getFilialProprietariaId());
        assertEquals(2L, deFora.getFilialPresencaId());
        assertEquals(StatusReserva.CONFIRMADA, reserva.getStatus());
        assertTrue(relatorio.getLinhas().stream().anyMatch(l -> l.contains("Solicite a transferência")));
    }

    /**
     * Não usa carro de outra filial sem o tempo mínimo de preparo (RN08).
     */
    @Test
    @DisplayName("CT-ALO-08: não usa carro de outra filial sem o tempo mínimo de preparo (RN08)")
    void outraFilialSemTempoDePreparo() {
        LocalDateTime retiradaProxima = Cenario.AGORA.plusHours(3);
        Reserva reserva = reserva(1L, 1L, retiradaProxima, DEVOLUCAO);
        livres(null, 1L, retiradaProxima, DEVOLUCAO, carro(20L, 1L, 2L, 1500));
        confirmadas(reserva);

        model.executarAlocacao(Cenario.AGORA.toLocalDate());

        verify(cenario.transferenciaCarroDAO, never()).inserir(any());
        verify(cenario.alocacaoReservaDAO, never()).inserir(any());
        assertEquals(StatusReserva.CONFIRMADA, reserva.getStatus());
    }

    /**
     * @param carroId carro
     * @return revisão agendada para o dia seguinte ao instante dos testes
     */
    private Manutencao revisaoAgendada(Long carroId) {
        Manutencao revisao = new Manutencao();
        revisao.setId(30L);
        revisao.setCarroId(carroId);
        revisao.setTipo(TipoManutencao.REVISAO);
        revisao.setStatus(StatusManutencao.AGENDADA);
        revisao.setInicioPrevisto(RETIRADA.plusDays(1));
        revisao.setFimPrevisto(RETIRADA.plusDays(1).plusHours(8));
        return revisao;
    }

    /**
     * @param km quilometragem registrada na revisão
     * @return revisão concluída há um mês
     */
    private Manutencao ultimaRevisao(int km) {
        Manutencao revisao = new Manutencao();
        revisao.setTipo(TipoManutencao.REVISAO);
        revisao.setStatus(StatusManutencao.CONCLUIDA);
        revisao.setKmExecucao(km);
        revisao.setFimPrevisto(Cenario.AGORA.minusMonths(1));
        revisao.setFimReal(Cenario.AGORA.minusMonths(1));
        return revisao;
    }

    /**
     * Usa carro com revisão agendada dentro da tolerância e adia a revisão (RN07, RN30).
     */
    @Test
    @DisplayName("CT-ALO-09: usa carro com revisão agendada dentro da tolerância e adia a revisão (RN07, RN30)")
    void usaCarroComRevisaoAdiavel() {
        LocalDateTime retiradaProxima = Cenario.AGORA.plusHours(3);
        Reserva reserva = reserva(1L, 1L, retiradaProxima, DEVOLUCAO);
        Carro carro = carro(25L, 1L, 1L, 15000);
        Manutencao revisao = revisaoAgendada(25L);
        when(cenario.carroDAO.listarImpedidosSomentePorRevisaoAgendada(1L, 1L, retiradaProxima, DEVOLUCAO)).thenReturn(List.of(carro));
        when(cenario.manutencaoDAO.listarRevisoesAgendadasDoCarroNoPeriodo(25L, retiradaProxima, DEVOLUCAO)).thenReturn(List.of(revisao));
        when(cenario.manutencaoDAO.buscarUltimaRevisaoConcluida(25L)).thenReturn(Optional.of(ultimaRevisao(5000)));
        confirmadas(reserva);

        model.executarAlocacao(Cenario.AGORA.toLocalDate());

        assertEquals(DEVOLUCAO.plusHours(1), revisao.getInicioPrevisto());
        assertEquals(DEVOLUCAO.plusHours(9), revisao.getFimPrevisto());
        verify(cenario.manutencaoDAO).atualizar(revisao);
        AlocacaoReserva alocacao = alocacoesInseridas(1).get(0);
        assertEquals(25L, alocacao.getCarroId());
        assertEquals(TipoAlocacao.EXCECAO, alocacao.getTipo());
    }

    /**
     * Não usa carro cuja quilometragem passaria da tolerância de revisão (RN30).
     */
    @Test
    @DisplayName("CT-ALO-10: não usa carro cuja quilometragem passaria da tolerância de revisão (RN30)")
    void naoUsaCarroForaDaToleranciaDeRevisao() {
        LocalDateTime retiradaProxima = Cenario.AGORA.plusHours(3);
        Reserva reserva = reserva(1L, 1L, retiradaProxima, DEVOLUCAO);
        Carro carro = carro(25L, 1L, 1L, 17000);
        Manutencao revisao = revisaoAgendada(25L);
        LocalDateTime inicioOriginal = revisao.getInicioPrevisto();
        when(cenario.carroDAO.listarImpedidosSomentePorRevisaoAgendada(1L, 1L, retiradaProxima, DEVOLUCAO)).thenReturn(List.of(carro));
        when(cenario.manutencaoDAO.listarRevisoesAgendadasDoCarroNoPeriodo(25L, retiradaProxima, DEVOLUCAO)).thenReturn(List.of(revisao));
        when(cenario.manutencaoDAO.buscarUltimaRevisaoConcluida(25L)).thenReturn(Optional.of(ultimaRevisao(5000)));
        confirmadas(reserva);

        model.executarAlocacao(Cenario.AGORA.toLocalDate());

        assertEquals(inicioOriginal, revisao.getInicioPrevisto());
        verify(cenario.manutencaoDAO, never()).atualizar(any());
        verify(cenario.alocacaoReservaDAO, never()).inserir(any());
    }

    /**
     * Sem nenhuma opção, mantém a reserva confirmada e pede decisão do gerente.
     */
    @Test
    @DisplayName("CT-ALO-11: sem nenhuma opção, mantém a reserva confirmada e pede decisão do gerente")
    void semOpcaoExigeGerente() {
        Reserva reserva = reserva(1L, 1L, RETIRADA, DEVOLUCAO);
        confirmadas(reserva);

        RelatorioRotina relatorio = model.executarAlocacao(AMANHA);

        assertEquals(StatusReserva.CONFIRMADA, reserva.getStatus());
        verify(cenario.alocacaoReservaDAO, never()).inserir(any());
        assertTrue(relatorio.getLinhas().get(0).contains("decisão do gerente"));
    }

    /**
     * Cliente fidelizado é atendido antes, mesmo com retirada mais tarde (RF29, RN04).
     */
    @Test
    @DisplayName("CT-ALO-12: cliente fidelizado é atendido antes, mesmo com retirada mais tarde (RF29, RN04)")
    void prioridadeFidelizado() {
        Reserva comum = reserva(1L, 1L, RETIRADA, DEVOLUCAO);
        Reserva fiel = reserva(2L, 1L, RETIRADA.plusHours(4), DEVOLUCAO);
        when(cenario.clienteFidelidadeDAO.buscarAtivaPorCliente(200L)).thenReturn(Optional.of(new ClienteFidelidade()));
        livres(1L, 1L, RETIRADA, DEVOLUCAO, carro(5L, 1L, 1L, 1000), carro(6L, 1L, 1L, 2000));
        livres(1L, 1L, RETIRADA.plusHours(4), DEVOLUCAO, carro(5L, 1L, 1L, 1000), carro(6L, 1L, 1L, 2000));
        confirmadas(comum, fiel);

        RelatorioRotina relatorio = model.executarAlocacao(AMANHA);

        List<AlocacaoReserva> alocacoes = alocacoesInseridas(2);
        assertEquals(2L, alocacoes.get(0).getReservaId());
        assertEquals(1L, alocacoes.get(1).getReservaId());
        assertTrue(relatorio.getLinhas().get(0).startsWith("Reserva #2"));
    }

    /**
     * Lista sem carro apenas as reservas confirmadas com retirada na data.
     */
    @Test
    @DisplayName("CT-ALO-13: lista sem carro apenas as reservas confirmadas com retirada na data")
    void listaReservasSemCarroDaData() {
        Reserva doDia = reserva(1L, 1L, RETIRADA, DEVOLUCAO);
        Reserva outroDia = reserva(2L, 1L, RETIRADA.plusDays(1), DEVOLUCAO);
        confirmadas(doDia, outroDia);

        assertEquals(List.of(doDia), model.listarReservasSemCarro(AMANHA));
    }

    /**
     * Gerente adia a retirada e o horário anterior fica na auditoria.
     */
    @Test
    @DisplayName("CT-ALO-14: gerente adia a retirada e o horário anterior fica na auditoria")
    void adiaRetirada() {
        cenario.entrarComo(PapelFuncionario.GERENTE);
        Reserva reserva = reserva(1L, 1L, RETIRADA, DEVOLUCAO);

        model.adiarRetirada(1L, RETIRADA.plusDays(1));

        assertEquals(RETIRADA.plusDays(1), reserva.getRetiradaPrevista());
        verify(cenario.reservaDAO).atualizar(reserva);
        ArgumentCaptor<Auditoria> auditoria = ArgumentCaptor.forClass(Auditoria.class);
        verify(cenario.auditoriaDAO).inserir(auditoria.capture());
        assertTrue(auditoria.getValue().getDetalhe().contains("Retirada anterior: 11/03/2025 10:00"));
    }

    /**
     * Agente não pode adiar retirada (RNF02).
     */
    @Test
    @DisplayName("CT-ALO-15: agente não pode adiar retirada (RNF02)")
    void agenteNaoAdia() {
        reserva(1L, 1L, RETIRADA, DEVOLUCAO);

        assertThrows(RegraNegocioException.class, () -> model.adiarRetirada(1L, RETIRADA.plusDays(1)));

        verify(cenario.reservaDAO, never()).atualizar(any());
    }

    /**
     * Recusa adiamento para depois da devolução ou antes da retirada atual.
     */
    @Test
    @DisplayName("CT-ALO-16: recusa adiamento para depois da devolução ou antes da retirada atual")
    void recusaAdiamentoInvalido() {
        cenario.entrarComo(PapelFuncionario.GERENTE);
        reserva(1L, 1L, RETIRADA, DEVOLUCAO);

        assertThrows(RegraNegocioException.class, () -> model.adiarRetirada(1L, DEVOLUCAO));
        assertThrows(RegraNegocioException.class, () -> model.adiarRetirada(1L, RETIRADA.minusHours(1)));

        verify(cenario.reservaDAO, never()).atualizar(any());
    }

    /**
     * Regras extremas só se aplicam a reserva confirmada sem carro.
     */
    @Test
    @DisplayName("CT-ALO-17: regras extremas só se aplicam a reserva confirmada sem carro")
    void regraExtremaExigeReservaSemCarro() {
        cenario.entrarComo(PapelFuncionario.GERENTE);
        reserva(1L, 1L, RETIRADA, DEVOLUCAO).setStatus(StatusReserva.ALOCADA);

        assertThrows(RegraNegocioException.class, () -> model.adiarRetirada(1L, RETIRADA.plusHours(2)));
        assertThrows(RegraNegocioException.class,
                () -> model.atenderComConcorrente(1L, 1L, 10L, "ABC1D23", BigDecimal.TEN));
    }

    /**
     * Prepara reserva sem carro, locadora e modelo para os testes de carro de concorrente.
     */
    private void prepararConcorrente() {
        cenario.entrarComo(PapelFuncionario.GERENTE);
        LocadoraExterna locadora = new LocadoraExterna();
        locadora.setId(1L);
        locadora.setNome("Rival");
        when(cenario.locadoraExternaDAO.buscarPorId(1L)).thenReturn(Optional.of(locadora));
        when(cenario.carroDAO.buscarPorPlaca(any())).thenReturn(Optional.empty());
        doAnswer(chamada -> {
            chamada.<Carro>getArgument(0).setId(90L);
            return 90L;
        }).when(cenario.carroDAO).inserir(any());
        doAnswer(chamada -> {
            chamada.<Locacao>getArgument(0).setId(70L);
            return 70L;
        }).when(cenario.locacaoDAO).inserir(any());
    }

    /**
     * Gerente atende reserva com carro de concorrente (RN09, RF17).
     */
    @Test
    @DisplayName("CT-ALO-18: gerente atende reserva com carro de concorrente (RN09, RF17)")
    void atendeComConcorrente() {
        prepararConcorrente();
        Reserva reserva = reserva(1L, 2L, RETIRADA, DEVOLUCAO);

        model.atenderComConcorrente(1L, 1L, 30L, "abc1d23", new BigDecimal("450"));

        ArgumentCaptor<Carro> carro = ArgumentCaptor.forClass(Carro.class);
        verify(cenario.carroDAO).inserir(carro.capture());
        assertEquals(OrigemCarro.CONCORRENTE, carro.getValue().getOrigem());
        assertNull(carro.getValue().getFilialProprietariaId());
        assertEquals(1L, carro.getValue().getFilialPresencaId());
        assertEquals("ABC1D23", carro.getValue().getPlaca());
        assertEquals(StatusCarro.RESERVADO, carro.getValue().getStatus());
        ArgumentCaptor<Locacao> locacao = ArgumentCaptor.forClass(Locacao.class);
        verify(cenario.locacaoDAO).inserir(locacao.capture());
        assertEquals(StatusLocacao.PROGRAMADA, locacao.getValue().getStatus());
        assertEquals(1L, locacao.getValue().getReservaId());
        assertEquals(RETIRADA, locacao.getValue().getRetiradaPrevista());
        ArgumentCaptor<LocacaoCarroConcorrente> contratacao = ArgumentCaptor.forClass(LocacaoCarroConcorrente.class);
        verify(cenario.locacaoCarroConcorrenteDAO).inserir(contratacao.capture());
        assertEquals(70L, contratacao.getValue().getLocacaoId());
        assertEquals(90L, contratacao.getValue().getCarroId());
        assertEquals(1L, contratacao.getValue().getGerenteId());
        assertEquals(Cenario.AGORA, contratacao.getValue().getContratadaEm());
        assertEquals(new BigDecimal("450.00"), contratacao.getValue().getValor());
        AlocacaoReserva alocacao = alocacoesInseridas(1).get(0);
        assertEquals(TipoAlocacao.EXCECAO, alocacao.getTipo());
        assertEquals(StatusReserva.ALOCADA, reserva.getStatus());
    }

    /**
     * Recusa carro de concorrente de grupo inferior ao reservado.
     */
    @Test
    @DisplayName("CT-ALO-19: recusa carro de concorrente de grupo inferior ao reservado")
    void recusaConcorrenteDeGrupoInferior() {
        prepararConcorrente();
        reserva(1L, 2L, RETIRADA, DEVOLUCAO);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> model.atenderComConcorrente(1L, 1L, 10L, "ABC1D23", null));

        assertTrue(erro.getMessage().contains("grupo"));
        verify(cenario.carroDAO, never()).inserir(any());
    }

    /**
     * Recusa carro de concorrente com placa já cadastrada.
     */
    @Test
    @DisplayName("CT-ALO-20: recusa carro de concorrente com placa já cadastrada")
    void recusaPlacaDuplicada() {
        prepararConcorrente();
        reserva(1L, 2L, RETIRADA, DEVOLUCAO);
        when(cenario.carroDAO.buscarPorPlaca("ABC1D23")).thenReturn(Optional.of(new Carro()));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> model.atenderComConcorrente(1L, 1L, 20L, "ABC1D23", null));

        assertTrue(erro.getMessage().contains("placa"));
        verify(cenario.carroDAO, never()).inserir(any());
    }
}
