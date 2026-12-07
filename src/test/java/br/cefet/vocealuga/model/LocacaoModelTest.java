package br.cefet.vocealuga.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.cefet.vocealuga.model.dto.admin.Filial;
import br.cefet.vocealuga.model.dto.customer.CartaoCredito;
import br.cefet.vocealuga.model.dto.customer.Cliente;
import br.cefet.vocealuga.model.dto.customer.Habilitacao;
import br.cefet.vocealuga.model.dto.customer.ListaNegra;
import br.cefet.vocealuga.model.dto.enums.StatusContrato;
import br.cefet.vocealuga.model.dto.enums.StatusLocacao;
import br.cefet.vocealuga.model.dto.fleet.Carro;
import br.cefet.vocealuga.model.dto.fleet.GrupoCarro;
import br.cefet.vocealuga.model.dto.fleet.ModeloCarro;
import br.cefet.vocealuga.model.dto.operation.CarroDisponivel;
import br.cefet.vocealuga.model.dto.operation.DadosLocacaoImediata;
import br.cefet.vocealuga.model.dto.rental.Contrato;
import br.cefet.vocealuga.model.dto.rental.Locacao;
import br.cefet.vocealuga.model.shared.RegraNegocioException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * Testes de {@link LocacaoModel}: aluguel imediato sem reserva (diagrama 04).
 */
class LocacaoModelTest {

    /** Devolução prevista usada nos testes. */
    private static final LocalDateTime DEVOLUCAO = Cenario.AGORA.plusDays(2);

    /** Ambiente com DAOs simulados. */
    private Cenario cenario;
    /** Model em teste. */
    private LocacaoModel model;
    /** Cliente usado nos testes. */
    private Cliente cliente;
    /** Habilitação do cliente usado nos testes. */
    private Habilitacao habilitacao;

    /**
     * Monta um cliente apto, a filial 1, o grupo 1 e o cartão 5 do cliente.
     */
    @BeforeEach
    void preparar() {
    /** Ambiente com DAOs simulados. */
        cenario = new Cenario();
        CalculoTarifaModel calculo = new CalculoTarifaModel(cenario.daos, cenario.relogio, cenario.sessao);
    /** Model em teste. */
        model = new LocacaoModel(cenario.daos, cenario.relogio, cenario.sessao, calculo);

        cliente = new Cliente();
        cliente.setId(10L);
        cliente.setNome("Ana Lima");
        cliente.setDataNascimento(LocalDate.of(1980, 1, 1));
        when(cenario.clienteDAO.buscarPorId(10L)).thenReturn(Optional.of(cliente));

        habilitacao = new Habilitacao();
        habilitacao.setClienteId(10L);
        habilitacao.setDataPrimeiraHabilitacao(LocalDate.of(2000, 1, 1));
        habilitacao.setDataValidade(LocalDate.of(2030, 1, 1));
        when(cenario.habilitacaoDAO.listarPorCliente(10L)).thenReturn(List.of(habilitacao));

        Filial filial = new Filial();
        filial.setId(1L);
        filial.setNome("Centro");
        filial.setPais("Brasil");
        filial.setAtiva(true);
        when(cenario.filialDAO.buscarPorId(1L)).thenReturn(Optional.of(filial));

        GrupoCarro grupo = new GrupoCarro();
        grupo.setId(1L);
        grupo.setCodigo("A");
        grupo.setTarifaDiaria(new BigDecimal("100.00"));
        grupo.setTarifaHora(new BigDecimal("10.00"));
        when(cenario.grupoCarroDAO.buscarPorId(1L)).thenReturn(Optional.of(grupo));

        CartaoCredito cartao = new CartaoCredito();
        cartao.setId(5L);
        cartao.setClienteId(10L);
        when(cenario.cartaoCreditoDAO.buscarPorId(5L)).thenReturn(Optional.of(cartao));

        doAnswer(chamada -> {
            chamada.<Locacao>getArgument(0).setId(77L);
            return 77L;
        }).when(cenario.locacaoDAO).inserir(any());
    }

    /**
     * @param id identificador do carro
     * @param km quilometragem atual
     * @return carro do modelo 3
     */
    private Carro carro(long id, int km) {
        Carro carro = new Carro();
        carro.setId(id);
        carro.setModeloCarroId(3L);
        carro.setQuilometragemAtual(km);
        return carro;
    }

    /**
     * @return dados válidos de locação imediata do cliente 10 no grupo 1
     */
    private DadosLocacaoImediata dados() {
        return new DadosLocacaoImediata(10L, null, 1L, DEVOLUCAO, 5L);
    }

