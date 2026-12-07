package br.cefet.vocealuga.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.cefet.vocealuga.model.data.dao.RespostaOperadora;
import br.cefet.vocealuga.model.dto.admin.Filial;
import br.cefet.vocealuga.model.dto.customer.CartaoCredito;
import br.cefet.vocealuga.model.dto.customer.Cliente;
import br.cefet.vocealuga.model.dto.customer.Habilitacao;
import br.cefet.vocealuga.model.dto.customer.SeguroMotorista;
import br.cefet.vocealuga.model.dto.enums.OrigemCarro;
import br.cefet.vocealuga.model.dto.enums.StatusAlocacao;
import br.cefet.vocealuga.model.dto.enums.StatusCarro;
import br.cefet.vocealuga.model.dto.enums.StatusContrato;
import br.cefet.vocealuga.model.dto.enums.StatusLocacao;
import br.cefet.vocealuga.model.dto.enums.StatusPreAutorizacao;
import br.cefet.vocealuga.model.dto.enums.StatusReserva;
import br.cefet.vocealuga.model.dto.enums.TipoAlocacao;
import br.cefet.vocealuga.model.dto.enums.TipoAssinatura;
import br.cefet.vocealuga.model.dto.enums.TipoVistoria;
import br.cefet.vocealuga.model.dto.finance.PreAutorizacaoCredito;
import br.cefet.vocealuga.model.dto.fleet.Carro;
import br.cefet.vocealuga.model.dto.fleet.GrupoCarro;
import br.cefet.vocealuga.model.dto.fleet.ModeloCarro;
import br.cefet.vocealuga.model.dto.operation.ChecklistVistoria;
import br.cefet.vocealuga.model.dto.operation.DadosEntrega;
import br.cefet.vocealuga.model.dto.operation.EntregaPendente;
import br.cefet.vocealuga.model.dto.rental.AlocacaoReserva;
import br.cefet.vocealuga.model.dto.rental.AssinaturaAutorizacaoLocacao;
import br.cefet.vocealuga.model.dto.rental.Contrato;
import br.cefet.vocealuga.model.dto.rental.Locacao;
import br.cefet.vocealuga.model.dto.rental.Reserva;
import br.cefet.vocealuga.model.dto.rental.VistoriaCarro;
import br.cefet.vocealuga.model.shared.RegraNegocioException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * Testes de {@link EntregaModel}: entrega do carro (diagrama 05).
 */
class EntregaModelTest {

    private static final ChecklistVistoria VISTORIA_OK =
            new ChecklistVistoria(true, true, true, true, true, true, true, true, true);

    /** Ambiente com DAOs simulados. */
    private Cenario cenario;
    /** Model em teste. */
    private EntregaModel model;
    /** Reserva usada nos testes. */
    private Reserva reserva;
    /** Carro usado nos testes. */
    private Carro carro;
    /** Motorista principal. */
    private Cliente principal;
    /** Motorista adicional. */
    private Cliente adicional;
    /** Habilitação do motorista principal. */
    private Habilitacao habilitacaoPrincipal;
    /** Locação gravada pelo Model durante o teste. */
    private Locacao locacaoGravada;
    /** Contrato gravado pelo Model durante o teste. */
    private Contrato contratoGravado;

