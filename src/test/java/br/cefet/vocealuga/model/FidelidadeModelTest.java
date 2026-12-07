package br.cefet.vocealuga.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import br.cefet.vocealuga.model.dto.operation.RelatorioRotina;
import br.cefet.vocealuga.model.dto.rental.Contrato;
import br.cefet.vocealuga.model.dto.rental.Locacao;
import br.cefet.vocealuga.model.dto.rental.Reserva;
import br.cefet.vocealuga.model.shared.RegraNegocioException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * Testes de {@link FidelidadeModel}: entrada e acúmulo (diagrama 15), uso de
 * pontos (diagrama 16) e expiração (RN24).
 */
class FidelidadeModelTest {

    /** Cliente participante usado nos testes. */
    private static final Long CLIENTE = 1L;
    /** Conta de pontos do cliente participante. */
    private static final Long CONTA = 5L;

    /** Ambiente com DAOs simulados. */
    private Cenario cenario;
    /** Model em teste. */
    private FidelidadeModel model;
    /** Programa de fidelidade ativo. */
    private ProgramaFidelidade programa;

    /**
     * Monta o cenário com o programa ativo e o cliente cadastrado.
     */
    @BeforeEach
    void preparar() {
    /** Ambiente com DAOs simulados. */
        cenario = new Cenario();
        CalculoTarifaModel calculo = new CalculoTarifaModel(cenario.daos, cenario.relogio, cenario.sessao);
    /** Model em teste. */
        model = new FidelidadeModel(cenario.daos, cenario.relogio, cenario.sessao, calculo);
        programa = new ProgramaFidelidade();
        programa.setId(1L);
        programa.setNome("Você Aluga Mais");
        programa.setLocacoesQualificacao(4);
        programa.setPontosPorReal(new BigDecimal("1.0000"));
        programa.setAtivo(true);
        when(cenario.programaFidelidadeDAO.listarTodos()).thenReturn(List.of(programa));
        when(cenario.programaFidelidadeDAO.buscarPorId(1L)).thenReturn(Optional.of(programa));
        Cliente cliente = new Cliente();
        cliente.setId(CLIENTE);
        cliente.setNome("Ana Lima");
        when(cenario.clienteDAO.buscarPorId(CLIENTE)).thenReturn(Optional.of(cliente));
    }

    /**
     * Torna o cliente participante ativo do programa, com a conta {@link #CONTA}.
     */
    private ClienteFidelidade participar() {
        ClienteFidelidade conta = new ClienteFidelidade();
        conta.setId(CONTA);
        conta.setClienteId(CLIENTE);
        conta.setProgramaFidelidadeId(1L);
        conta.setStatus(StatusClienteFidelidade.ATIVO);
        when(cenario.clienteFidelidadeDAO.buscarAtivaPorCliente(CLIENTE)).thenReturn(Optional.of(conta));
        when(cenario.clienteFidelidadeDAO.listarTodos()).thenReturn(List.of(conta));
        return conta;
    }

    /**
     * Cria um movimento da conta de pontos.
     */
    private MovimentoPontos movimento(TipoMovimentoPontos tipo, int pontos, LocalDateTime quando, LocalDateTime validade) {
        MovimentoPontos m = new MovimentoPontos();
        m.setClienteFidelidadeId(CONTA);
        m.setTipo(tipo);
        m.setPontos(pontos);
        m.setOcorridoEm(quando);
        m.setValidadeEm(validade);
        return m;
    }

    /**
     * Define os movimentos da conta de pontos.
     */
    private void extrato(MovimentoPontos... movimentos) {
        when(cenario.movimentoPontosDAO.listarPorClienteFidelidade(CONTA)).thenReturn(List.of(movimentos));
    }

