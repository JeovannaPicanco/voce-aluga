package br.cefet.vocealuga.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.cefet.vocealuga.model.dto.customer.OcorrenciaCliente;
import br.cefet.vocealuga.model.dto.enums.OrigemCarro;
import br.cefet.vocealuga.model.dto.enums.PapelFuncionario;
import br.cefet.vocealuga.model.dto.enums.StatusExtensao;
import br.cefet.vocealuga.model.dto.enums.StatusLocacao;
import br.cefet.vocealuga.model.dto.enums.TipoOcorrencia;
import br.cefet.vocealuga.model.dto.fleet.Carro;
import br.cefet.vocealuga.model.dto.fleet.GrupoCarro;
import br.cefet.vocealuga.model.dto.fleet.ModeloCarro;
import br.cefet.vocealuga.model.dto.operation.LocacaoEmCurso;
import br.cefet.vocealuga.model.dto.operation.RelatorioRotina;
import br.cefet.vocealuga.model.dto.rental.Contrato;
import br.cefet.vocealuga.model.dto.rental.Locacao;
import br.cefet.vocealuga.model.dto.rental.SolicitacaoExtensaoLocacao;
import br.cefet.vocealuga.model.shared.RegraNegocioException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * Testes de {@link AtrasoExtensaoModel}: extensão por telefone e verificação de atrasos (diagrama 08).
 */
class AtrasoExtensaoModelTest {

    /** Instante fixo dos testes. */
    private static final LocalDateTime AGORA = Cenario.AGORA;

    /** Ambiente com DAOs simulados. */
    private Cenario cenario;
    /** Model em teste. */
    private AtrasoExtensaoModel model;
    /** Locação usada nos testes. */
    private Locacao locacao;
    /** Contrato da locação usada nos testes. */
    private Contrato contrato;

    /**
     * Monta o cenário com os DAOs simulados antes de cada teste.
     */
    @BeforeEach
    void preparar() {
    /** Ambiente com DAOs simulados. */
        cenario = new Cenario();
    /** Model em teste. */
        model = new AtrasoExtensaoModel(cenario.daos, cenario.relogio, cenario.sessao);

        locacao = new Locacao();
        locacao.setId(5L);
        locacao.setCarroId(9L);
        locacao.setRetiradaPrevista(AGORA.minusDays(3));
        locacao.setRetiradaReal(AGORA.minusDays(3));
        locacao.setDevolucaoPrevista(AGORA.plusDays(1));
        locacao.setStatus(StatusLocacao.EM_ANDAMENTO);
        when(cenario.locacaoDAO.buscarPorId(5L)).thenReturn(Optional.of(locacao));
        when(cenario.locacaoDAO.listarPorStatus(StatusLocacao.EM_ANDAMENTO)).thenReturn(List.of(locacao));

        Carro carro = new Carro();
        carro.setId(9L);
        carro.setPlaca("ABC1D23");
        carro.setModeloCarroId(3L);
        carro.setOrigem(OrigemCarro.PROPRIO);
        when(cenario.carroDAO.buscarPorId(9L)).thenReturn(Optional.of(carro));
        ModeloCarro modelo = new ModeloCarro();
        modelo.setId(3L);
        modelo.setGrupoCarroId(1L);
        when(cenario.modeloCarroDAO.buscarPorId(3L)).thenReturn(Optional.of(modelo));
        GrupoCarro grupo = new GrupoCarro();
        grupo.setId(1L);
        grupo.setCodigo("A");
        grupo.setOrdemUpgrade(1);
        grupo.setTarifaDiaria(new BigDecimal("100.00"));
        grupo.setTarifaHora(new BigDecimal("15.00"));
        when(cenario.grupoCarroDAO.buscarPorId(1L)).thenReturn(Optional.of(grupo));

        contrato = new Contrato();
        contrato.setId(50L);
        contrato.setLocacaoId(5L);
        contrato.setClientePrincipalId(7L);
        contrato.setValorEstimado(new BigDecimal("420.00"));
        when(cenario.contratoDAO.buscarPorLocacao(5L)).thenReturn(Optional.of(contrato));
    }

    /**
     * @param tipo   tipo da ocorrência
     * @param quando momento da ocorrência
     * @return ocorrência montada
     */
    private static OcorrenciaCliente ocorrencia(TipoOcorrencia tipo, LocalDateTime quando) {
        OcorrenciaCliente ocorrencia = new OcorrenciaCliente();
        ocorrencia.setTipo(tipo);
        ocorrencia.setDataHora(quando);
        return ocorrencia;
    }