    /**
     * Monta a reserva 3 do cliente 10, alocada ao carro 7 na filial 1 (Brasil),
     * com o cliente 11 como possível motorista adicional e a operadora aprovando.
     */
    @BeforeEach
    void preparar() {
    /** Ambiente com DAOs simulados. */
        cenario = new Cenario();
        CalculoTarifaModel calculo = new CalculoTarifaModel(cenario.daos, cenario.relogio, cenario.sessao);
    /** Model em teste. */
        model = new EntregaModel(cenario.daos, cenario.relogio, cenario.sessao, calculo);

        reserva = new Reserva();
        reserva.setId(3L);
        reserva.setClienteId(10L);
        reserva.setFilialRetiradaId(1L);
        reserva.setFilialDevolucaoPrevistaId(1L);
        reserva.setGrupoCarroId(1L);
        reserva.setRetiradaPrevista(Cenario.AGORA);
        reserva.setDevolucaoPrevista(Cenario.AGORA.plusDays(2));
        reserva.setGarantidaCartao(true);
        reserva.setStatus(StatusReserva.ALOCADA);
        when(cenario.reservaDAO.buscarPorId(3L)).thenReturn(Optional.of(reserva));

        carro = new Carro();
        carro.setId(7L);
        carro.setModeloCarroId(3L);
        carro.setOrigem(OrigemCarro.PROPRIO);
        carro.setFilialPresencaId(1L);
        carro.setQuilometragemAtual(15000);
        carro.setStatus(StatusCarro.RESERVADO);
        when(cenario.carroDAO.buscarPorId(7L)).thenReturn(Optional.of(carro));

        AlocacaoReserva alocacao = new AlocacaoReserva();
        alocacao.setReservaId(3L);
        alocacao.setCarroId(7L);
        alocacao.setTipo(TipoAlocacao.NORMAL);
        alocacao.setStatus(StatusAlocacao.ATIVA);
        when(cenario.alocacaoReservaDAO.buscarAtivaPorReserva(3L)).thenReturn(Optional.of(alocacao));

        ModeloCarro modelo = new ModeloCarro();
        modelo.setId(3L);
        modelo.setGrupoCarroId(1L);
        modelo.setNome("Onix");
        when(cenario.modeloCarroDAO.buscarPorId(3L)).thenReturn(Optional.of(modelo));
        GrupoCarro grupo = new GrupoCarro();
        grupo.setId(1L);
        grupo.setCodigo("A");
        grupo.setOrdemUpgrade(1);
        grupo.setTarifaDiaria(new BigDecimal("100.00"));
        grupo.setTarifaHora(new BigDecimal("10.00"));
        when(cenario.grupoCarroDAO.buscarPorId(1L)).thenReturn(Optional.of(grupo));

        Filial filial = new Filial();
        filial.setId(1L);
        filial.setNome("Centro");
        filial.setPais("Brasil");
        filial.setAtiva(true);
        when(cenario.filialDAO.buscarPorId(1L)).thenReturn(Optional.of(filial));

        principal = motorista(10L, "Ana Lima");
        habilitacaoPrincipal = cenario.habilitacaoDAO.listarPorCliente(10L).get(0);
        adicional = motorista(11L, "Bruno Reis");
        cartao(5L, 10L, "tok_ok");
        cartao(6L, 10L, "NEG_tok");
        cartao(8L, 30L, "tok_outro");

        when(cenario.operadoraCartaoDAO.solicitarPreAutorizacao(any(), any()))
                .thenAnswer(chamada -> chamada.<CartaoCredito>getArgument(0).getTokenReferencia().startsWith("NEG")
                        ? new RespostaOperadora(false, null, "Transação negada")
                        : new RespostaOperadora(true, "PRE-1", "Aprovada"));

        doAnswer(chamada -> {
            locacaoGravada = chamada.getArgument(0);
            locacaoGravada.setId(50L);
            return 50L;
        }).when(cenario.locacaoDAO).inserir(any());
        when(cenario.locacaoDAO.buscarPorReserva(3L)).thenAnswer(chamada -> Optional.ofNullable(locacaoGravada));
        when(cenario.locacaoDAO.buscarPorId(50L)).thenAnswer(chamada -> Optional.ofNullable(locacaoGravada));
        doAnswer(chamada -> {
            contratoGravado = chamada.getArgument(0);
            contratoGravado.setId(60L);
            return 60L;
        }).when(cenario.contratoDAO).inserir(any());
        when(cenario.contratoDAO.buscarPorLocacao(50L)).thenAnswer(chamada -> Optional.ofNullable(contratoGravado));
    }

    /**
     * Cadastra nos mocks um motorista apto: 45 anos, habilitado desde 2000 e com
     * seguro que cobre o Brasil.
     *
     * @param id   identificador do cliente
     * @param nome nome do cliente
     * @return cliente criado
     */
    private Cliente motorista(Long id, String nome) {
        Cliente cliente = new Cliente();
        cliente.setId(id);
        cliente.setNome(nome);
        cliente.setDataNascimento(LocalDate.of(1980, 1, 1));
        when(cenario.clienteDAO.buscarPorId(id)).thenReturn(Optional.of(cliente));
        Habilitacao habilitacao = new Habilitacao();
        habilitacao.setClienteId(id);
        habilitacao.setDataPrimeiraHabilitacao(LocalDate.of(2000, 1, 1));
        habilitacao.setDataValidade(LocalDate.of(2030, 1, 1));
        when(cenario.habilitacaoDAO.listarPorCliente(id)).thenReturn(List.of(habilitacao));
        SeguroMotorista seguro = new SeguroMotorista();
        seguro.setClienteId(id);
        seguro.setPaisesCobertos("Argentina, Brasil");
        seguro.setDataValidade(LocalDate.of(2026, 1, 1));
        when(cenario.seguroMotoristaDAO.listarPorCliente(id)).thenReturn(List.of(seguro));
        return cliente;
    }