    /**
     * Cria uma locação com contrato do cliente, nota com uma diária elegível e pagamento.
     */
    private Locacao locacao(Long id, StatusLocacao status, String diarias, String total, String pago) {
        Locacao locacao = new Locacao();
        locacao.setId(id);
        locacao.setStatus(status);
        locacao.setRetiradaPrevista(Cenario.AGORA.minusDays(40));
        locacao.setDevolucaoPrevista(Cenario.AGORA.minusDays(37));
        locacao.setDevolucaoReal(Cenario.AGORA.minusDays(37));
        when(cenario.locacaoDAO.buscarPorId(id)).thenReturn(Optional.of(locacao));
        Contrato contrato = new Contrato();
        contrato.setLocacaoId(id);
        contrato.setClientePrincipalId(CLIENTE);
        when(cenario.contratoDAO.buscarPorLocacao(id)).thenReturn(Optional.of(contrato));
        NotaFiscal nota = new NotaFiscal();
        nota.setId(id * 10);
        nota.setLocacaoId(id);
        nota.setStatus(StatusNotaFiscal.EMITIDA);
        nota.setValorTotal(new BigDecimal(total));
        when(cenario.notaFiscalDAO.buscarPorLocacao(id)).thenReturn(Optional.of(nota));
        NotaFiscalItem diaria = new NotaFiscalItem();
        diaria.setTipo(TipoItemNotaFiscal.DIARIA);
        diaria.setValor(new BigDecimal(diarias));
        diaria.setElegivelPontos(true);
        NotaFiscalItem imposto = new NotaFiscalItem();
        imposto.setTipo(TipoItemNotaFiscal.IMPOSTO);
        imposto.setValor(new BigDecimal(total).subtract(new BigDecimal(diarias)));
        imposto.setElegivelPontos(false);
        when(cenario.notaFiscalItemDAO.listarPorNotaFiscal(id * 10)).thenReturn(List.of(diaria, imposto));
        if (pago != null) {
            Pagamento pagamento = new Pagamento();
            pagamento.setValor(new BigDecimal(pago));
            pagamento.setStatus(StatusPagamento.CONFIRMADO);
            when(cenario.pagamentoDAO.listarPorNotaFiscal(id * 10)).thenReturn(List.of(pagamento));
        }
        return locacao;
    }

    /**
     * Cria uma locação encerrada e totalmente paga.
     */
    private Locacao locacaoPaga(Long id) {
        return locacao(id, StatusLocacao.ENCERRADA, "300.00", "315.00", "315.00");
    }

    /**
     * Movimentos gravados pelo Model durante o teste.
     */
    private List<MovimentoPontos> gravados() {
        ArgumentCaptor<MovimentoPontos> captor = ArgumentCaptor.forClass(MovimentoPontos.class);
        verify(cenario.movimentoPontosDAO, atLeast(0)).inserir(captor.capture());
        return captor.getAllValues();
    }

    /**
     * Cria a reserva 30, confirmada, do grupo 2 (diária de R$ 150,00).
     */
    private Reserva reserva(LocalDateTime criada, LocalDateTime retirada, int dias) {
        Reserva reserva = new Reserva();
        reserva.setId(30L);
        reserva.setClienteId(CLIENTE);
        reserva.setGrupoCarroId(2L);
        reserva.setStatus(StatusReserva.CONFIRMADA);
        reserva.setCriadaEm(criada);
        reserva.setRetiradaPrevista(retirada);
        reserva.setDevolucaoPrevista(retirada.plusDays(dias));
        when(cenario.reservaDAO.buscarPorId(30L)).thenReturn(Optional.of(reserva));
        GrupoCarro grupo = new GrupoCarro();
        grupo.setId(2L);
        grupo.setTarifaDiaria(new BigDecimal("150.00"));
        grupo.setTarifaHora(new BigDecimal("20.00"));
        when(cenario.grupoCarroDAO.buscarPorId(2L)).thenReturn(Optional.of(grupo));
        return reserva;
    }

