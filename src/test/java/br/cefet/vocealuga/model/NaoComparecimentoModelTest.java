package br.cefet.vocealuga.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.cefet.vocealuga.model.data.dao.RespostaOperadora;
import br.cefet.vocealuga.model.dto.customer.CartaoCredito;
import br.cefet.vocealuga.model.dto.customer.OcorrenciaCliente;
import br.cefet.vocealuga.model.dto.enums.StatusAlocacao;
import br.cefet.vocealuga.model.dto.enums.StatusCarro;
import br.cefet.vocealuga.model.dto.enums.StatusContrato;
import br.cefet.vocealuga.model.dto.enums.StatusLocacao;
import br.cefet.vocealuga.model.dto.enums.StatusReserva;
import br.cefet.vocealuga.model.dto.enums.TipoOcorrencia;
import br.cefet.vocealuga.model.dto.fleet.Carro;
import br.cefet.vocealuga.model.dto.fleet.GrupoCarro;
import br.cefet.vocealuga.model.dto.operation.RelatorioRotina;
import br.cefet.vocealuga.model.dto.rental.AlocacaoReserva;
import br.cefet.vocealuga.model.dto.rental.Contrato;
import br.cefet.vocealuga.model.dto.rental.Locacao;
import br.cefet.vocealuga.model.dto.rental.Reserva;
import br.cefet.vocealuga.model.shared.RegraNegocioException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * Testes de {@link NaoComparecimentoModel}: desistência ou não comparecimento (diagrama 06).
 */
class NaoComparecimentoModelTest {

    /** Ambiente com DAOs simulados. */
    private Cenario cenario;
    /** Model em teste. */
    private NaoComparecimentoModel model;
    /** Reserva usada nos testes. */
    private Reserva reserva;
    /** Alocação ativa da reserva usada nos testes. */
    private AlocacaoReserva alocacao;
    /** Carro usado nos testes. */
    private Carro carro;
    /** Cartão do cliente usado nos testes. */
    private CartaoCredito cartao;

    /**
     * Monta a reserva 3 do cliente 10, não garantida, alocada ao carro 7 e com
     * retirada prevista duas horas antes de agora.
     */
    @BeforeEach
    void preparar() {
    /** Ambiente com DAOs simulados. */
        cenario = new Cenario();
        CalculoTarifaModel calculo = new CalculoTarifaModel(cenario.daos, cenario.relogio, cenario.sessao);
    /** Model em teste. */
        model = new NaoComparecimentoModel(cenario.daos, cenario.relogio, cenario.sessao, calculo);

        reserva = new Reserva();
        reserva.setId(3L);
        reserva.setClienteId(10L);
        reserva.setGrupoCarroId(1L);
        reserva.setRetiradaPrevista(Cenario.AGORA.minusHours(2));
        reserva.setDevolucaoPrevista(Cenario.AGORA.plusDays(2));
        reserva.setGarantidaCartao(false);
        reserva.setStatus(StatusReserva.ALOCADA);
        when(cenario.reservaDAO.listarPorStatus(StatusReserva.ALOCADA)).thenReturn(List.of(reserva));
        when(cenario.reservaDAO.buscarPorId(3L)).thenReturn(Optional.of(reserva));

        alocacao = new AlocacaoReserva();
        alocacao.setReservaId(3L);
        alocacao.setCarroId(7L);
        alocacao.setStatus(StatusAlocacao.ATIVA);
        when(cenario.alocacaoReservaDAO.buscarAtivaPorReserva(3L)).thenReturn(Optional.of(alocacao));

        carro = new Carro();
        carro.setId(7L);
        carro.setStatus(StatusCarro.RESERVADO);
        when(cenario.carroDAO.buscarPorId(7L)).thenReturn(Optional.of(carro));

        GrupoCarro grupo = new GrupoCarro();
        grupo.setId(1L);
        grupo.setCodigo("A");
        grupo.setTarifaDiaria(new BigDecimal("100.00"));
        grupo.setTarifaHora(new BigDecimal("10.00"));
        when(cenario.grupoCarroDAO.buscarPorId(1L)).thenReturn(Optional.of(grupo));

        cartao = new CartaoCredito();
        cartao.setId(5L);
        cartao.setClienteId(10L);
        cartao.setUltimosQuatro("1234");
        when(cenario.locacaoDAO.buscarPorReserva(3L)).thenReturn(Optional.empty());
    }

    /**
     * Torna a reserva garantida por cartão com retirada prevista no dia anterior.
     */
    private void garantidaDeOntem() {
        reserva.setGarantidaCartao(true);
        reserva.setRetiradaPrevista(Cenario.AGORA.minusDays(1));
    }

