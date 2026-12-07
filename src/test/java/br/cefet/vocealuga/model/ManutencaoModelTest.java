package br.cefet.vocealuga.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import br.cefet.vocealuga.model.shared.RegraNegocioException;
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
 * Testes de {@link ManutencaoModel}: agendamento de serviço (diagrama 09),
 * controle de duração (RF08) e manutenção periódica (diagrama 10, RN29, RN30).
 */
class ManutencaoModelTest {

    /** Ambiente com DAOs simulados. */
    private Cenario cenario;
    /** Model em teste. */
    private ManutencaoModel model;
    /** Carro usado nos testes. */
    private Carro carro;
    /** Estação de serviço que atende a filial do carro. */
    private EstacaoServico estacao;

    /**
     * Prepara um carro da filial 1, grupo 1, atendido pela estação 1, e deixa a
     * filial com carros livres suficientes (sem falta de carros).
     */
    @BeforeEach
    void preparar() {
    /** Ambiente com DAOs simulados. */
        cenario = new Cenario();
    /** Model em teste. */
        model = new ManutencaoModel(cenario.daos, cenario.relogio, cenario.sessao);
        carro = carro(10L, 6000, StatusCarro.DISPONIVEL);
        estacao = new EstacaoServico();
        estacao.setId(1L);
        estacao.setNome("Auto Center Centro");
        estacao.setAtiva(true);
        ModeloCarro modelo = new ModeloCarro();
        modelo.setId(1L);
        modelo.setGrupoCarroId(1L);
        when(cenario.carroDAO.buscarPorId(10L)).thenReturn(Optional.of(carro));
        when(cenario.carroDAO.listarTodos()).thenReturn(List.of(carro));
        when(cenario.estacaoServicoDAO.buscarPorId(1L)).thenReturn(Optional.of(estacao));
        when(cenario.estacaoServicoDAO.listarAtivasQueAtendemFilial(1L)).thenReturn(List.of(estacao));
        when(cenario.modeloCarroDAO.buscarPorId(1L)).thenReturn(Optional.of(modelo));
        when(cenario.carroDAO.listarLivres(eq(1L), eq(1L), any(), any()))
                .thenReturn(List.of(new Carro(), new Carro(), new Carro()));
    }

    /**
     * @param id     identificador
     * @param km     quilometragem atual
     * @param status situação do carro
     * @return carro próprio da filial 1
     */
    private static Carro carro(Long id, int km, StatusCarro status) {
        Carro c = new Carro();
        c.setId(id);
        c.setModeloCarroId(1L);
        c.setPlaca("RIO" + id);
        c.setOrigem(OrigemCarro.PROPRIO);
        c.setFilialProprietariaId(1L);
        c.setFilialPresencaId(1L);
        c.setQuilometragemAtual(km);
        c.setStatus(status);
        return c;
    }

    /**
     * Cria uma manutenção do carro 1 na estação 1.
     *
     * @param id     identificador
     * @param tipo   natureza do serviço
     * @param status andamento
     * @param inicio início previsto
     * @param fim    fim previsto
     * @return manutenção montada
     */
    private static Manutencao manutencao(Long id, TipoManutencao tipo, StatusManutencao status,
                                         LocalDateTime inicio, LocalDateTime fim) {
        Manutencao m = new Manutencao();
        m.setId(id);
        m.setCarroId(10L);
        m.setEstacaoServicoId(1L);
        m.setTipo(tipo);
        m.setStatus(status);
        m.setInicioPrevisto(inicio);
        m.setFimPrevisto(fim);
        return m;
    }

    /**
     * @param data dia em que a revisão terminou
     * @param km   quilometragem na revisão
     * @return revisão concluída do carro 1
     */
    private static Manutencao revisaoConcluida(LocalDate data, int km) {
        Manutencao m = manutencao(50L, TipoManutencao.REVISAO, StatusManutencao.CONCLUIDA,
                data.atTime(8, 0), data.atTime(17, 0));
        m.setInicioReal(data.atTime(8, 0));
        m.setFimReal(data.atTime(16, 0));
        m.setKmExecucao(km);
        return m;
    }