    /**
     * Registra locação imediata programada com o carro de menor quilometragem e contrato pendente.
     */
    @Test
    @DisplayName("CT-LOC-01: registra locação imediata programada com o carro de menor quilometragem e contrato pendente")
    void registraLocacaoComCarroDeMenorKm() {
        when(cenario.carroDAO.listarLivres(1L, 1L, Cenario.AGORA, DEVOLUCAO))
                .thenReturn(List.of(carro(1L, 30000), carro(2L, 12000), carro(3L, 25000)));

        Locacao locacao = model.registrarLocacaoImediata(dados());

        assertEquals(2L, locacao.getCarroId());
        assertEquals(StatusLocacao.PROGRAMADA, locacao.getStatus());
        assertNull(locacao.getReservaId());
        assertEquals(Cenario.AGORA, locacao.getRetiradaPrevista());
        assertEquals(1L, locacao.getFilialRetiradaId());
        assertEquals(1L, locacao.getFilialDevolucaoPrevistaId());
        ArgumentCaptor<Contrato> contrato = ArgumentCaptor.forClass(Contrato.class);
        verify(cenario.contratoDAO).inserir(contrato.capture());
        assertEquals(77L, contrato.getValue().getLocacaoId());
        assertEquals(10L, contrato.getValue().getClientePrincipalId());
        assertEquals(5L, contrato.getValue().getCartaoGarantiaId());
        assertEquals(StatusContrato.PENDENTE, contrato.getValue().getStatus());
        assertEquals(new BigDecimal("210.00"), contrato.getValue().getValorEstimado());
        verify(cenario.auditoriaDAO).inserir(any());
    }

    /**
     * Havendo um único carro livre, seleciona esse carro.
     */
    @Test
    @DisplayName("CT-LOC-02: havendo um único carro livre, seleciona esse carro")
    void selecionaUnicoCarro() {
        when(cenario.carroDAO.listarLivres(1L, 1L, Cenario.AGORA, DEVOLUCAO)).thenReturn(List.of(carro(9L, 50000)));

        Locacao locacao = model.registrarLocacaoImediata(dados());

        assertEquals(9L, locacao.getCarroId());
    }

    /**
     * Sem carro livre do grupo, informa indisponibilidade para aluguel imediato.
     */
    @Test
    @DisplayName("CT-LOC-03: sem carro livre do grupo, informa indisponibilidade para aluguel imediato")
    void informaIndisponibilidade() {
        when(cenario.carroDAO.listarLivres(1L, 1L, Cenario.AGORA, DEVOLUCAO)).thenReturn(List.of());

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.registrarLocacaoImediata(dados()));