    /**
     * @param id        identificador do cartão
     * @param clienteId titular
     * @param token     token; começando por NEG a operadora nega
     */
    private void cartao(Long id, Long clienteId, String token) {
        CartaoCredito cartao = new CartaoCredito();
        cartao.setId(id);
        cartao.setClienteId(clienteId);
        cartao.setTokenReferencia(token);
        when(cenario.cartaoCreditoDAO.buscarPorId(id)).thenReturn(Optional.of(cartao));
    }

    /**
     * @param cartaoId cartão garantidor
     * @return dados válidos de entrega da reserva 3 com o cliente 11 como adicional
     */
    private DadosEntrega dados(Long cartaoId) {
        return new DadosEntrega(3L, null, List.of(11L), 10L, cartaoId, true, VISTORIA_OK, "Sem avarias");
    }

    /**
     * Entrega a partir de reserva alocada libera o carro e registra contrato, assinaturas e vistoria.
     */
    @Test
    @DisplayName("CT-ENT-01: entrega a partir de reserva alocada libera o carro e registra contrato, assinaturas e vistoria")
    void entregaCompleta() {
        Locacao locacao = model.realizarEntrega(dados(5L));

        assertEquals(StatusLocacao.EM_ANDAMENTO, locacao.getStatus());
        assertEquals(3L, locacao.getReservaId());
        assertEquals(7L, locacao.getCarroId());
        assertEquals(Cenario.AGORA, locacao.getRetiradaReal());
        assertEquals(15000, locacao.getKmSaida());
        assertEquals(StatusCarro.LOCADO, carro.getStatus());
        assertNull(carro.getFilialPresencaId());
        assertEquals(StatusReserva.ATENDIDA, reserva.getStatus());
        assertEquals(StatusContrato.ASSINADO, contratoGravado.getStatus());
        assertEquals(Cenario.AGORA, contratoGravado.getAssinadoEm());
        assertEquals(10L, contratoGravado.getClientePrincipalId());
        assertEquals(new BigDecimal("210.00"), contratoGravado.getValorEstimado());

        ArgumentCaptor<PreAutorizacaoCredito> pre = ArgumentCaptor.forClass(PreAutorizacaoCredito.class);
        verify(cenario.preAutorizacaoCreditoDAO).inserir(pre.capture());
        assertEquals(StatusPreAutorizacao.AUTORIZADA, pre.getValue().getStatus());
        assertEquals("PRE-1", pre.getValue().getCodigoReferencia());
        assertEquals(new BigDecimal("210.00"), pre.getValue().getValor());

        ArgumentCaptor<AssinaturaAutorizacaoLocacao> assinaturas = ArgumentCaptor.forClass(AssinaturaAutorizacaoLocacao.class);
        verify(cenario.assinaturaAutorizacaoLocacaoDAO, times(2)).inserir(assinaturas.capture());
        assertEquals(TipoAssinatura.PRINCIPAL, assinaturas.getAllValues().get(0).getTipo());
        assertEquals(10L, assinaturas.getAllValues().get(0).getClienteId());
        assertEquals(TipoAssinatura.ADICIONAL, assinaturas.getAllValues().get(1).getTipo());
        assertEquals(11L, assinaturas.getAllValues().get(1).getClienteId());

        ArgumentCaptor<VistoriaCarro> vistoria = ArgumentCaptor.forClass(VistoriaCarro.class);
        verify(cenario.vistoriaCarroDAO).inserir(vistoria.capture());
        assertEquals(TipoVistoria.PRE_ENTREGA, vistoria.getValue().getTipo());
        assertTrue(vistoria.getValue().getAprovada());
        assertTrue(vistoria.getValue().getCondicoes().contains("Sem avarias"));
        verify(cenario.carroDAO).atualizar(carro);
        verify(cenario.reservaDAO).atualizar(reserva);
    }

    /**
     * Reserva sem carro alocado informa ausência de carro alocado.
     */
    @Test
    @DisplayName("CT-ENT-02: reserva sem carro alocado informa ausência de carro alocado")
    void ausenciaDeCarroAlocado() {
        when(cenario.alocacaoReservaDAO.buscarAtivaPorReserva(3L)).thenReturn(Optional.empty());

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.realizarEntrega(dados(5L)));