    /**
     * @param quantidade número de inserções esperadas
     * @return ocorrências gravadas, na ordem
     */
    private List<OcorrenciaCliente> ocorrenciasGravadas(int quantidade) {
        ArgumentCaptor<OcorrenciaCliente> captor = ArgumentCaptor.forClass(OcorrenciaCliente.class);
        verify(cenario.ocorrenciaClienteDAO, times(quantidade)).inserir(captor.capture());
        return captor.getAllValues();
    }

    /**
     * Extensão sem manutenção nem reserva no período é aprovada e atualiza prazo e valor estimado (RN38).
     */
    @Test
    @DisplayName("CT-ATR-01: extensão sem manutenção nem reserva no período é aprovada e atualiza prazo e valor estimado (RN38)")
    void extensaoAprovada() {
        LocalDateTime nova = AGORA.plusDays(3);

        SolicitacaoExtensaoLocacao solicitacao = model.solicitarExtensao(5L, nova);

        assertEquals(StatusExtensao.APROVADA, solicitacao.getStatus());
        assertEquals(AGORA.plusDays(1), solicitacao.getDevolucaoAnterior());
        assertEquals(AGORA, solicitacao.getDecididaEm());
        assertNull(solicitacao.getMotivoRecusa());
        assertEquals(nova, locacao.getDevolucaoPrevista());
        verify(cenario.locacaoDAO).atualizar(locacao);
        assertEquals(new BigDecimal("630.00"), contrato.getValorEstimado());
        verify(cenario.contratoDAO).atualizar(contrato);
        verify(cenario.solicitacaoExtensaoLocacaoDAO).inserir(solicitacao);
        verify(cenario.auditoriaDAO).inserir(any());
    }

    /**
     * Extensão é recusada quando há manutenção programada no período e o prazo é mantido.
     */
    @Test
    @DisplayName("CT-ATR-02: extensão é recusada quando há manutenção programada no período e o prazo é mantido")
    void extensaoRecusadaPorManutencao() {
        LocalDateTime nova = AGORA.plusDays(3);
        when(cenario.manutencaoDAO.existeManutencaoAbertaDoCarroAte(9L, nova)).thenReturn(true);

        SolicitacaoExtensaoLocacao solicitacao = model.solicitarExtensao(5L, nova);

        assertEquals(StatusExtensao.RECUSADA, solicitacao.getStatus());
        assertTrue(solicitacao.getMotivoRecusa().contains("manutenção"));
        assertEquals(AGORA.plusDays(1), locacao.getDevolucaoPrevista());
        verify(cenario.locacaoDAO, never()).atualizar(any());
        verify(cenario.solicitacaoExtensaoLocacaoDAO).inserir(solicitacao);
    }

    /**
     * Extensão é recusada quando o carro está alocado a outra reserva antes da nova data.
     */
    @Test
    @DisplayName("CT-ATR-03: extensão é recusada quando o carro está alocado a outra reserva antes da nova data")
    void extensaoRecusadaPorReserva() {
        LocalDateTime nova = AGORA.plusDays(3);
        when(cenario.alocacaoReservaDAO.existeReservaAlocadaAoCarroComRetiradaAte(9L, nova)).thenReturn(true);

        SolicitacaoExtensaoLocacao solicitacao = model.solicitarExtensao(5L, nova);

        assertEquals(StatusExtensao.RECUSADA, solicitacao.getStatus());
        assertTrue(solicitacao.getMotivoRecusa().contains("reserva"));
        verify(cenario.contratoDAO, never()).atualizar(any());
    }

    /**
     * Recusa nova data não posterior à devolução prevista e locação que não está em andamento.
     */
    @Test
    @DisplayName("CT-ATR-04: recusa nova data não posterior à devolução prevista e locação que não está em andamento")
    void recusaPedidoInvalido() {
        assertThrows(RegraNegocioException.class, () -> model.solicitarExtensao(5L, AGORA.plusDays(1)));

        locacao.setStatus(StatusLocacao.ENCERRADA);
        assertThrows(RegraNegocioException.class, () -> model.solicitarExtensao(5L, AGORA.plusDays(5)));
        verify(cenario.solicitacaoExtensaoLocacaoDAO, never()).inserir(any());
    }