        assertTrue(erro.getMessage().startsWith("Indisponibilidade para aluguel imediato"));
        verify(cenario.locacaoDAO, never()).inserir(any());
    }

    /**
     * Recusa cliente não cadastrado.
     */
    @Test
    @DisplayName("CT-LOC-04: recusa cliente não cadastrado")
    void recusaClienteNaoCadastrado() {
        DadosLocacaoImediata dados = new DadosLocacaoImediata(99L, null, 1L, DEVOLUCAO, 5L);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.registrarLocacaoImediata(dados));

        assertTrue(erro.getMessage().contains("não cadastrado"));
    }

    /**
     * Recusa cliente na lista negra (RN15).
     */
    @Test
    @DisplayName("CT-LOC-05: recusa cliente na lista negra (RN15)")
    void recusaListaNegra() {
        when(cenario.listaNegraDAO.buscarAtivaPorCliente(10L)).thenReturn(Optional.of(new ListaNegra()));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.registrarLocacaoImediata(dados()));

        assertTrue(erro.getMessage().contains("RN15"));
        verify(cenario.locacaoDAO, never()).inserir(any());
    }

    /**
     * Recusa cliente que já está de posse de outro carro (RN16).
     */
    @Test
    @DisplayName("CT-LOC-06: recusa cliente que já está de posse de outro carro (RN16)")
    void recusaClienteComCarro() {
        Locacao outra = new Locacao();
        outra.setId(5L);
        outra.setStatus(StatusLocacao.EM_ANDAMENTO);
        when(cenario.locacaoDAO.listarPorCliente(10L)).thenReturn(List.of(outra));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.registrarLocacaoImediata(dados()));

        assertTrue(erro.getMessage().contains("RN16"));
    }

    /**
     * Recusa cliente com locação programada no mesmo período (RN16).
     */
    @Test
    @DisplayName("CT-LOC-07: recusa cliente com locação programada no mesmo período (RN16)")
    void recusaLocacaoNoPeriodo() {
        when(cenario.locacaoDAO.existeLocacaoDoClienteNoPeriodo(10L, Cenario.AGORA, DEVOLUCAO)).thenReturn(true);

        assertThrows(RegraNegocioException.class, () -> model.registrarLocacaoImediata(dados()));
        verify(cenario.locacaoDAO, never()).inserir(any());
    }

    /**
     * Recusa devolução prevista anterior ao momento da retirada.
     */
    @Test
    @DisplayName("CT-LOC-08: recusa devolução prevista anterior ao momento da retirada")
    void recusaPeriodoInvalido() {
        DadosLocacaoImediata dados = new DadosLocacaoImediata(10L, null, 1L, Cenario.AGORA.minusHours(1), 5L);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.registrarLocacaoImediata(dados));

        assertTrue(erro.getMessage().contains("devolução prevista"));
    }

    /**
     * Recusa motorista com 25 anos ou menos (RN17).
     */
    @Test
    @DisplayName("CT-LOC-09: recusa motorista com 25 anos ou menos (RN17)")
    void recusaMotoristaJovem() {
        cliente.setDataNascimento(LocalDate.of(2000, 1, 1));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.registrarLocacaoImediata(dados()));

        assertTrue(erro.getMessage().contains("idade"));
    }

    /**
     * Recusa motorista com habilitação vencida na data da retirada (RN17).
     */
    @Test
    @DisplayName("CT-LOC-10: recusa motorista com habilitação vencida na data da retirada (RN17)")
    void recusaHabilitacaoVencida() {
        habilitacao.setDataValidade(LocalDate.of(2025, 3, 9));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.registrarLocacaoImediata(dados()));

        assertTrue(erro.getMessage().contains("habilitação válida"));
    }

    /**
     * Recusa motorista habilitado há menos de um ano (RN17).
     */
    @Test
    @DisplayName("CT-LOC-11: recusa motorista habilitado há menos de um ano (RN17)")
    void recusaHabilitacaoRecente() {
        habilitacao.setDataPrimeiraHabilitacao(LocalDate.of(2024, 6, 1));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.registrarLocacaoImediata(dados()));

        assertTrue(erro.getMessage().contains("menos de 1 ano"));
    }

    /**
     * Recusa cartão garantidor que não pertence ao cliente.
     */
    @Test
    @DisplayName("CT-LOC-12: recusa cartão garantidor que não pertence ao cliente")
    void recusaCartaoDeOutroCliente() {
        CartaoCredito alheio = new CartaoCredito();
        alheio.setId(6L);
        alheio.setClienteId(20L);
        when(cenario.cartaoCreditoDAO.buscarPorId(6L)).thenReturn(Optional.of(alheio));
        DadosLocacaoImediata dados = new DadosLocacaoImediata(10L, null, 1L, DEVOLUCAO, 6L);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.registrarLocacaoImediata(dados));

        assertTrue(erro.getMessage().contains("cartão garantidor"));
        verify(cenario.carroDAO, never()).listarLivres(any(), any(), any(), any());
    }

    /**
     * Simulação de disponibilidade lista carros da filial do agente por quilometragem.
     */
    @Test
    @DisplayName("CT-LOC-13: simulação de disponibilidade lista carros da filial do agente por quilometragem")
    void simulaDisponibilidade() {
        ModeloCarro modelo = new ModeloCarro();
        modelo.setNome("Onix");
        when(cenario.modeloCarroDAO.buscarPorId(3L)).thenReturn(Optional.of(modelo));
        when(cenario.carroDAO.listarLivres(eq(1L), eq(1L), eq(Cenario.AGORA), eq(DEVOLUCAO)))
                .thenReturn(List.of(carro(1L, 30000), carro(2L, 12000)));

        List<CarroDisponivel> livres = model.simularDisponibilidade(null, 1L, DEVOLUCAO);

        assertEquals(2, livres.size());
        assertEquals(2L, livres.get(0).getCarro().getId());
        assertEquals("Onix", livres.get(0).getModelo());
    }

    /**
     * A filial de devolução prevista é a filial de retirada; o cliente escolhe onde devolver só na devolução.
     */
    @Test
    @DisplayName("CT-LOC-14: a filial de devolução prevista é a filial de retirada")
    void devolucaoPrevistaNaFilialDeRetirada() {
        when(cenario.carroDAO.listarLivres(1L, 1L, Cenario.AGORA, DEVOLUCAO)).thenReturn(List.of(carro(1L, 100)));

        Locacao locacao = model.registrarLocacaoImediata(new DadosLocacaoImediata(10L, 1L, 1L, DEVOLUCAO, 5L));

        assertEquals(1L, locacao.getFilialDevolucaoPrevistaId());
    }
}
