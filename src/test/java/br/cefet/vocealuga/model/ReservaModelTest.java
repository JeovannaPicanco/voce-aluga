package br.cefet.vocealuga.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.cefet.vocealuga.model.dto.admin.Auditoria;
import br.cefet.vocealuga.model.dto.admin.Filial;
import br.cefet.vocealuga.model.dto.admin.FilialGrupoCota;
import br.cefet.vocealuga.model.dto.customer.Cliente;
import br.cefet.vocealuga.model.dto.customer.ListaNegra;
import br.cefet.vocealuga.model.dto.enums.OrigemCarro;
import br.cefet.vocealuga.model.dto.enums.StatusAlocacao;
import br.cefet.vocealuga.model.dto.enums.StatusCarro;
import br.cefet.vocealuga.model.dto.enums.StatusContrato;
import br.cefet.vocealuga.model.dto.enums.StatusLocacao;
import br.cefet.vocealuga.model.dto.enums.StatusPreAutorizacao;
import br.cefet.vocealuga.model.dto.enums.StatusReserva;
import br.cefet.vocealuga.model.dto.finance.PreAutorizacaoCredito;
import br.cefet.vocealuga.model.dto.fleet.Carro;
import br.cefet.vocealuga.model.dto.fleet.GrupoCarro;
import br.cefet.vocealuga.model.dto.fleet.ModeloCarro;
import br.cefet.vocealuga.model.dto.operation.CapacidadeFilial;
import br.cefet.vocealuga.model.dto.rental.AlocacaoReserva;
import br.cefet.vocealuga.model.dto.rental.Contrato;
import br.cefet.vocealuga.model.dto.rental.Locacao;
import br.cefet.vocealuga.model.dto.rental.Reserva;
import br.cefet.vocealuga.model.shared.RegraNegocioException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * Testes de {@link ReservaModel}: aceitação de reserva (diagrama 02), capacidade
 * da filial (RF38) e aprovação, rejeição e cancelamento (RF12).
 */
class ReservaModelTest {

    /** Retirada prevista usada nas reservas dos testes. */
    private static final LocalDateTime RETIRADA = Cenario.AGORA.plusDays(2);
    /** Devolução prevista usada nos testes. */
    private static final LocalDateTime DEVOLUCAO = Cenario.AGORA.plusDays(5);

    /** Ambiente com DAOs simulados. */
    private Cenario cenario;
    /** Model em teste. */
    private ReservaModel model;

    /**
     * Monta o cenário com os DAOs simulados antes de cada teste.
     */
    @BeforeEach
    void preparar() {
    /** Ambiente com DAOs simulados. */
        cenario = new Cenario();
    /** Model em teste. */
        model = new ReservaModel(cenario.daos, cenario.relogio, cenario.sessao);
        when(cenario.clienteDAO.buscarPorId(10L)).thenReturn(Optional.of(new Cliente()));
        when(cenario.listaNegraDAO.buscarAtivaPorCliente(10L)).thenReturn(Optional.empty());
        when(cenario.filialDAO.buscarPorId(1L)).thenReturn(Optional.of(filial(1L)));
        when(cenario.grupoCarroDAO.buscarPorId(1L)).thenReturn(Optional.of(grupo(1L, "A")));
        when(cenario.grupoCarroDAO.buscarPorId(3L)).thenReturn(Optional.of(grupo(3L, "C")));
        when(cenario.grupoCarroDAO.buscarPorCodigo("A")).thenReturn(Optional.of(grupo(1L, "A")));
        definirCota(1L, 4);
        definirCota(3L, 2);
    }

    /**
     * @param id identificador
     * @return filial ativa
     */
    private static Filial filial(Long id) {
        Filial filial = new Filial();
        filial.setId(id);
        filial.setNome("Rio Centro");
        filial.setAtiva(true);
        return filial;
    }

    /**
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
     * @return pedido de reserva válido para o dia seguinte
     */
    private static Reserva pedido() {
        Reserva reserva = new Reserva();
        reserva.setClienteId(10L);
        reserva.setFilialRetiradaId(1L);
        reserva.setRetiradaPrevista(RETIRADA);
        reserva.setDevolucaoPrevista(DEVOLUCAO);
        reserva.setGarantidaCartao(true);
        return reserva;
    }