    /**
     * @return manutenção gravada no DAO simulado
     */
    private Manutencao capturarInserida() {
        ArgumentCaptor<Manutencao> captor = ArgumentCaptor.forClass(Manutencao.class);
        verify(cenario.manutencaoDAO).inserir(captor.capture());
        return captor.getValue();
    }

    /**
     * Agenda manutenção futura em estação que atende a filial do carro.
     */
    @Test
    @DisplayName("CT-MAN-01: agenda manutenção futura em estação que atende a filial do carro")
    void agendaManutencao() {
        LocalDateTime inicio = LocalDateTime.of(2025, 3, 12, 8, 0);

        Manutencao m = model.agendarManutencao(10L, 1L, TipoManutencao.CONSERTO, inicio, inicio.plusDays(1), null);

        assertEquals(StatusManutencao.AGENDADA, m.getStatus());
        verify(cenario.manutencaoDAO).inserir(m);
        verify(cenario.auditoriaDAO).inserir(any());
        assertEquals(StatusCarro.DISPONIVEL, carro.getStatus());
        verify(cenario.carroDAO, never()).atualizar(any());
    }

    /**
     * Recusa agendamento para carro inexistente.
     */
    @Test
    @DisplayName("CT-MAN-02: recusa agendamento para carro inexistente")
    void recusaCarroInexistente() {
        LocalDateTime inicio = LocalDateTime.of(2025, 3, 12, 8, 0);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> model.agendarManutencao(99L, 1L, TipoManutencao.REVISAO, inicio, inicio.plusHours(8), null));