    /**
     * Rotina registra o contato com o cliente quando o carro não voltou até o fim do dia previsto (RN39).
     */
    @Test
    @DisplayName("CT-ATR-05: rotina registra o contato com o cliente quando o carro não voltou até o fim do dia previsto (RN39)")
    void rotinaNotificaAtraso() {
        locacao.setDevolucaoPrevista(AGORA.minusHours(25));

        RelatorioRotina relatorio = model.verificarAtrasos();

        List<OcorrenciaCliente> gravadas = ocorrenciasGravadas(1);
        assertEquals(TipoOcorrencia.NOTIFICACAO_ATRASO, gravadas.get(0).getTipo());
        assertEquals(7L, gravadas.get(0).getClienteId());
        assertEquals(1, relatorio.getLinhas().size());
        assertTrue(relatorio.getLinhas().get(0).contains("contato com o cliente registrado"));
    }

    /**
     * Rotina não age antes do fim do dia previsto para a devolução.
     */
    @Test
    @DisplayName("CT-ATR-06: rotina não age antes do fim do dia previsto para a devolução")
    void rotinaAguardaFimDoDia() {
        locacao.setDevolucaoPrevista(AGORA.minusHours(2));

        RelatorioRotina relatorio = model.verificarAtrasos();

        verify(cenario.ocorrenciaClienteDAO, never()).inserir(any());
        assertTrue(relatorio.getLinhas().isEmpty());
    }

    /**
     * Rotina registra no máximo uma notificação de atraso por dia (RN39).
     */
    @Test
    @DisplayName("CT-ATR-07: rotina registra no máximo uma notificação de atraso por dia (RN39)")
    void rotinaNaoRepeteNotificacaoNoDia() {
        locacao.setDevolucaoPrevista(AGORA.minusHours(25));
        when(cenario.ocorrenciaClienteDAO.listarPorLocacaoETipo(5L, TipoOcorrencia.NOTIFICACAO_ATRASO))
                .thenReturn(List.of(ocorrencia(TipoOcorrencia.NOTIFICACAO_ATRASO, AGORA.minusHours(1))));

        RelatorioRotina relatorio = model.verificarAtrasos();

        verify(cenario.ocorrenciaClienteDAO, never()).inserir(any());
        assertTrue(relatorio.getLinhas().get(0).contains("já registrado hoje"));
    }

    /**
     * Atraso de 3 dias ou mais registra o acionamento de seguradora e polícia (RN40).
     */
    @Test
    @DisplayName("CT-ATR-08: atraso de 3 dias ou mais registra o acionamento de seguradora e polícia (RN40)")
    void rotinaAcionaSeguradoraEPolicia() {
        locacao.setDevolucaoPrevista(AGORA.minusDays(4));

        RelatorioRotina relatorio = model.verificarAtrasos();

        List<OcorrenciaCliente> gravadas = ocorrenciasGravadas(2);
        assertEquals(TipoOcorrencia.NOTIFICACAO_ATRASO, gravadas.get(0).getTipo());
        assertEquals(TipoOcorrencia.ACIONAMENTO_SEGURADORA_POLICIA, gravadas.get(1).getTipo());
        assertTrue(relatorio.getLinhas().get(0).contains("acionamento de seguradora e polícia registrado"));
    }

    /**
     * Acionamento de seguradora e polícia é registrado uma única vez por locação.
     */
    @Test
    @DisplayName("CT-ATR-09: acionamento de seguradora e polícia é registrado uma única vez por locação")
    void rotinaNaoRepeteAcionamento() {
        locacao.setDevolucaoPrevista(AGORA.minusDays(5));
        when(cenario.ocorrenciaClienteDAO.listarPorLocacaoETipo(5L, TipoOcorrencia.ACIONAMENTO_SEGURADORA_POLICIA))
                .thenReturn(List.of(ocorrencia(TipoOcorrencia.ACIONAMENTO_SEGURADORA_POLICIA, AGORA.minusDays(1))));

        RelatorioRotina relatorio = model.verificarAtrasos();

        List<OcorrenciaCliente> gravadas = ocorrenciasGravadas(1);
        assertEquals(TipoOcorrencia.NOTIFICACAO_ATRASO, gravadas.get(0).getTipo());
        assertTrue(relatorio.getLinhas().get(0).contains("já acionadas"));
    }