    /**
     * @return tipos das ocorrências gravadas
     */
    private List<TipoOcorrencia> ocorrencias() {
        ArgumentCaptor<OcorrenciaCliente> captor = ArgumentCaptor.forClass(OcorrenciaCliente.class);
        verify(cenario.ocorrenciaClienteDAO, atLeast(0)).inserir(captor.capture());
        return captor.getAllValues().stream().map(OcorrenciaCliente::getTipo).toList();
    }

    /**
     * Reserva não garantida após a tolerância libera o carro e registra não comparecimento (RF19).
     */
    @Test
    @DisplayName("CT-NC-01: reserva não garantida após a tolerância libera o carro e registra não comparecimento (RF19)")
    void naoGarantidaLiberaCarro() {
        RelatorioRotina relatorio = model.verificarNaoComparecimentos();

        assertEquals(StatusReserva.NAO_COMPARECEU, reserva.getStatus());
        assertEquals(StatusAlocacao.CANCELADA, alocacao.getStatus());
        assertEquals(StatusCarro.DISPONIVEL, carro.getStatus());
        assertEquals(List.of(TipoOcorrencia.NAO_COMPARECIMENTO), ocorrencias());
        assertEquals(1, relatorio.getLinhas().size());
        assertTrue(relatorio.getLinhas().get(0).contains("locação imediata"));
        verify(cenario.operadoraCartaoDAO, never()).cobrar(any(), any(), anyString());
    }

    /**
     * Dentro da tolerância de 90 minutos a reserva continua aguardando a retirada.
     */
    @Test
    @DisplayName("CT-NC-02: dentro da tolerância de 90 minutos a reserva continua aguardando a retirada")
    void dentroDaTolerancia() {
        reserva.setRetiradaPrevista(Cenario.AGORA.minusMinutes(90));

        RelatorioRotina relatorio = model.verificarNaoComparecimentos();

        assertEquals(StatusReserva.ALOCADA, reserva.getStatus());
        assertTrue(relatorio.getLinhas().isEmpty());
        verify(cenario.reservaDAO, never()).atualizar(any());
    }

    /**
     * Reserva garantida mantém o carro reservado até o fim do dia (RF40).
     */
    @Test
    @DisplayName("CT-NC-03: reserva garantida mantém o carro reservado até o fim do dia (RF40)")
    void garantidaMesmoDia() {
        reserva.setGarantidaCartao(true);

        RelatorioRotina relatorio = model.verificarNaoComparecimentos();

        assertEquals(StatusReserva.ALOCADA, reserva.getStatus());
        assertEquals(StatusCarro.RESERVADO, carro.getStatus());
        assertTrue(relatorio.getLinhas().get(0).contains("até o fim do dia"));
        verify(cenario.reservaDAO, never()).atualizar(any());
    }

    /**
     * Reserva garantida não retirada até o fim do dia cobra uma diária e libera o carro (RF40).
     */
    @Test
    @DisplayName("CT-NC-04: reserva garantida não retirada até o fim do dia cobra uma diária e libera o carro (RF40)")
    void garantidaCobraDiaria() {
        garantidaDeOntem();
        when(cenario.cartaoCreditoDAO.listarPorCliente(10L)).thenReturn(List.of(cartao));
        when(cenario.operadoraCartaoDAO.cobrar(eq(cartao), any(), anyString()))
                .thenReturn(new RespostaOperadora(true, "COB-1", "Aprovada"));

        RelatorioRotina relatorio = model.verificarNaoComparecimentos();

        verify(cenario.operadoraCartaoDAO).cobrar(eq(cartao), eq(new BigDecimal("100.00")), anyString());
        assertEquals(StatusReserva.NAO_COMPARECEU, reserva.getStatus());
        assertEquals(StatusCarro.DISPONIVEL, carro.getStatus());
        assertEquals(List.of(TipoOcorrencia.NAO_COMPARECIMENTO), ocorrencias());
        assertTrue(relatorio.getLinhas().get(0).contains("COB-1"));
    }

    /**
     * Sem cartão cadastrado registra ocorrência de pagamento além do não comparecimento.
     */
    @Test
    @DisplayName("CT-NC-05: sem cartão cadastrado registra ocorrência de pagamento além do não comparecimento")
    void garantidaSemCartao() {
        garantidaDeOntem();
        when(cenario.cartaoCreditoDAO.listarPorCliente(10L)).thenReturn(List.of());

        model.verificarNaoComparecimentos();

        assertEquals(List.of(TipoOcorrencia.PAGAMENTO, TipoOcorrencia.NAO_COMPARECIMENTO), ocorrencias());
        assertEquals(StatusReserva.NAO_COMPARECEU, reserva.getStatus());
    }