        assertTrue(erro.getMessage().contains("inexistente"));
        verify(cenario.manutencaoDAO, never()).inserir(any());
    }

    /**
     * Recusa agendamento em estação que não atende a filial do carro.
     */
    @Test
    @DisplayName("CT-MAN-03: recusa agendamento em estação que não atende a filial do carro")
    void recusaEstacaoDeOutraFilial() {
        when(cenario.estacaoServicoDAO.listarAtivasQueAtendemFilial(1L)).thenReturn(List.of());
        LocalDateTime inicio = LocalDateTime.of(2025, 3, 12, 8, 0);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> model.agendarManutencao(10L, 1L, TipoManutencao.REVISAO, inicio, inicio.plusHours(8), null));

        assertTrue(erro.getMessage().contains("estação"));
        verify(cenario.manutencaoDAO, never()).inserir(any());
    }

    /**
     * Recusa agendamento em estação inativa.
     */
    @Test
    @DisplayName("CT-MAN-04: recusa agendamento em estação inativa")
    void recusaEstacaoInativa() {
        estacao.setAtiva(false);
        LocalDateTime inicio = LocalDateTime.of(2025, 3, 12, 8, 0);

        assertThrows(RegraNegocioException.class,
                () -> model.agendarManutencao(10L, 1L, TipoManutencao.REVISAO, inicio, inicio.plusHours(8), null));
        verify(cenario.manutencaoDAO, never()).inserir(any());
    }

    /**
     * Recusa segunda manutenção no mesmo dia, mesmo em horário diferente (RN18).
     */
    @Test
    @DisplayName("CT-MAN-05: recusa segunda manutenção no mesmo dia, mesmo em horário diferente (RN18)")
    void recusaConflitoNoMesmoDia() {
        when(cenario.manutencaoDAO.listarPorCarro(10L)).thenReturn(List.of(manutencao(5L, TipoManutencao.CONSERTO,
                StatusManutencao.AGENDADA, LocalDateTime.of(2025, 3, 11, 8, 0), LocalDateTime.of(2025, 3, 12, 9, 0))));
        LocalDateTime inicio = LocalDateTime.of(2025, 3, 12, 14, 0);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> model.agendarManutencao(10L, 1L, TipoManutencao.REVISAO, inicio, inicio.plusHours(3), null));

        assertTrue(erro.getMessage().contains("RN18"));
        verify(cenario.manutencaoDAO, never()).inserir(any());
    }

    /**
     * Recusa agendamento quando o carro tem locação ou reserva alocada no período.
     */
    @Test
    @DisplayName("CT-MAN-06: recusa agendamento quando o carro tem locação ou reserva alocada no período")
    void recusaCarroComprometido() {
        LocalDateTime inicio = LocalDateTime.of(2025, 3, 12, 8, 0);
        when(cenario.carroDAO.existeLocacaoOuAlocacaoDoCarroNoPeriodo(10L, inicio, inicio.plusHours(8))).thenReturn(true);

        assertThrows(RegraNegocioException.class,
                () -> model.agendarManutencao(10L, 1L, TipoManutencao.REVISAO, inicio, inicio.plusHours(8), null));
        verify(cenario.manutencaoDAO, never()).inserir(any());
    }

    /**
     * Recusa término previsto anterior ao início.
     */
    @Test
    @DisplayName("CT-MAN-07: recusa término previsto anterior ao início")
    void recusaPeriodoInvertido() {
        LocalDateTime inicio = LocalDateTime.of(2025, 3, 12, 8, 0);

        assertThrows(RegraNegocioException.class,
                () -> model.agendarManutencao(10L, 1L, TipoManutencao.REVISAO, inicio, inicio.minusHours(1), null));
    }

    /**
     * Serviço que começa hoje bloqueia o carro imediatamente.
     */
    @Test
    @DisplayName("CT-MAN-08: serviço que começa hoje bloqueia o carro imediatamente")
    void servicoDeHojeBloqueiaCarro() {
        LocalDateTime inicio = Cenario.AGORA.plusHours(1);

        model.agendarManutencao(10L, 1L, TipoManutencao.CONSERTO, inicio, inicio.plusHours(5), null);

        assertEquals(StatusCarro.EM_MANUTENCAO, carro.getStatus());
        verify(cenario.carroDAO).atualizar(carro);
    }

    /**
     * Inicia manutenção agendada registrando o início real.
     */
    @Test
    @DisplayName("CT-MAN-09: inicia manutenção agendada registrando o início real")
    void iniciaManutencao() {
        Manutencao m = manutencao(5L, TipoManutencao.REVISAO, StatusManutencao.AGENDADA,
                Cenario.AGORA, Cenario.AGORA.plusHours(8));
        when(cenario.manutencaoDAO.buscarPorId(5L)).thenReturn(Optional.of(m));

        model.iniciarManutencao(5L);

        assertEquals(StatusManutencao.EM_ANDAMENTO, m.getStatus());
        assertEquals(Cenario.AGORA, m.getInicioReal());
        assertEquals(StatusCarro.EM_MANUTENCAO, carro.getStatus());
    }

    /**
     * Conclui manutenção, atualiza quilometragem e libera o carro (RF08).
     */
    @Test
    @DisplayName("CT-MAN-10: conclui manutenção, atualiza quilometragem e libera o carro (RF08)")
    void concluiManutencao() {
        Manutencao m = manutencao(5L, TipoManutencao.REVISAO, StatusManutencao.EM_ANDAMENTO,
                Cenario.AGORA.minusHours(6), Cenario.AGORA);
        m.setInicioReal(Cenario.AGORA.minusHours(6));
        carro.setStatus(StatusCarro.EM_MANUTENCAO);
        when(cenario.manutencaoDAO.buscarPorId(5L)).thenReturn(Optional.of(m));
        when(cenario.manutencaoDAO.listarPorCarro(10L)).thenReturn(List.of(m));

        model.concluirManutencao(5L, 6020, Cenario.AGORA.minusHours(1));

        assertEquals(StatusManutencao.CONCLUIDA, m.getStatus());
        assertEquals(6020, m.getKmExecucao());
        assertEquals(Cenario.AGORA.minusHours(1), m.getFimReal());
        assertEquals(6020, carro.getQuilometragemAtual());
        assertEquals(StatusCarro.DISPONIVEL, carro.getStatus());
    }

    /**
     * Recusa conclusão com término anterior ao início real.
     */
    @Test
    @DisplayName("CT-MAN-11: recusa conclusão com término anterior ao início real")
    void recusaTerminoAntesDoInicio() {
        Manutencao m = manutencao(5L, TipoManutencao.REVISAO, StatusManutencao.EM_ANDAMENTO,
                Cenario.AGORA.minusHours(6), Cenario.AGORA);
        m.setInicioReal(Cenario.AGORA.minusHours(6));
        when(cenario.manutencaoDAO.buscarPorId(5L)).thenReturn(Optional.of(m));

        assertThrows(RegraNegocioException.class,
                () -> model.concluirManutencao(5L, 6020, Cenario.AGORA.minusHours(7)));
        verify(cenario.manutencaoDAO, never()).atualizar(any());
    }

    /**
     * Conclusão mantém o carro em manutenção se houver outra em andamento.
     */
    @Test
    @DisplayName("CT-MAN-12: conclusão mantém o carro em manutenção se houver outra em andamento")
    void mantemCarroComOutraManutencao() {
        Manutencao m = manutencao(5L, TipoManutencao.REVISAO, StatusManutencao.EM_ANDAMENTO,
                Cenario.AGORA.minusHours(6), Cenario.AGORA);
        m.setInicioReal(Cenario.AGORA.minusHours(6));
        Manutencao outra = manutencao(6L, TipoManutencao.CONSERTO, StatusManutencao.EM_ANDAMENTO,
                Cenario.AGORA.minusHours(6), Cenario.AGORA.plusDays(1));
        carro.setStatus(StatusCarro.EM_MANUTENCAO);
        when(cenario.manutencaoDAO.buscarPorId(5L)).thenReturn(Optional.of(m));
        when(cenario.manutencaoDAO.listarPorCarro(10L)).thenReturn(List.of(m, outra));

        model.concluirManutencao(5L, 5000, null);

        assertEquals(StatusCarro.EM_MANUTENCAO, carro.getStatus());
        assertEquals(6000, carro.getQuilometragemAtual());
    }

    /**
     * Cancela manutenção agendada e devolve o carro à disponibilidade.
     */
    @Test
    @DisplayName("CT-MAN-13: cancela manutenção agendada e devolve o carro à disponibilidade")
    void cancelaManutencao() {
        Manutencao m = manutencao(5L, TipoManutencao.CONSERTO, StatusManutencao.AGENDADA,
                Cenario.AGORA.plusHours(1), Cenario.AGORA.plusHours(5));
        carro.setStatus(StatusCarro.EM_MANUTENCAO);
        when(cenario.manutencaoDAO.buscarPorId(5L)).thenReturn(Optional.of(m));

        model.cancelarManutencao(5L);

        assertEquals(StatusManutencao.CANCELADA, m.getStatus());
        assertEquals(StatusCarro.DISPONIVEL, carro.getStatus());
        verify(cenario.carroDAO).atualizar(carro);
    }

    /**
     * Revisão vencida por tempo sem falta de carros é agendada no próximo dia útil (RN29).
     */
    @Test
    @DisplayName("CT-MAN-14: revisão vencida por tempo sem falta de carros é agendada no próximo dia útil (RN29)")
    void agendaRevisaoVencidaPorTempo() {
        when(cenario.manutencaoDAO.listarPorCarro(10L)).thenReturn(List.of(revisaoConcluida(LocalDate.of(2024, 11, 1), 5000)));

        RelatorioRotina relatorio = model.verificarManutencaoPeriodica();

        Manutencao revisao = capturarInserida();
        assertEquals(TipoManutencao.REVISAO, revisao.getTipo());
        assertEquals(StatusManutencao.AGENDADA, revisao.getStatus());
        assertEquals(LocalDateTime.of(2025, 3, 11, 8, 0), revisao.getInicioPrevisto());
        assertEquals(1L, revisao.getEstacaoServicoId());
        assertEquals(15000, revisao.getKmProgramado());
        assertTrue(relatorio.getLinhas().get(0).contains("bloqueado para revisão"));
    }

    /**
     * Com falta de carros e atraso dentro de 10%, a revisão é adiada (RN30).
     */
    @Test
    @DisplayName("CT-MAN-15: com falta de carros e atraso dentro de 10%, a revisão é adiada (RN30)")
    void adiaRevisaoDentroDaTolerancia() {
        carro.setQuilometragemAtual(15500);
        when(cenario.manutencaoDAO.listarPorCarro(10L)).thenReturn(List.of(revisaoConcluida(LocalDate.of(2024, 12, 1), 5000)));
        when(cenario.carroDAO.listarLivres(eq(1L), eq(1L), any(), any())).thenReturn(List.of());

        RelatorioRotina relatorio = model.verificarManutencaoPeriodica();

        verify(cenario.manutencaoDAO, never()).inserir(any());
        assertTrue(relatorio.getLinhas().get(0).contains("adiada dentro da tolerância"));
    }

    /**
     * Com falta de carros mas atraso acima de 10%, o carro é bloqueado para revisão (RN30).
     */
    @Test
    @DisplayName("CT-MAN-16: com falta de carros mas atraso acima de 10%, o carro é bloqueado para revisão (RN30)")
    void bloqueiaRevisaoForaDaTolerancia() {
        carro.setQuilometragemAtual(16500);
        when(cenario.manutencaoDAO.listarPorCarro(10L)).thenReturn(List.of(revisaoConcluida(LocalDate.of(2024, 12, 1), 5000)));
        when(cenario.carroDAO.listarLivres(eq(1L), eq(1L), any(), any())).thenReturn(List.of());

        RelatorioRotina relatorio = model.verificarManutencaoPeriodica();

        assertEquals(TipoManutencao.REVISAO, capturarInserida().getTipo());
        assertTrue(relatorio.getLinhas().get(0).contains("bloqueado para revisão"));
    }

    /**
     * Carro com revisão em dia mantém controle normal, sem agendamento.
     */
    @Test
    @DisplayName("CT-MAN-17: carro com revisão em dia mantém controle normal, sem agendamento")
    void carroEmDiaNaoGeraAcao() {
        when(cenario.manutencaoDAO.listarPorCarro(10L)).thenReturn(List.of(revisaoConcluida(LocalDate.of(2025, 2, 1), 5000)));

        RelatorioRotina relatorio = model.verificarManutencaoPeriodica();

        verify(cenario.manutencaoDAO, never()).inserir(any());
        assertTrue(relatorio.getLinhas().isEmpty());
    }

    /**
     * Carro com conserto pendente aparece bloqueado para locação.
     */
    @Test
    @DisplayName("CT-MAN-18: carro com conserto pendente aparece bloqueado para locação")
    void consertoPendenteBloqueiaCarro() {
        List<Manutencao> manutencoes = new ArrayList<>();
        manutencoes.add(revisaoConcluida(LocalDate.of(2025, 2, 1), 5000));
        manutencoes.add(manutencao(7L, TipoManutencao.CONSERTO, StatusManutencao.EM_ANDAMENTO,
                Cenario.AGORA.minusDays(1), Cenario.AGORA.plusDays(1)));
        when(cenario.manutencaoDAO.listarPorCarro(10L)).thenReturn(manutencoes);

        RelatorioRotina relatorio = model.verificarManutencaoPeriodica();

        assertEquals(1, relatorio.getLinhas().size());
        assertTrue(relatorio.getLinhas().get(0).contains("conserto pendente"));
    }

    /**
     * Sem revisão anterior, a referência é a data de compra e o km zero.
     */
    @Test
    @DisplayName("CT-MAN-19: sem revisão anterior, a referência é a data de compra e o km zero")
    void usaDataDeCompraComoReferencia() {
        carro.setQuilometragemAtual(2000);
        CompraCarro compra = new CompraCarro();
        compra.setCompradoEm(LocalDate.of(2024, 10, 1));
        when(cenario.compraCarroDAO.buscarPorCarro(10L)).thenReturn(Optional.of(compra));

        SituacaoRevisaoCarro situacao = model.listarSituacaoRevisao().get(0);
        model.verificarManutencaoPeriodica();

        assertEquals("Compra", situacao.getOrigemReferencia());
        assertEquals(LocalDate.of(2025, 1, 1), situacao.getProximaData());
        assertEquals(8000, situacao.getKmRestantes());
        assertEquals("Revisão vencida", situacao.getDescricao());
        assertEquals(10000, capturarInserida().getKmProgramado());
    }

    /**
     * Revisão automática pula o dia em que o carro já tem manutenção (RN18).
     */
    @Test
    @DisplayName("CT-MAN-20: revisão automática pula o dia em que o carro já tem manutenção (RN18)")
    void revisaoAutomaticaRespeitaUmaPorDia() {
        List<Manutencao> manutencoes = List.of(revisaoConcluida(LocalDate.of(2024, 11, 1), 5000),
                manutencao(8L, TipoManutencao.CONSERTO, StatusManutencao.AGENDADA,
                        LocalDateTime.of(2025, 3, 11, 13, 0), LocalDateTime.of(2025, 3, 11, 18, 0)));
        when(cenario.manutencaoDAO.listarPorCarro(10L)).thenReturn(manutencoes);

        RelatorioRotina relatorio = model.verificarManutencaoPeriodica();

        assertEquals(LocalDateTime.of(2025, 3, 12, 8, 0), capturarInserida().getInicioPrevisto());
        assertTrue(relatorio.getLinhas().stream().anyMatch(l -> l.contains("conserto pendente")));
    }

    /**
     * Revisão vencida já agendada não gera novo agendamento.
     */
    @Test
    @DisplayName("CT-MAN-21: revisão vencida já agendada não gera novo agendamento")
    void naoDuplicaRevisaoAgendada() {
        List<Manutencao> manutencoes = List.of(revisaoConcluida(LocalDate.of(2024, 11, 1), 5000),
                manutencao(9L, TipoManutencao.REVISAO, StatusManutencao.AGENDADA,
                        LocalDateTime.of(2025, 3, 13, 8, 0), LocalDateTime.of(2025, 3, 13, 17, 0)));
        when(cenario.manutencaoDAO.listarPorCarro(10L)).thenReturn(manutencoes);

        RelatorioRotina relatorio = model.verificarManutencaoPeriodica();

        verify(cenario.manutencaoDAO, never()).inserir(any());
        assertTrue(relatorio.getLinhas().get(0).contains("já agendada"));
    }

    /**
     * Carro vendido ou de concorrente fica fora do controle periódico.
     */
    @Test
    @DisplayName("CT-MAN-22: carro vendido ou de concorrente fica fora do controle periódico")
    void ignoraCarrosForaDaFrotaAtiva() {
        Carro vendido = carro(11L, 90000, StatusCarro.VENDIDO);
        Carro concorrente = carro(12L, 90000, StatusCarro.LOCADO);
        concorrente.setOrigem(OrigemCarro.CONCORRENTE);
        concorrente.setFilialProprietariaId(null);
        when(cenario.carroDAO.listarTodos()).thenReturn(List.of(vendido, concorrente));

        RelatorioRotina relatorio = model.verificarManutencaoPeriodica();

        assertTrue(relatorio.getLinhas().isEmpty());
        verify(cenario.manutencaoDAO, never()).listarPorCarro(anyLong());
    }
}
