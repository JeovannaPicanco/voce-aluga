package br.cefet.vocealuga.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.cefet.vocealuga.model.data.dao.RespostaOperadora;
import br.cefet.vocealuga.model.dto.customer.CartaoCredito;
import br.cefet.vocealuga.model.dto.customer.OcorrenciaCliente;
import br.cefet.vocealuga.model.dto.enums.FormaPagamento;
import br.cefet.vocealuga.model.dto.enums.StatusLocacao;
import br.cefet.vocealuga.model.dto.enums.StatusNotaFiscal;
import br.cefet.vocealuga.model.dto.enums.StatusPagamento;
import br.cefet.vocealuga.model.dto.enums.StatusPreAutorizacao;
import br.cefet.vocealuga.model.dto.enums.TipoOcorrencia;
import br.cefet.vocealuga.model.dto.finance.NotaFiscal;
import br.cefet.vocealuga.model.dto.finance.Pagamento;
import br.cefet.vocealuga.model.dto.finance.PreAutorizacaoCredito;
import br.cefet.vocealuga.model.dto.operation.ResultadoPagamento;
import br.cefet.vocealuga.model.dto.operation.SituacaoFinanceira;
import br.cefet.vocealuga.model.dto.rental.Contrato;
import br.cefet.vocealuga.model.dto.rental.Locacao;
import br.cefet.vocealuga.model.shared.RegraNegocioException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * Testes de {@link PagamentoModel}: pagamento da nota e encerramento da locação (diagrama 07, RF23, RF24, RF34).
 */
class PagamentoModelTest {

    /** Ambiente com DAOs simulados. */
    private Cenario cenario;
    /** Programa de fidelidade simulado. */
    private FidelidadeModel fidelidade;
    /** Model em teste. */
    private PagamentoModel model;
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
        fidelidade = mock(FidelidadeModel.class);
        when(fidelidade.valorCobertoPorPontos(anyLong())).thenReturn(BigDecimal.ZERO);
    /** Model em teste. */
        model = new PagamentoModel(cenario.daos, cenario.relogio, cenario.sessao, fidelidade);

        locacao = new Locacao();
        locacao.setId(5L);
        locacao.setStatus(StatusLocacao.EM_ANDAMENTO);
        locacao.setDevolucaoReal(Cenario.AGORA);
        when(cenario.locacaoDAO.buscarPorId(5L)).thenReturn(Optional.of(locacao));

        NotaFiscal nota = new NotaFiscal();
        nota.setId(99L);
        nota.setLocacaoId(5L);
        nota.setNumero("NF-2025000099");
        nota.setValorTotal(new BigDecimal("315.00"));
        nota.setStatus(StatusNotaFiscal.EMITIDA);
        when(cenario.notaFiscalDAO.buscarPorLocacao(5L)).thenReturn(Optional.of(nota));

        contrato = new Contrato();
        contrato.setId(50L);
        contrato.setLocacaoId(5L);
        contrato.setClientePrincipalId(7L);
        contrato.setCartaoGarantiaId(70L);
        when(cenario.contratoDAO.buscarPorLocacao(5L)).thenReturn(Optional.of(contrato));