    /**
     * Cobrança negada pela operadora registra ocorrência de pagamento.
     */
    @Test
    @DisplayName("CT-NC-06: cobrança negada pela operadora registra ocorrência de pagamento")
    void garantidaCobrancaNegada() {
        garantidaDeOntem();
        when(cenario.cartaoCreditoDAO.listarPorCliente(10L)).thenReturn(List.of(cartao));
        when(cenario.operadoraCartaoDAO.cobrar(any(), any(), anyString()))
                .thenReturn(new RespostaOperadora(false, null, "Saldo insuficiente"));

        RelatorioRotina relatorio = model.verificarNaoComparecimentos();

        assertEquals(List.of(TipoOcorrencia.PAGAMENTO, TipoOcorrencia.NAO_COMPARECIMENTO), ocorrencias());
        assertTrue(relatorio.getLinhas().get(0).contains("negada"));
    }

    /**
     * Cancela a locação programada da reserva e cobra no cartão garantidor do contrato.
     */
    @Test
    @DisplayName("CT-NC-07: cancela a locação programada da reserva e cobra no cartão garantidor do contrato")
    void cancelaLocacaoProgramada() {
        garantidaDeOntem();
        Locacao locacao = new Locacao();
        locacao.setId(50L);
        locacao.setCarroId(7L);
        locacao.setStatus(StatusLocacao.PROGRAMADA);
        when(cenario.locacaoDAO.buscarPorReserva(3L)).thenReturn(Optional.of(locacao));
        Contrato contrato = new Contrato();
        contrato.setCartaoGarantiaId(5L);
        contrato.setStatus(StatusContrato.PENDENTE);
        when(cenario.contratoDAO.buscarPorLocacao(50L)).thenReturn(Optional.of(contrato));
        when(cenario.cartaoCreditoDAO.buscarPorId(5L)).thenReturn(Optional.of(cartao));
        when(cenario.operadoraCartaoDAO.cobrar(any(), any(), anyString()))
                .thenReturn(new RespostaOperadora(true, "COB-2", "Aprovada"));

        model.verificarNaoComparecimentos();

        assertEquals(StatusLocacao.CANCELADA, locacao.getStatus());
        assertEquals(StatusContrato.CANCELADO, contrato.getStatus());
        verify(cenario.operadoraCartaoDAO).cobrar(eq(cartao), any(), anyString());
        verify(cenario.cartaoCreditoDAO, never()).listarPorCliente(any());
    }

    /**
     * Reserva com locação em andamento não é tratada como não comparecimento.
     */
    @Test
    @DisplayName("CT-NC-08: reserva com locação em andamento não é tratada como não comparecimento")
    void ignoraReservaRetirada() {
        Locacao locacao = new Locacao();
        locacao.setId(50L);
        locacao.setStatus(StatusLocacao.EM_ANDAMENTO);
        when(cenario.locacaoDAO.buscarPorReserva(3L)).thenReturn(Optional.of(locacao));

        RelatorioRotina relatorio = model.verificarNaoComparecimentos();

        assertTrue(relatorio.getLinhas().isEmpty());
        verify(cenario.reservaDAO, never()).atualizar(any());
    }

    /**
     * Registro manual recusa reserva ainda dentro da tolerância.
     */
    @Test
    @DisplayName("CT-NC-09: registro manual recusa reserva ainda dentro da tolerância")
    void manualDentroDaTolerancia() {
        reserva.setRetiradaPrevista(Cenario.AGORA.minusMinutes(30));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.registrarNaoComparecimento(3L));

        assertTrue(erro.getMessage().contains("tolerância de 90 minutos"));
    }

    /**
     * Registro manual recusa reserva garantida antes do fim do dia.
     */
    @Test
    @DisplayName("CT-NC-10: registro manual recusa reserva garantida antes do fim do dia")
    void manualGarantidaMesmoDia() {
        reserva.setGarantidaCartao(true);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.registrarNaoComparecimento(3L));

        assertTrue(erro.getMessage().contains("até o fim do dia"));
        verify(cenario.reservaDAO, never()).atualizar(any());
    }

    /**
     * Registro manual de reserva não garantida encerra a reserva e libera o carro.
     */
    @Test
    @DisplayName("CT-NC-11: registro manual de reserva não garantida encerra a reserva e libera o carro")
    void manualNaoGarantida() {
        String resultado = model.registrarNaoComparecimento(3L);

        assertTrue(resultado.contains("Reserva #3"));
        assertEquals(StatusReserva.NAO_COMPARECEU, reserva.getStatus());
        assertEquals(StatusCarro.DISPONIVEL, carro.getStatus());
        verify(cenario.auditoriaDAO, times(1)).inserir(any());
    }

    /**
     * Registro manual recusa reserva que não está alocada.
     */
    @Test
    @DisplayName("CT-NC-12: registro manual recusa reserva que não está alocada")
    void manualReservaNaoAlocada() {
        reserva.setStatus(StatusReserva.CONFIRMADA);

        assertThrows(RegraNegocioException.class, () -> model.registrarNaoComparecimento(3L));
    }
}