        assertTrue(erro.getMessage().startsWith("Ausência de carro alocado"));
        verify(cenario.locacaoDAO, never()).inserir(any());
    }

    /**
     * Bloqueia quando o motorista responsável não está autorizado na locação.
     */
    @Test
    @DisplayName("CT-ENT-03: bloqueia quando o motorista responsável não está autorizado na locação")
    void responsavelNaoAutorizado() {
        DadosEntrega dados = new DadosEntrega(3L, null, List.of(), 11L, 5L, true, VISTORIA_OK, null);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.realizarEntrega(dados));

        assertTrue(erro.getMessage().contains("não está autorizado"));
        verify(cenario.operadoraCartaoDAO, never()).solicitarPreAutorizacao(any(), any());
    }

    /**
     * Bloqueia quando o responsável tem habilitação vencida (RNF09).
     */
    @Test
    @DisplayName("CT-ENT-04: bloqueia quando o responsável tem habilitação vencida (RNF09)")
    void habilitacaoVencida() {
        habilitacaoPrincipal.setDataValidade(LocalDate.of(2025, 1, 1));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.realizarEntrega(dados(5L)));

        assertTrue(erro.getMessage().contains("Ana Lima: não possui habilitação válida"));
    }

    /**
     * Bloqueia quando o responsável é habilitado há menos de um ano (RN17).
     */
    @Test
    @DisplayName("CT-ENT-05: bloqueia quando o responsável é habilitado há menos de um ano (RN17)")
    void habilitacaoRecente() {
        habilitacaoPrincipal.setDataPrimeiraHabilitacao(LocalDate.of(2024, 9, 1));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.realizarEntrega(dados(5L)));

        assertTrue(erro.getMessage().contains("menos de 1 ano"));
    }

    /**
     * Bloqueia quando motorista adicional tem 25 anos ou menos (RN17).
     */
    @Test
    @DisplayName("CT-ENT-06: bloqueia quando motorista adicional tem 25 anos ou menos (RN17)")
    void adicionalJovem() {
        adicional.setDataNascimento(LocalDate.of(1999, 6, 1));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.realizarEntrega(dados(5L)));

        assertTrue(erro.getMessage().contains("Bruno Reis: tem 25 anos"));
    }

    /**
     * Bloqueia quando a apólice do motorista não cobre o país da filial (RNF10).
     */
    @Test
    @DisplayName("CT-ENT-07: bloqueia quando a apólice do motorista não cobre o país da filial (RNF10)")
    void seguroNaoCobrePais() {
        SeguroMotorista seguro = new SeguroMotorista();
        seguro.setPaisesCobertos("Uruguai");
        seguro.setDataValidade(LocalDate.of(2026, 1, 1));
        when(cenario.seguroMotoristaDAO.listarPorCliente(11L)).thenReturn(List.of(seguro));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.realizarEntrega(dados(5L)));

        assertTrue(erro.getMessage().contains("RNF10"));
        assertTrue(erro.getMessage().contains("Bruno Reis"));
    }

    /**
     * Bloqueia quando o responsável já possui outro carro alugado (RN16).
     */
    @Test
    @DisplayName("CT-ENT-08: bloqueia quando o responsável já possui outro carro alugado (RN16)")
    void responsavelComOutroCarro() {
        Locacao outra = new Locacao();
        outra.setId(5L);
        outra.setStatus(StatusLocacao.EM_ANDAMENTO);
        when(cenario.locacaoDAO.listarPorCliente(10L)).thenReturn(List.of(outra));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.realizarEntrega(dados(5L)));

        assertTrue(erro.getMessage().contains("RN16"));
        verify(cenario.operadoraCartaoDAO, never()).solicitarPreAutorizacao(any(), any());
    }

    /**
     * Rejeita cartão garantidor que não pertence a um motorista autorizado.
     */
    @Test
    @DisplayName("CT-ENT-09: rejeita cartão garantidor que não pertence a um motorista autorizado")
    void cartaoDeTerceiro() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.realizarEntrega(dados(8L)));

        assertTrue(erro.getMessage().startsWith("Cartão garantidor rejeitado"));
        verify(cenario.operadoraCartaoDAO, never()).solicitarPreAutorizacao(any(), any());
        assertEquals(StatusCarro.RESERVADO, carro.getStatus());
    }

    /**
     * Pré-autorização negada registra a tentativa e não libera o carro (RN25).
     */
    @Test
    @DisplayName("CT-ENT-10: pré-autorização negada registra a tentativa e não libera o carro (RN25)")
    void preAutorizacaoNegada() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.realizarEntrega(dados(6L)));

        assertTrue(erro.getMessage().contains("Informe outro cartão"));
        ArgumentCaptor<PreAutorizacaoCredito> pre = ArgumentCaptor.forClass(PreAutorizacaoCredito.class);
        verify(cenario.preAutorizacaoCreditoDAO).inserir(pre.capture());
        assertEquals(StatusPreAutorizacao.NEGADA, pre.getValue().getStatus());
        assertEquals(StatusLocacao.PROGRAMADA, locacaoGravada.getStatus());
        assertEquals(StatusCarro.RESERVADO, carro.getStatus());
    }

    /**
     * Após cartão negado, entrega com outro cartão e atualiza o garantidor do contrato.
     */
    @Test
    @DisplayName("CT-ENT-11: após cartão negado, entrega com outro cartão e atualiza o garantidor do contrato")
    void trocaDeCartao() {
        assertThrows(RegraNegocioException.class, () -> model.realizarEntrega(dados(6L)));

        Locacao locacao = model.realizarEntrega(dados(5L));

        assertEquals(StatusLocacao.EM_ANDAMENTO, locacao.getStatus());
        assertEquals(5L, contratoGravado.getCartaoGarantiaId());
        verify(cenario.locacaoDAO, times(1)).inserir(any());
        verify(cenario.contratoDAO, times(1)).inserir(any());
    }

    /**
     * Motorista inapto bloqueia a entrega e libera o crédito pré-autorizado (RN26).
     */
    @Test
    @DisplayName("CT-ENT-12: motorista inapto bloqueia a entrega e libera o crédito pré-autorizado (RN26)")
    void motoristaInapto() {
        DadosEntrega dados = new DadosEntrega(3L, null, List.of(11L), 10L, 5L, false, VISTORIA_OK, null);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.realizarEntrega(dados));

        assertTrue(erro.getMessage().contains("RN26"));
        verify(cenario.operadoraCartaoDAO).cancelarPreAutorizacao("PRE-1");
        ArgumentCaptor<PreAutorizacaoCredito> pre = ArgumentCaptor.forClass(PreAutorizacaoCredito.class);
        verify(cenario.preAutorizacaoCreditoDAO).inserir(pre.capture());
        assertEquals(StatusPreAutorizacao.CANCELADA, pre.getValue().getStatus());
        assertEquals(StatusCarro.RESERVADO, carro.getStatus());
    }

    /**
     * Vistoria pré-entrega com pendência bloqueia a entrega e registra a vistoria reprovada (RN27).
     */
    @Test
    @DisplayName("CT-ENT-13: vistoria pré-entrega com pendência bloqueia a entrega e registra a vistoria reprovada (RN27)")
    void vistoriaReprovada() {
        ChecklistVistoria pendente = new ChecklistVistoria(true, false, true, true, true, true, false, true, true);
        DadosEntrega dados = new DadosEntrega(3L, null, List.of(), 10L, 5L, true, pendente, null);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.realizarEntrega(dados));

        assertTrue(erro.getMessage().contains("freios, tanque cheio"));
        ArgumentCaptor<VistoriaCarro> vistoria = ArgumentCaptor.forClass(VistoriaCarro.class);
        verify(cenario.vistoriaCarroDAO).inserir(vistoria.capture());
        assertFalse(vistoria.getValue().getAprovada());
        verify(cenario.operadoraCartaoDAO).cancelarPreAutorizacao("PRE-1");
        assertEquals(StatusLocacao.PROGRAMADA, locacaoGravada.getStatus());
    }

    /**
     * Entrega de locação imediata programada usa o contrato já existente.
     */
    @Test
    @DisplayName("CT-ENT-14: entrega de locação imediata programada usa o contrato já existente")
    void entregaLocacaoImediata() {
        Locacao imediata = new Locacao();
        imediata.setId(70L);
        imediata.setCarroId(7L);
        imediata.setFilialRetiradaId(1L);
        imediata.setFilialDevolucaoPrevistaId(1L);
        imediata.setRetiradaPrevista(Cenario.AGORA);
        imediata.setDevolucaoPrevista(Cenario.AGORA.plusDays(1));
        imediata.setStatus(StatusLocacao.PROGRAMADA);
        when(cenario.locacaoDAO.buscarPorId(70L)).thenReturn(Optional.of(imediata));
        Contrato contrato = new Contrato();
        contrato.setId(80L);
        contrato.setLocacaoId(70L);
        contrato.setClientePrincipalId(10L);
        contrato.setCartaoGarantiaId(5L);
        contrato.setValorEstimado(new BigDecimal("105.00"));
        contrato.setStatus(StatusContrato.PENDENTE);
        when(cenario.contratoDAO.buscarPorLocacao(70L)).thenReturn(Optional.of(contrato));

        Locacao locacao = model.realizarEntrega(new DadosEntrega(null, 70L, List.of(), 10L, 5L, true, VISTORIA_OK, null));

        assertEquals(StatusLocacao.EM_ANDAMENTO, locacao.getStatus());
        assertEquals(StatusContrato.ASSINADO, contrato.getStatus());
        verify(cenario.contratoDAO, never()).inserir(any());
        verify(cenario.operadoraCartaoDAO).solicitarPreAutorizacao(any(), eq(new BigDecimal("105.00")));
        verify(cenario.reservaDAO, never()).atualizar(any());
    }

    /**
     * Recusa entrega de reserva cuja retirada está prevista para outro dia.
     */
    @Test
    @DisplayName("CT-ENT-15: recusa entrega de reserva cuja retirada está prevista para outro dia")
    void reservaDeOutroDia() {
        reserva.setRetiradaPrevista(Cenario.AGORA.plusDays(1));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.realizarEntrega(dados(5L)));

        assertTrue(erro.getMessage().contains("está prevista para 11/03/2025"));
    }

    /**
     * Recusa entrega de locação que não está programada.
     */
    @Test
    @DisplayName("CT-ENT-16: recusa entrega de locação que não está programada")
    void locacaoNaoProgramada() {
        Locacao encerrada = new Locacao();
        encerrada.setId(71L);
        encerrada.setStatus(StatusLocacao.ENCERRADA);
        when(cenario.locacaoDAO.buscarPorId(71L)).thenReturn(Optional.of(encerrada));

        assertThrows(RegraNegocioException.class,
                () -> model.realizarEntrega(new DadosEntrega(null, 71L, List.of(), 10L, 5L, true, VISTORIA_OK, null)));
    }

    /**
     * Lista reservas alocadas até hoje sem locação e locações programadas da filial.
     */
    @Test
    @DisplayName("CT-ENT-17: lista reservas alocadas até hoje sem locação e locações programadas da filial")
    void listaEntregasPendentes() {
        Reserva amanha = new Reserva();
        amanha.setId(4L);
        amanha.setClienteId(11L);
        amanha.setFilialRetiradaId(1L);
        amanha.setRetiradaPrevista(Cenario.AGORA.plusDays(1));
        when(cenario.reservaDAO.listarPorStatus(StatusReserva.ALOCADA)).thenReturn(List.of(reserva, amanha));
        Locacao imediata = new Locacao();
        imediata.setId(70L);
        imediata.setCarroId(7L);
        imediata.setFilialRetiradaId(1L);
        imediata.setRetiradaPrevista(Cenario.AGORA.minusHours(1));
        imediata.setDevolucaoPrevista(Cenario.AGORA.plusDays(1));
        imediata.setStatus(StatusLocacao.PROGRAMADA);
        when(cenario.locacaoDAO.listarPorStatus(StatusLocacao.PROGRAMADA)).thenReturn(List.of(imediata));
        Contrato contrato = new Contrato();
        contrato.setClientePrincipalId(11L);
        contrato.setValorEstimado(new BigDecimal("105.00"));
        when(cenario.contratoDAO.buscarPorLocacao(70L)).thenReturn(Optional.of(contrato));

        List<EntregaPendente> pendentes = model.listarEntregasPendentes();

        assertEquals(2, pendentes.size());
        assertEquals(70L, pendentes.get(0).getLocacaoId());
        assertEquals("Bruno Reis", pendentes.get(0).getCliente());
        assertEquals(3L, pendentes.get(1).getReservaId());
        assertEquals(new BigDecimal("210.00"), pendentes.get(1).getValorEstimado());
        assertTrue(pendentes.get(1).getCarro().contains("Onix"));
    }
}