    /**
     * Cria uma reserva já gravada e a registra no DAO simulado.
     *
     * @param status situação da reserva
     * @return reserva montada
     */
    private Reserva reservaGravada(StatusReserva status) {
        Reserva reserva = pedido();
        reserva.setId(50L);
        reserva.setGrupoCarroId(1L);
        reserva.setStatus(status);
        when(cenario.reservaDAO.buscarPorId(50L)).thenReturn(Optional.of(reserva));
        return reserva;
    }

    /**
     * Registra reserva válida como pendente, com data de criação e auditoria.
     */
    @Test
    @DisplayName("CT-RES-01: registra reserva válida como pendente, com data de criação e auditoria")
    void registraReservaValida() {
        Reserva dados = pedido();
        dados.setGrupoCarroId(3L);

        Reserva reserva = model.registrar(dados);

        assertEquals(StatusReserva.PENDENTE, reserva.getStatus());
        assertEquals(Cenario.AGORA, reserva.getCriadaEm());
        assertEquals(3L, reserva.getGrupoCarroId());
        assertTrue(reserva.getGarantidaCartao());
        verify(cenario.reservaDAO).inserir(reserva);
        verify(cenario.auditoriaDAO).inserir(any());
    }

    /**
     * Rejeita pedido de cliente não cadastrado, pedindo cadastro prévio.
     */
    @Test
    @DisplayName("CT-RES-02: rejeita pedido de cliente não cadastrado, pedindo cadastro prévio")
    void rejeitaClienteNaoCadastrado() {
        when(cenario.clienteDAO.buscarPorId(10L)).thenReturn(Optional.empty());

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.registrar(pedido()));