    /**
     * Registra no programa cliente com 4 locações pagas no último ano e gera os pontos delas (RN19, RN20).
     */
    @Test
    @DisplayName("CT-FID-01: registra no programa cliente com 4 locações pagas no último ano e gera os pontos delas (RN19, RN20)")
    void inscreveClienteQualificado() {
        List<Locacao> locacoes = new ArrayList<>();
        for (long id = 1; id <= 4; id++) {
            locacoes.add(locacaoPaga(id));
        }
        when(cenario.locacaoDAO.listarPorCliente(CLIENTE)).thenReturn(locacoes);
        doAnswer(c -> {
            c.<ClienteFidelidade>getArgument(0).setId(CONTA);
            return CONTA;
        }).when(cenario.clienteFidelidadeDAO).inserir(any());

        ClienteFidelidade conta = model.inscrever(CLIENTE);

        assertEquals(StatusClienteFidelidade.ATIVO, conta.getStatus());
        List<MovimentoPontos> ganhos = gravados();
        assertEquals(4, ganhos.size());
        assertTrue(ganhos.stream().allMatch(m -> m.getTipo() == TipoMovimentoPontos.GANHO && m.getPontos() == 300));
        assertEquals(Cenario.AGORA.plusYears(3), ganhos.get(0).getValidadeEm());
        verify(cenario.auditoriaDAO).inserir(any());
    }

    /**
     * Recusa entrada de cliente com menos de 4 locações pagas no último ano (RN19).
     */
    @Test
    @DisplayName("CT-FID-02: recusa entrada de cliente com menos de 4 locações pagas no último ano (RN19)")
    void recusaClienteNaoQualificado() {
        Locacao antiga = locacaoPaga(4L);
        antiga.setDevolucaoReal(Cenario.AGORA.minusMonths(13));
        List<Locacao> locacoes = List.of(locacaoPaga(1L), locacaoPaga(2L), locacaoPaga(3L), antiga);
        when(cenario.locacaoDAO.listarPorCliente(CLIENTE)).thenReturn(locacoes);

        AnaliseEntradaFidelidade analise = model.analisarEntrada(CLIENTE);
        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.inscrever(CLIENTE));