    /**
     * Rotina ignora locação já devolvida e locação com pedido de extensão pendente.
     */
    @Test
    @DisplayName("CT-ATR-10: rotina ignora locação já devolvida e locação com pedido de extensão pendente")
    void rotinaIgnoraDevolvidaEExtensaoPendente() {
        locacao.setDevolucaoPrevista(AGORA.minusDays(2));
        SolicitacaoExtensaoLocacao pendente = new SolicitacaoExtensaoLocacao();
        pendente.setStatus(StatusExtensao.PENDENTE);
        when(cenario.solicitacaoExtensaoLocacaoDAO.listarPorLocacao(5L)).thenReturn(List.of(pendente));
        assertTrue(model.verificarAtrasos().getLinhas().isEmpty());

        when(cenario.solicitacaoExtensaoLocacaoDAO.listarPorLocacao(5L)).thenReturn(List.of());
        locacao.setDevolucaoReal(AGORA.minusDays(1));
        assertTrue(model.verificarAtrasos().getLinhas().isEmpty());
        verify(cenario.ocorrenciaClienteDAO, never()).inserir(any());
    }

    /**
     * Agente registra contato com o cliente no histórico (RF49).
     */
    @Test
    @DisplayName("CT-ATR-11: agente registra contato com o cliente no histórico (RF49)")
    void registraContatoManual() {
        assertThrows(RegraNegocioException.class, () -> model.registrarContatoCliente(5L, ""));

        model.registrarContatoCliente(5L, "Cliente informou que devolverá amanhã");

        List<OcorrenciaCliente> gravadas = ocorrenciasGravadas(1);
        assertEquals(TipoOcorrencia.NOTIFICACAO_ATRASO, gravadas.get(0).getTipo());
        assertEquals("Cliente informou que devolverá amanhã", gravadas.get(0).getDescricao());
    }

    /**
     * Somente o gerente registra o acionamento manual de seguradora e polícia (RNF02).
     */
    @Test
    @DisplayName("CT-ATR-12: somente o gerente registra o acionamento manual de seguradora e polícia (RNF02)")
    void acionamentoExigeGerente() {
        locacao.setDevolucaoPrevista(AGORA.minusDays(4));

        assertThrows(RegraNegocioException.class, () -> model.registrarAcionamento(5L));
        verify(cenario.ocorrenciaClienteDAO, never()).inserir(any());
    }

    /**
     * Gerente registra acionamento após 3 dias de atraso; antes disso ou em duplicidade é recusado (RN40).
     */
    @Test
    @DisplayName("CT-ATR-13: gerente registra acionamento após 3 dias de atraso; antes disso ou em duplicidade é recusado (RN40)")
    void acionamentoManualPeloGerente() {
        cenario.entrarComo(PapelFuncionario.GERENTE);
        locacao.setDevolucaoPrevista(AGORA.minusDays(1));
        assertThrows(RegraNegocioException.class, () -> model.registrarAcionamento(5L));

        locacao.setDevolucaoPrevista(AGORA.minusDays(4));
        model.registrarAcionamento(5L);
        assertEquals(TipoOcorrencia.ACIONAMENTO_SEGURADORA_POLICIA, ocorrenciasGravadas(1).get(0).getTipo());

        when(cenario.ocorrenciaClienteDAO.listarPorLocacaoETipo(5L, TipoOcorrencia.ACIONAMENTO_SEGURADORA_POLICIA))
                .thenReturn(List.of(ocorrencia(TipoOcorrencia.ACIONAMENTO_SEGURADORA_POLICIA, AGORA)));
        assertThrows(RegraNegocioException.class, () -> model.registrarAcionamento(5L));
    }

    /**
     * Lista de atrasadas traz somente locações com devolução prevista vencida, com horas de atraso.
     */
    @Test
    @DisplayName("CT-ATR-14: lista de atrasadas traz somente locações com devolução prevista vencida, com horas de atraso")
    void listaLocacoesEmAtraso() {
        Locacao noPrazo = new Locacao();
        noPrazo.setId(6L);
        noPrazo.setCarroId(9L);
        noPrazo.setDevolucaoPrevista(AGORA.plusDays(2));
        locacao.setDevolucaoPrevista(AGORA.minusHours(30));
        when(cenario.locacaoDAO.listarPorStatus(StatusLocacao.EM_ANDAMENTO)).thenReturn(List.of(locacao, noPrazo));

        List<LocacaoEmCurso> atrasadas = model.listarLocacoesEmAtraso();

        assertEquals(1, atrasadas.size());
        assertEquals(30, atrasadas.get(0).getHorasAtraso());
        assertEquals(1, atrasadas.get(0).diasAtraso());
        assertEquals(2, model.listarLocacoesEmAndamento().size());
    }
}