        when(cenario.cartaoCreditoDAO.buscarPorId(70L)).thenReturn(Optional.of(cartao(70L, 7L)));
        when(cenario.cartaoCreditoDAO.buscarPorId(71L)).thenReturn(Optional.of(cartao(71L, 7L)));
        when(cenario.cartaoCreditoDAO.buscarPorId(80L)).thenReturn(Optional.of(cartao(80L, 8L)));
    }

    /**
     * @param id        identificador
     * @param clienteId titular
     * @return cartão válido
     */
    private static CartaoCredito cartao(Long id, Long clienteId) {
        CartaoCredito cartao = new CartaoCredito();
        cartao.setId(id);
        cartao.setClienteId(clienteId);
        cartao.setUltimosQuatro("12" + id);
        return cartao;
    }

    /**
     * @param valor  valor pago
     * @param status resultado do pagamento
     * @return pagamento montado
     */
    private static Pagamento pagamento(String valor, StatusPagamento status) {
        Pagamento pagamento = new Pagamento();
        pagamento.setValor(new BigDecimal(valor));
        pagamento.setStatus(status);
        return pagamento;
    }

    /**
     * @param status situação da pré-autorização
     * @param codigo código na operadora
     * @return pré-autorização montada
     */
    private static PreAutorizacaoCredito pre(StatusPreAutorizacao status, String codigo) {
        PreAutorizacaoCredito pre = new PreAutorizacaoCredito();
        pre.setStatus(status);
        pre.setCodigoReferencia(codigo);
        return pre;
    }

    /**
     * Saldo devedor = total da nota - pagamentos confirmados - valor coberto por pontos.
     */
    @Test
    @DisplayName("CT-PAG-01: saldo devedor = total da nota - pagamentos confirmados - valor coberto por pontos")
    void calculaSaldo() {
        when(cenario.pagamentoDAO.listarPorNotaFiscal(99L)).thenReturn(List.of(
                pagamento("100.00", StatusPagamento.CONFIRMADO), pagamento("50.00", StatusPagamento.ESTORNADO)));
        when(fidelidade.valorCobertoPorPontos(5L)).thenReturn(new BigDecimal("15"));

        SituacaoFinanceira situacao = model.consultarSituacao(5L);

        assertEquals(new BigDecimal("100.00"), situacao.getPago());
        assertEquals(new BigDecimal("15.00"), situacao.getPontos());
        assertEquals(new BigDecimal("200.00"), situacao.getSaldo());
        assertFalse(situacao.quitada());
    }

    /**
     * Pagamento parcial em dinheiro é confirmado e a locação continua aberta.
     */
    @Test
    @DisplayName("CT-PAG-02: pagamento parcial em dinheiro é confirmado e a locação continua aberta")
    void pagamentoParcialEmDinheiro() {
        ResultadoPagamento resultado = model.registrarPagamento(5L, FormaPagamento.DINHEIRO, null, new BigDecimal("100"));

        assertEquals(StatusPagamento.CONFIRMADO, resultado.getPagamento().getStatus());
        assertEquals(FormaPagamento.DINHEIRO, resultado.getPagamento().getForma());
        assertEquals(null, resultado.getPagamento().getCartaoCreditoId());
        assertEquals(new BigDecimal("215.00"), resultado.getSaldoRestante());
        assertFalse(resultado.isLocacaoEncerrada());
        assertEquals(StatusLocacao.EM_ANDAMENTO, locacao.getStatus());
        verify(cenario.pagamentoDAO).inserir(resultado.getPagamento());
        verify(fidelidade, never()).registrarPontosDaLocacao(any());
    }

    /**
     * Pagamento que quita a nota encerra a locação, libera a pré-autorização e lança os pontos (RF34, RN20).
     */
    @Test
    @DisplayName("CT-PAG-03: pagamento que quita a nota encerra a locação, libera a pré-autorização e lança os pontos (RF34, RN20)")
    void quitacaoEncerraLocacao() {
        PreAutorizacaoCredito autorizada = pre(StatusPreAutorizacao.AUTORIZADA, "PRE-1");
        PreAutorizacaoCredito negada = pre(StatusPreAutorizacao.NEGADA, null);
        when(cenario.preAutorizacaoCreditoDAO.listarPorContrato(50L)).thenReturn(List.of(autorizada, negada));
        when(cenario.operadoraCartaoDAO.cancelarPreAutorizacao("PRE-1")).thenReturn(true);

        ResultadoPagamento resultado = model.registrarPagamento(5L, FormaPagamento.DINHEIRO, null, new BigDecimal("315.00"));

        assertTrue(resultado.isLocacaoEncerrada());
        assertEquals(StatusLocacao.ENCERRADA, locacao.getStatus());
        verify(cenario.locacaoDAO).atualizar(locacao);
        assertEquals(StatusPreAutorizacao.CANCELADA, autorizada.getStatus());
        verify(cenario.preAutorizacaoCreditoDAO).atualizar(autorizada);
        assertEquals(StatusPreAutorizacao.NEGADA, negada.getStatus());
        verify(fidelidade).registrarPontosDaLocacao(5L);
        verify(cenario.contratoDAO, never()).atualizar(any());
    }

    /**
     * Recusa pagamento com o cartão garantidor (RN34).
     */
    @Test
    @DisplayName("CT-PAG-04: recusa pagamento com o cartão garantidor (RN34)")
    void recusaCartaoGarantidor() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> model.registrarPagamento(5L, FormaPagamento.CARTAO_CREDITO, 70L, new BigDecimal("100")));

        assertTrue(erro.getMessage().contains("garantidor"));
        verify(cenario.operadoraCartaoDAO, never()).cobrar(any(), any(), anyString());
        verify(cenario.pagamentoDAO, never()).inserir(any());
    }

    /**
     * Recusa cartão que não pertence ao cliente da locação e cartão não informado.
     */
    @Test
    @DisplayName("CT-PAG-05: recusa cartão que não pertence ao cliente da locação e cartão não informado")
    void recusaCartaoDeOutroCliente() {
        assertThrows(RegraNegocioException.class,
                () -> model.registrarPagamento(5L, FormaPagamento.CARTAO_CREDITO, 80L, new BigDecimal("100")));
        assertThrows(RegraNegocioException.class,
                () -> model.registrarPagamento(5L, FormaPagamento.CARTAO_CREDITO, null, new BigDecimal("100")));
        verify(cenario.pagamentoDAO, never()).inserir(any());
    }

    /**
     * Pagamento com outro cartão do cliente aprovado pela operadora é confirmado (RF23, RI03).
     */
    @Test
    @DisplayName("CT-PAG-06: pagamento com outro cartão do cliente aprovado pela operadora é confirmado (RF23, RI03)")
    void pagamentoComCartaoAprovado() {
        when(cenario.operadoraCartaoDAO.cobrar(any(), any(), anyString()))
                .thenReturn(new RespostaOperadora(true, "COB-1", "Transação aprovada"));

        ResultadoPagamento resultado = model.registrarPagamento(5L, FormaPagamento.CARTAO_CREDITO, 71L, new BigDecimal("315"));

        assertEquals(FormaPagamento.CARTAO_CREDITO, resultado.getPagamento().getForma());
        assertEquals(71L, resultado.getPagamento().getCartaoCreditoId());
        assertEquals(StatusPagamento.CONFIRMADO, resultado.getPagamento().getStatus());
        assertTrue(resultado.isLocacaoEncerrada());
    }

    /**
     * Cartão recusado registra problema de pagamento no histórico e mantém a pendência (RF24).
     */
    @Test
    @DisplayName("CT-PAG-07: cartão recusado registra problema de pagamento no histórico e mantém a pendência (RF24)")
    void pagamentoComCartaoRecusado() {
        when(cenario.operadoraCartaoDAO.cobrar(any(), any(), anyString()))
                .thenReturn(new RespostaOperadora(false, null, "Transação negada"));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> model.registrarPagamento(5L, FormaPagamento.CARTAO_CREDITO, 71L, new BigDecimal("315")));

        assertTrue(erro.getMessage().contains("recusado"));
        ArgumentCaptor<OcorrenciaCliente> ocorrencia = ArgumentCaptor.forClass(OcorrenciaCliente.class);
        verify(cenario.ocorrenciaClienteDAO).inserir(ocorrencia.capture());
        assertEquals(TipoOcorrencia.PAGAMENTO, ocorrencia.getValue().getTipo());
        assertEquals(7L, ocorrencia.getValue().getClienteId());
        verify(cenario.pagamentoDAO, never()).inserir(any());
        assertEquals(StatusLocacao.EM_ANDAMENTO, locacao.getStatus());
    }

    /**
     * Recusa valor zero, negativo ou acima do saldo devedor.
     */
    @Test
    @DisplayName("CT-PAG-08: recusa valor zero, negativo ou acima do saldo devedor")
    void recusaValorInvalido() {
        assertThrows(RegraNegocioException.class,
                () -> model.registrarPagamento(5L, FormaPagamento.DINHEIRO, null, BigDecimal.ZERO));
        assertThrows(RegraNegocioException.class,
                () -> model.registrarPagamento(5L, FormaPagamento.DINHEIRO, null, new BigDecimal("-1")));
        assertThrows(RegraNegocioException.class,
                () -> model.registrarPagamento(5L, FormaPagamento.DINHEIRO, null, new BigDecimal("315.01")));
        verify(cenario.pagamentoDAO, never()).inserir(any());
    }

    /**
     * Valor coberto por pontos reduz o saldo e o restante quita a locação.
     */
    @Test
    @DisplayName("CT-PAG-09: valor coberto por pontos reduz o saldo e o restante quita a locação")
    void pontosReduzemSaldo() {
        when(fidelidade.valorCobertoPorPontos(5L)).thenReturn(new BigDecimal("300.00"));

        ResultadoPagamento resultado = model.registrarPagamento(5L, FormaPagamento.DINHEIRO, null, new BigDecimal("15"));

        assertTrue(resultado.isLocacaoEncerrada());
        verify(fidelidade).registrarPontosDaLocacao(5L);
    }

    /**
     * Recusa pagamento de locação sem devolução registrada ou já encerrada.
     */
    @Test
    @DisplayName("CT-PAG-10: recusa pagamento de locação sem devolução registrada ou já encerrada")
    void recusaLocacaoQueNaoAguardaPagamento() {
        locacao.setDevolucaoReal(null);
        assertThrows(RegraNegocioException.class,
                () -> model.registrarPagamento(5L, FormaPagamento.DINHEIRO, null, new BigDecimal("10")));

        locacao.setDevolucaoReal(Cenario.AGORA);
        locacao.setStatus(StatusLocacao.ENCERRADA);
        assertThrows(RegraNegocioException.class,
                () -> model.registrarPagamento(5L, FormaPagamento.DINHEIRO, null, new BigDecimal("10")));
    }

    /**
     * Registra problema de pagamento informado pelo agente e exige descrição (RF24).
     */
    @Test
    @DisplayName("CT-PAG-11: registra problema de pagamento informado pelo agente e exige descrição (RF24)")
    void registraProblemaPagamento() {
        assertThrows(RegraNegocioException.class, () -> model.registrarProblemaPagamento(5L, "  "));

        model.registrarProblemaPagamento(5L, "Cliente sem saldo para pagar o atraso");

        ArgumentCaptor<OcorrenciaCliente> ocorrencia = ArgumentCaptor.forClass(OcorrenciaCliente.class);
        verify(cenario.ocorrenciaClienteDAO).inserir(ocorrencia.capture());
        assertEquals(TipoOcorrencia.PAGAMENTO, ocorrencia.getValue().getTipo());
        assertEquals(5L, ocorrencia.getValue().getLocacaoId());
        verify(cenario.auditoriaDAO).inserir(any());
    }

    /**
     * Cartões oferecidos para pagamento excluem o cartão garantidor (RN34).
     */
    @Test
    @DisplayName("CT-PAG-12: cartões oferecidos para pagamento excluem o cartão garantidor (RN34)")
    void cartoesSemGarantidor() {
        when(cenario.cartaoCreditoDAO.listarPorCliente(7L)).thenReturn(List.of(cartao(70L, 7L), cartao(71L, 7L)));

        List<CartaoCredito> cartoes = model.listarCartoesParaPagamento(5L);

        assertEquals(1, cartoes.size());
        assertEquals(71L, cartoes.get(0).getId());
    }

    /**
     * Encerra locação já quitada por pontos e recusa encerrar com saldo devedor.
     */
    @Test
    @DisplayName("CT-PAG-13: encerra locação já quitada por pontos e recusa encerrar com saldo devedor")
    void encerraLocacaoQuitada() {
        assertThrows(RegraNegocioException.class, () -> model.encerrarLocacaoQuitada(5L));

        when(fidelidade.valorCobertoPorPontos(5L)).thenReturn(new BigDecimal("315.00"));
        model.encerrarLocacaoQuitada(5L);

        assertEquals(StatusLocacao.ENCERRADA, locacao.getStatus());
        verify(fidelidade).registrarPontosDaLocacao(5L);
    }

    /**
     * Lista como pendentes apenas locações devolvidas, em andamento e com nota.
     */
    @Test
    @DisplayName("CT-PAG-14: lista como pendentes apenas locações devolvidas, em andamento e com nota")
    void listaNotasPendentes() {
        Locacao semDevolucao = new Locacao();
        semDevolucao.setId(6L);
        semDevolucao.setStatus(StatusLocacao.EM_ANDAMENTO);
        when(cenario.locacaoDAO.listarPorStatus(StatusLocacao.EM_ANDAMENTO)).thenReturn(List.of(locacao, semDevolucao));

        List<SituacaoFinanceira> pendentes = model.listarNotasPendentes();

        assertEquals(1, pendentes.size());
        assertEquals(5L, pendentes.get(0).getLocacao().getId());
        assertEquals(new BigDecimal("315.00"), pendentes.get(0).getSaldo());
    }
}