        assertEquals(3, analise.getLocacoesPagas());
        assertFalse(analise.atendeCriterio());
        assertTrue(erro.getMessage().contains("não atende"));
        verify(cenario.clienteFidelidadeDAO, never()).inserir(any());
    }

    /**
     * Locação encerrada sem pagamento suficiente não conta como paga.
     */
    @Test
    @DisplayName("CT-FID-03: locação encerrada sem pagamento suficiente não conta como paga")
    void locacaoNaoQuitadaNaoConta() {
        Locacao parcial = locacao(4L, StatusLocacao.ENCERRADA, "300.00", "315.00", "100.00");
        List<Locacao> locacoes = List.of(locacaoPaga(1L), locacaoPaga(2L), locacaoPaga(3L), parcial);
        when(cenario.locacaoDAO.listarPorCliente(CLIENTE)).thenReturn(locacoes);

        assertEquals(3, model.analisarEntrada(CLIENTE).getLocacoesPagas());
    }

    /**
     * Recusa registrar cliente que já participa do programa.
     */
    @Test
    @DisplayName("CT-FID-04: recusa registrar cliente que já participa do programa")
    void recusaQuemJaParticipa() {
        ClienteFidelidade conta = participar();
        when(cenario.clienteFidelidadeDAO.buscarPorClienteEPrograma(CLIENTE, 1L)).thenReturn(Optional.of(conta));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.inscrever(CLIENTE));

        assertTrue(erro.getMessage().contains("já está registrado"));
    }

    /**
     * Locação paga de participante gera pontos pelas diárias, com validade de 3 anos (RN20, RN24, RF41).
     */
    @Test
    @DisplayName("CT-FID-05: locação paga de participante gera pontos pelas diárias, com validade de 3 anos (RN20, RN24, RF41)")
    void registraPontosDaLocacaoPaga() {
        participar();
        locacao(7L, StatusLocacao.ENCERRADA, "250.75", "263.29", "263.29");

        model.registrarPontosDaLocacao(7L);

        List<MovimentoPontos> ganhos = gravados();
        assertEquals(1, ganhos.size());
        assertEquals(250, ganhos.get(0).getPontos());
        assertEquals(7L, ganhos.get(0).getLocacaoId());
        assertEquals(Cenario.AGORA.plusYears(3), ganhos.get(0).getValidadeEm());
    }

    /**
     * Cliente que não participa do programa não acumula pontos.
     */
    @Test
    @DisplayName("CT-FID-06: cliente que não participa do programa não acumula pontos")
    void naoParticipanteNaoAcumula() {
        locacaoPaga(7L);

        model.registrarPontosDaLocacao(7L);

        verify(cenario.movimentoPontosDAO, never()).inserir(any());
    }

    /**
     * Locação gratuita (reserva paga com pontos) não gera pontos (RN23).
     */
    @Test
    @DisplayName("CT-FID-07: locação gratuita (reserva paga com pontos) não gera pontos (RN23)")
    void locacaoGratuitaNaoGeraPontos() {
        participar();
        Locacao locacao = locacaoPaga(7L);
        locacao.setReservaId(30L);
        when(cenario.movimentoPontosDAO.listarPorReserva(30L))
                .thenReturn(List.of(movimento(TipoMovimentoPontos.RESGATE, -3000, Cenario.AGORA.minusDays(60), null)));

        model.registrarPontosDaLocacao(7L);

        verify(cenario.movimentoPontosDAO, never()).inserir(any());
    }

    /**
     * Locação que já gerou pontos ou ainda não está paga não gera pontos novamente.
     */
    @Test
    @DisplayName("CT-FID-08: locação que já gerou pontos ou ainda não está paga não gera pontos novamente")
    void naoPontuaDuasVezesNemSemPagamento() {
        participar();
        locacaoPaga(7L);
        when(cenario.movimentoPontosDAO.listarPorLocacao(7L))
                .thenReturn(List.of(movimento(TipoMovimentoPontos.GANHO, 300, Cenario.AGORA.minusDays(1), Cenario.AGORA.plusYears(3))));
        locacao(8L, StatusLocacao.EM_ANDAMENTO, "300.00", "315.00", "315.00");

        model.registrarPontosDaLocacao(7L);
        model.registrarPontosDaLocacao(8L);

        verify(cenario.movimentoPontosDAO, never()).inserir(any());
    }

    /**
     * Saldo válido desconsidera lote vencido e abate resgates dos lotes mais antigos (RN24).
     */
    @Test
    @DisplayName("CT-FID-09: saldo válido desconsidera lote vencido e abate resgates dos lotes mais antigos (RN24)")
    void saldoValidoComFifo() {
        participar();
        extrato(movimento(TipoMovimentoPontos.GANHO, 100, Cenario.AGORA.minusYears(4), Cenario.AGORA.minusYears(1)),
                movimento(TipoMovimentoPontos.GANHO, 500, Cenario.AGORA.minusYears(2), Cenario.AGORA.plusYears(1)),
                movimento(TipoMovimentoPontos.RESGATE, -50, Cenario.AGORA.minusYears(3), null),
                movimento(TipoMovimentoPontos.GANHO, 200, Cenario.AGORA.minusMonths(1), Cenario.AGORA.plusYears(3)),
                movimento(TipoMovimentoPontos.RESGATE, -150, Cenario.AGORA.minusDays(10), null));

        assertEquals(550, model.consultarSaldo(CLIENTE));
        assertTrue(model.isFidelizado(CLIENTE));
        assertEquals(0, model.consultarSaldo(99L));
    }

    /**
     * Resgata locação gratuita com 14 dias de antecedência, cobrindo o custo básico (RN21, RN22).
     */
    @Test
    @DisplayName("CT-FID-10: resgata locação gratuita com 14 dias de antecedência, cobrindo o custo básico (RN21, RN22)")
    void resgataLocacaoGratuita() {
        participar();
        extrato(movimento(TipoMovimentoPontos.GANHO, 5000, Cenario.AGORA.minusMonths(2), Cenario.AGORA.plusYears(3)));
        reserva(Cenario.AGORA, Cenario.AGORA.plusDays(20), 3);

        int pontos = model.resgatarLocacaoGratuita(30L);

        assertEquals(4500, pontos);
        MovimentoPontos resgate = gravados().get(0);
        assertEquals(TipoMovimentoPontos.RESGATE, resgate.getTipo());
        assertEquals(-4500, resgate.getPontos());
        assertEquals(30L, resgate.getReservaId());
    }

    /**
     * Recusa locação gratuita reservada com menos de 14 dias de antecedência (RN22).
     */
    @Test
    @DisplayName("CT-FID-11: recusa locação gratuita reservada com menos de 14 dias de antecedência (RN22)")
    void recusaSemAntecedencia() {
        participar();
        extrato(movimento(TipoMovimentoPontos.GANHO, 5000, Cenario.AGORA.minusMonths(2), Cenario.AGORA.plusYears(3)));
        reserva(Cenario.AGORA.minusDays(2), Cenario.AGORA.plusDays(10), 3);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.resgatarLocacaoGratuita(30L));

        assertTrue(erro.getMessage().contains("antecedência"));
        verify(cenario.movimentoPontosDAO, never()).inserir(any());
    }

    /**
     * Recusa uso por ausência de pontos válidos (só lotes vencidos).
     */
    @Test
    @DisplayName("CT-FID-12: recusa uso por ausência de pontos válidos (só lotes vencidos)")
    void recusaSemPontosValidos() {
        participar();
        extrato(movimento(TipoMovimentoPontos.GANHO, 5000, Cenario.AGORA.minusYears(4), Cenario.AGORA.minusYears(1)));
        reserva(Cenario.AGORA, Cenario.AGORA.plusDays(20), 3);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.resgatarLocacaoGratuita(30L));

        assertTrue(erro.getMessage().contains("pontos válidos"));
    }

    /**
     * Recusa locação gratuita quando o saldo não cobre o custo básico.
     */
    @Test
    @DisplayName("CT-FID-13: recusa locação gratuita quando o saldo não cobre o custo básico")
    void recusaSaldoInsuficiente() {
        participar();
        extrato(movimento(TipoMovimentoPontos.GANHO, 1000, Cenario.AGORA.minusMonths(2), Cenario.AGORA.plusYears(3)));
        reserva(Cenario.AGORA, Cenario.AGORA.plusDays(20), 3);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.resgatarLocacaoGratuita(30L));

        assertTrue(erro.getMessage().contains("4500"));
    }

    /**
     * Recusa uso de pontos por cliente que não participa do programa.
     */
    @Test
    @DisplayName("CT-FID-14: recusa uso de pontos por cliente que não participa do programa")
    void recusaNaoParticipante() {
        reserva(Cenario.AGORA, Cenario.AGORA.plusDays(20), 3);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.resgatarLocacaoGratuita(30L));

        assertTrue(erro.getMessage().contains("não participa"));
    }

    /**
     * Usa pontos no custo básico de locação devolvida e ainda não encerrada (RF42).
     */
    @Test
    @DisplayName("CT-FID-15: usa pontos no custo básico de locação devolvida e ainda não encerrada (RF42)")
    void usaPontosNaLocacao() {
        participar();
        extrato(movimento(TipoMovimentoPontos.GANHO, 2000, Cenario.AGORA.minusMonths(2), Cenario.AGORA.plusYears(3)));
        locacao(9L, StatusLocacao.EM_ANDAMENTO, "300.00", "315.00", null);

        BigDecimal valor = model.usarPontosNaLocacao(9L, 1000);

        assertEquals(new BigDecimal("100.00"), valor);
        MovimentoPontos resgate = gravados().get(0);
        assertEquals(-1000, resgate.getPontos());
        assertEquals(9L, resgate.getLocacaoId());
    }

    /**
     * Recusa pontos acima do custo básico (extras e impostos são pagos em dinheiro ou cartão, RN21).
     */
    @Test
    @DisplayName("CT-FID-16: recusa pontos acima do custo básico (extras e impostos são pagos em dinheiro ou cartão, RN21)")
    void recusaPontosAcimaDasDiarias() {
        participar();
        extrato(movimento(TipoMovimentoPontos.GANHO, 5000, Cenario.AGORA.minusMonths(2), Cenario.AGORA.plusYears(3)));
        locacao(9L, StatusLocacao.EM_ANDAMENTO, "300.00", "315.00", null);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.usarPontosNaLocacao(9L, 3100));

        assertTrue(erro.getMessage().contains("3000"));
    }

    /**
     * Recusa uso de pontos em locação já encerrada.
     */
    @Test
    @DisplayName("CT-FID-17: recusa uso de pontos em locação já encerrada")
    void recusaLocacaoEncerrada() {
        participar();
        locacaoPaga(9L);

        assertThrows(RegraNegocioException.class, () -> model.usarPontosNaLocacao(9L, 100));
    }

    /**
     * Valor coberto soma resgates da locação e da reserva gratuita, limitado às diárias.
     */
    @Test
    @DisplayName("CT-FID-18: valor coberto soma resgates da locação e da reserva gratuita, limitado às diárias")
    void valorCobertoPorPontos() {
        Locacao locacao = locacao(9L, StatusLocacao.EM_ANDAMENTO, "300.00", "400.00", null);
        locacao.setReservaId(30L);
        when(cenario.movimentoPontosDAO.listarPorReserva(30L))
                .thenReturn(List.of(movimento(TipoMovimentoPontos.RESGATE, -4500, Cenario.AGORA.minusDays(30), null)));
        when(cenario.movimentoPontosDAO.listarPorLocacao(9L))
                .thenReturn(List.of(movimento(TipoMovimentoPontos.RESGATE, -100, Cenario.AGORA, null)));

        assertEquals(new BigDecimal("310.00"), model.valorCobertoPorPontos(9L));
        assertEquals(new BigDecimal("0.00"), model.valorCobertoPorPontos(99L));
    }

    /**
     * Expira o restante não consumido de lote com mais de 3 anos (RN24).
     */
    @Test
    @DisplayName("CT-FID-19: expira o restante não consumido de lote com mais de 3 anos (RN24)")
    void expiraPontosVencidos() {
        participar();
        extrato(movimento(TipoMovimentoPontos.GANHO, 400, Cenario.AGORA.minusYears(3).minusDays(5), Cenario.AGORA.minusDays(5)),
                movimento(TipoMovimentoPontos.RESGATE, -150, Cenario.AGORA.minusYears(1), null),
                movimento(TipoMovimentoPontos.GANHO, 300, Cenario.AGORA.minusMonths(1), Cenario.AGORA.plusYears(3)));

        RelatorioRotina relatorio = model.expirarPontos();

        MovimentoPontos expiracao = gravados().get(0);
        assertEquals(TipoMovimentoPontos.EXPIRACAO, expiracao.getTipo());
        assertEquals(-250, expiracao.getPontos());
        assertEquals(1, relatorio.getLinhas().size());
        assertTrue(relatorio.getLinhas().get(0).contains("Ana Lima"));
    }

    /**
     * Não expira de novo lote já baixado.
     */
    @Test
    @DisplayName("CT-FID-20: não expira de novo lote já baixado")
    void naoExpiraDuasVezes() {
        participar();
        extrato(movimento(TipoMovimentoPontos.GANHO, 400, Cenario.AGORA.minusYears(3).minusDays(5), Cenario.AGORA.minusDays(5)),
                movimento(TipoMovimentoPontos.EXPIRACAO, -400, Cenario.AGORA.minusDays(4), null));

        RelatorioRotina relatorio = model.expirarPontos();

        verify(cenario.movimentoPontosDAO, times(0)).inserir(any());
        assertTrue(relatorio.getLinhas().isEmpty());
    }
}