        assertTrue(erro.getMessage().contains("cadastro"));
        verify(cenario.reservaDAO, never()).inserir(any());
    }

    /**
     * Rejeita pedido de cliente na lista negra (RN15).
     */
    @Test
    @DisplayName("CT-RES-03: rejeita pedido de cliente na lista negra (RN15)")
    void rejeitaClienteNaListaNegra() {
        when(cenario.listaNegraDAO.buscarAtivaPorCliente(10L)).thenReturn(Optional.of(new ListaNegra()));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.registrar(pedido()));

        assertTrue(erro.getMessage().contains("lista negra"));
        verify(cenario.reservaDAO, never()).inserir(any());
    }

    /**
     * Rejeita pedido de cliente que já tem carro alugado no período (RN16).
     */
    @Test
    @DisplayName("CT-RES-04: rejeita pedido de cliente que já tem carro alugado no período (RN16)")
    void rejeitaClienteComCarroNoPeriodo() {
        when(cenario.locacaoDAO.existeLocacaoDoClienteNoPeriodo(10L, RETIRADA, DEVOLUCAO)).thenReturn(true);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.registrar(pedido()));

        assertTrue(erro.getMessage().contains("carro alugado"));
        verify(cenario.reservaDAO, never()).inserir(any());
    }

    /**
     * Rejeita período com devolução não posterior à retirada.
     */
    @Test
    @DisplayName("CT-RES-05: rejeita período com devolução não posterior à retirada")
    void rejeitaDevolucaoAntesDaRetirada() {
        Reserva dados = pedido();
        dados.setDevolucaoPrevista(RETIRADA);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.registrar(dados));

        assertTrue(erro.getMessage().contains("Período inválido"));
    }

    /**
     * Rejeita período com retirada no passado.
     */
    @Test
    @DisplayName("CT-RES-06: rejeita período com retirada no passado")
    void rejeitaRetiradaNoPassado() {
        Reserva dados = pedido();
        dados.setRetiradaPrevista(Cenario.AGORA.minusHours(1));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.registrar(dados));

        assertTrue(erro.getMessage().contains("passado"));
    }

    /**
     * Sem grupo nem modelo informado, a reserva fica no grupo A (RN01).
     */
    @Test
    @DisplayName("CT-RES-07: sem grupo nem modelo informado, a reserva fica no grupo A (RN01)")
    void usaGrupoAComoPadrao() {
        Reserva reserva = model.registrar(pedido());

        assertEquals(1L, reserva.getGrupoCarroId());
        verify(cenario.grupoCarroDAO).buscarPorCodigo("A");
    }

    /**
     * Com modelo informado, o grupo da reserva é o do modelo.
     */
    @Test
    @DisplayName("CT-RES-08: com modelo informado, o grupo da reserva é o do modelo")
    void grupoDoModelo() {
        ModeloCarro corolla = new ModeloCarro();
        corolla.setId(5L);
        corolla.setGrupoCarroId(3L);
        corolla.setNome("Toyota Corolla");
        when(cenario.modeloCarroDAO.buscarPorId(5L)).thenReturn(Optional.of(corolla));
        Reserva dados = pedido();
        dados.setModeloCarroId(5L);

        Reserva reserva = model.registrar(dados);

        assertEquals(3L, reserva.getGrupoCarroId());
        assertEquals(5L, reserva.getModeloCarroId());
    }

    /**
     * Rejeita modelo que não pertence ao grupo informado.
     */
    @Test
    @DisplayName("CT-RES-09: rejeita modelo que não pertence ao grupo informado")
    void rejeitaModeloDeOutroGrupo() {
        ModeloCarro corolla = new ModeloCarro();
        corolla.setId(5L);
        corolla.setGrupoCarroId(3L);
        corolla.setNome("Toyota Corolla");
        when(cenario.modeloCarroDAO.buscarPorId(5L)).thenReturn(Optional.of(corolla));
        Reserva dados = pedido();
        dados.setGrupoCarroId(1L);
        dados.setModeloCarroId(5L);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.registrar(dados));

        assertTrue(erro.getMessage().contains("não pertence"));
    }

    /**
     * Rejeita reserva quando a capacidade da filial no dia está esgotada (RF38).
     */
    @Test
    @DisplayName("CT-RES-10: rejeita reserva quando a capacidade da filial no dia está esgotada (RF38)")
    void rejeitaCapacidadeExcedida() {
        when(cenario.reservaDAO.contarOcupandoCapacidadeNoPeriodo(eq(1L), eq(1L), any(), any())).thenReturn(3);
        when(cenario.locacaoDAO.contarOcupandoCapacidadeNoPeriodo(eq(1L), eq(1L), any(), any())).thenReturn(1);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.registrar(pedido()));

        assertTrue(erro.getMessage().contains("capacidade"));
        verify(cenario.reservaDAO, never()).inserir(any());
    }

    /**
     * Capacidade = cota menos reservas e locações que ocupam o dia (RF38).
     */
    @Test
    @DisplayName("CT-RES-11: capacidade = cota menos reservas e locações que ocupam o dia (RF38)")
    void calculaCapacidade() {
        LocalDate dia = RETIRADA.toLocalDate();
        when(cenario.reservaDAO.contarOcupandoCapacidadeNoPeriodo(1L, 1L, dia.atStartOfDay(), dia.plusDays(1).atStartOfDay()))
                .thenReturn(2);
        when(cenario.locacaoDAO.contarOcupandoCapacidadeNoPeriodo(1L, 1L, dia.atStartOfDay(), dia.plusDays(1).atStartOfDay()))
                .thenReturn(1);

        CapacidadeFilial capacidade = model.consultarCapacidade(1L, 1L, dia);

        assertEquals(4, capacidade.getCota());
        assertEquals(2, capacidade.getReservas());
        assertEquals(1, capacidade.getLocacoes());
        assertEquals(1, capacidade.getDisponivel());
        assertTrue(capacidade.temVaga());
    }

    /**
     * Grupo sem cota cadastrada na filial tem capacidade zero.
     */
    @Test
    @DisplayName("CT-RES-12: grupo sem cota cadastrada na filial tem capacidade zero")
    void semCotaCapacidadeZero() {
        when(cenario.filialGrupoCotaDAO.buscar(1L, 5L)).thenReturn(Optional.empty());

        CapacidadeFilial capacidade = model.consultarCapacidade(1L, 5L, RETIRADA.toLocalDate());

        assertEquals(0, capacidade.getDisponivel());
        assertFalse(capacidade.temVaga());
    }

    /**
     * Cliente com outra reserva futura pode reservar outro período (RF10).
     */
    @Test
    @DisplayName("CT-RES-13: cliente com outra reserva futura pode reservar outro período (RF10)")
    void permiteMultiplasReservasFuturas() {
        Reserva outra = pedido();
        outra.setStatus(StatusReserva.CONFIRMADA);
        when(cenario.reservaDAO.listarPorCliente(10L)).thenReturn(List.of(outra));
        Reserva dados = pedido();
        dados.setRetiradaPrevista(DEVOLUCAO.plusDays(10));
        dados.setDevolucaoPrevista(DEVOLUCAO.plusDays(12));

        Reserva reserva = model.registrar(dados);

        assertEquals(StatusReserva.PENDENTE, reserva.getStatus());
    }

    /**
     * Aprova reserva pendente, que passa a confirmada (RF12).
     */
    @Test
    @DisplayName("CT-RES-14: aprova reserva pendente, que passa a confirmada (RF12)")
    void aprovaReservaPendente() {
        Reserva reserva = reservaGravada(StatusReserva.PENDENTE);

        model.aprovar(50L);

        assertEquals(StatusReserva.CONFIRMADA, reserva.getStatus());
        verify(cenario.reservaDAO).atualizar(reserva);
        verify(cenario.auditoriaDAO).inserir(any());
    }

    /**
     * Não aprova reserva de cliente incluído na lista negra após o pedido (RN15).
     */
    @Test
    @DisplayName("CT-RES-15: não aprova reserva de cliente incluído na lista negra após o pedido (RN15)")
    void naoAprovaClienteNaListaNegra() {
        Reserva reserva = reservaGravada(StatusReserva.PENDENTE);
        when(cenario.listaNegraDAO.buscarAtivaPorCliente(10L)).thenReturn(Optional.of(new ListaNegra()));

        assertThrows(RegraNegocioException.class, () -> model.aprovar(50L));

        assertEquals(StatusReserva.PENDENTE, reserva.getStatus());
        verify(cenario.reservaDAO, never()).atualizar(any());
    }

    /**
     * Não aprova reserva que não está pendente.
     */
    @Test
    @DisplayName("CT-RES-16: não aprova reserva que não está pendente")
    void naoAprovaReservaConfirmada() {
        reservaGravada(StatusReserva.CONFIRMADA);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> model.aprovar(50L));

        assertTrue(erro.getMessage().contains("pendentes"));
    }

    /**
     * Rejeição exige motivo.
     */
    @Test
    @DisplayName("CT-RES-17: rejeição exige motivo")
    void rejeicaoExigeMotivo() {
        Reserva reserva = reservaGravada(StatusReserva.PENDENTE);

        assertThrows(RegraNegocioException.class, () -> model.rejeitar(50L, "  "));

        assertEquals(StatusReserva.PENDENTE, reserva.getStatus());
    }

    /**
     * Rejeita reserva pendente e grava o motivo na auditoria (RF12, RNF13).
     */
    @Test
    @DisplayName("CT-RES-18: rejeita reserva pendente e grava o motivo na auditoria (RF12, RNF13)")
    void rejeitaComMotivoAuditado() {
        Reserva reserva = reservaGravada(StatusReserva.PENDENTE);

        model.rejeitar(50L, "Histórico de atrasos");

        assertEquals(StatusReserva.CANCELADA, reserva.getStatus());
        ArgumentCaptor<Auditoria> auditoria = ArgumentCaptor.forClass(Auditoria.class);
        verify(cenario.auditoriaDAO).inserir(auditoria.capture());
        assertEquals("REJEICAO_RESERVA", auditoria.getValue().getOperacao());
        assertEquals("Histórico de atrasos", auditoria.getValue().getDetalhe());
    }

    /**
     * Cancelar reserva alocada cancela a alocação e devolve o carro a disponível.
     */
    @Test
    @DisplayName("CT-RES-19: cancelar reserva alocada cancela a alocação e devolve o carro a disponível")
    void cancelaReservaAlocada() {
        Reserva reserva = reservaGravada(StatusReserva.ALOCADA);
        AlocacaoReserva alocacao = new AlocacaoReserva();
        alocacao.setReservaId(50L);
        alocacao.setCarroId(7L);
        alocacao.setStatus(StatusAlocacao.ATIVA);
        Carro carro = new Carro();
        carro.setId(7L);
        carro.setOrigem(OrigemCarro.PROPRIO);
        carro.setStatus(StatusCarro.RESERVADO);
        when(cenario.alocacaoReservaDAO.buscarAtivaPorReserva(50L)).thenReturn(Optional.of(alocacao));
        when(cenario.carroDAO.buscarPorId(7L)).thenReturn(Optional.of(carro));
        when(cenario.alocacaoReservaDAO.existeOutraAtivaDoCarro(7L, 50L)).thenReturn(false);
        when(cenario.locacaoDAO.buscarPorReserva(50L)).thenReturn(Optional.empty());

        model.cancelar(50L, "Cliente desistiu");

        assertEquals(StatusReserva.CANCELADA, reserva.getStatus());
        assertEquals(StatusAlocacao.CANCELADA, alocacao.getStatus());
        assertEquals(StatusCarro.DISPONIVEL, carro.getStatus());
        verify(cenario.alocacaoReservaDAO).atualizar(alocacao);
        verify(cenario.carroDAO).atualizar(carro);
    }

    /**
     * Carro alocado também a outra reserva continua reservado após o cancelamento.
     */
    @Test
    @DisplayName("CT-RES-20: carro alocado também a outra reserva continua reservado após o cancelamento")
    void cancelamentoMantemCarroDeOutraReserva() {
        reservaGravada(StatusReserva.ALOCADA);
        AlocacaoReserva alocacao = new AlocacaoReserva();
        alocacao.setCarroId(7L);
        alocacao.setStatus(StatusAlocacao.ATIVA);
        Carro carro = new Carro();
        carro.setId(7L);
        carro.setOrigem(OrigemCarro.PROPRIO);
        carro.setStatus(StatusCarro.RESERVADO);
        when(cenario.alocacaoReservaDAO.buscarAtivaPorReserva(50L)).thenReturn(Optional.of(alocacao));
        when(cenario.carroDAO.buscarPorId(7L)).thenReturn(Optional.of(carro));
        when(cenario.alocacaoReservaDAO.existeOutraAtivaDoCarro(7L, 50L)).thenReturn(true);
        when(cenario.locacaoDAO.buscarPorReserva(anyLong())).thenReturn(Optional.empty());

        model.cancelar(50L, null);

        assertEquals(StatusCarro.RESERVADO, carro.getStatus());
        verify(cenario.carroDAO, never()).atualizar(any());
    }

    /**
     * Não cancela reserva já atendida.
     */
    @Test
    @DisplayName("CT-RES-21: não cancela reserva já atendida")
    void naoCancelaReservaAtendida() {
        reservaGravada(StatusReserva.ATENDIDA);

        assertThrows(RegraNegocioException.class, () -> model.cancelar(50L, null));

        verify(cenario.reservaDAO, never()).atualizar(any());
    }

    /**
     * A reserva não pede filial de devolução: guarda a de retirada como referência, e o cliente escolhe onde devolver na devolução.
     */
    @Test
    @DisplayName("CT-RES-22: a reserva guarda a filial de retirada como referência de devolução")
    void devolucaoPrevistaNaFilialDeRetirada() {
        Reserva reserva = model.registrar(pedido());

        assertEquals(1L, reserva.getFilialDevolucaoPrevistaId());
    }

    /**
     * Cancelar reserva com entrega já preparada cancela a locação, o contrato pendente e libera o crédito no cartão.
     */
    @Test
    @DisplayName("CT-RES-23: cancelar reserva com entrega preparada cancela locação, contrato e pré-autorização")
    void cancelamentoCancelaContratoPendente() {
        reservaGravada(StatusReserva.ALOCADA);
        Locacao locacao = new Locacao();
        locacao.setId(70L);
        locacao.setStatus(StatusLocacao.PROGRAMADA);
        Contrato contrato = new Contrato();
        contrato.setId(80L);
        contrato.setStatus(StatusContrato.PENDENTE);
        PreAutorizacaoCredito pre = new PreAutorizacaoCredito();
        pre.setStatus(StatusPreAutorizacao.AUTORIZADA);
        pre.setCodigoReferencia("PRE-1");
        when(cenario.locacaoDAO.buscarPorReserva(50L)).thenReturn(Optional.of(locacao));
        when(cenario.contratoDAO.buscarPorLocacao(70L)).thenReturn(Optional.of(contrato));
        when(cenario.preAutorizacaoCreditoDAO.listarPorContrato(80L)).thenReturn(List.of(pre));

        model.cancelar(50L, "Desistência");

        assertEquals(StatusLocacao.CANCELADA, locacao.getStatus());
        assertEquals(StatusContrato.CANCELADO, contrato.getStatus());
        assertEquals(StatusPreAutorizacao.CANCELADA, pre.getStatus());
        verify(cenario.operadoraCartaoDAO).cancelarPreAutorizacao("PRE-1");
    }
}
