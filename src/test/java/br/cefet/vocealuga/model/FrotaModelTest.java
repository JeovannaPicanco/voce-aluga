package br.cefet.vocealuga.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.cefet.vocealuga.model.dto.admin.Filial;
import br.cefet.vocealuga.model.dto.admin.FilialGrupoCota;
import br.cefet.vocealuga.model.dto.enums.OrigemCarro;
import br.cefet.vocealuga.model.dto.enums.PapelFuncionario;
import br.cefet.vocealuga.model.dto.enums.StatusCarro;
import br.cefet.vocealuga.model.dto.enums.StatusManutencao;
import br.cefet.vocealuga.model.dto.enums.StatusSolicitacaoCarro;
import br.cefet.vocealuga.model.dto.enums.TipoTransferencia;
import br.cefet.vocealuga.model.dto.fleet.AtendimentoSolicitacaoCarro;
import br.cefet.vocealuga.model.dto.fleet.Carro;
import br.cefet.vocealuga.model.dto.fleet.CompraCarro;
import br.cefet.vocealuga.model.dto.fleet.GrupoCarro;
import br.cefet.vocealuga.model.dto.fleet.Manutencao;
import br.cefet.vocealuga.model.dto.fleet.ModeloCarro;
import br.cefet.vocealuga.model.dto.fleet.SolicitacaoCarro;
import br.cefet.vocealuga.model.dto.fleet.TransferenciaCarro;
import br.cefet.vocealuga.model.dto.fleet.VendaCarro;
import br.cefet.vocealuga.model.dto.operation.AnaliseCotaGrupo;
import br.cefet.vocealuga.model.dto.operation.AnaliseVendaCarro;
import br.cefet.vocealuga.model.dto.operation.CarroFrota;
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
 * Testes de {@link FrotaModel}: consulta e disponibilidade (RF37), transferência
 * (diagrama 11, RN13), compra (diagrama 12, RN31), venda (diagrama 13, RN32) e
 * cota (diagrama 14, RN33).
 */
class FrotaModelTest {

    /** Ambiente com DAOs simulados. */
    private Cenario cenario;
    /** Model em teste. */
    private FrotaModel model;
    /** Grupo A. */
    private GrupoCarro grupoA;
    /** Grupo B. */
    private GrupoCarro grupoB;

    /**
     * Entra como gerente da filial 1 e cadastra os grupos A e B, um modelo
     * autorizado de cada grupo, um modelo não autorizado e as filiais 1 e 2.
     */
    @BeforeEach
    void preparar() {
    /** Ambiente com DAOs simulados. */
        cenario = new Cenario();
        cenario.entrarComo(PapelFuncionario.GERENTE);
    /** Model em teste. */
        model = new FrotaModel(cenario.daos, cenario.relogio, cenario.sessao);
        grupoA = grupo(1L, "A");
        grupoB = grupo(2L, "B");
        ModeloCarro mobi = modelo(1L, 1L, "Fiat Mobi", true);
        ModeloCarro hb20 = modelo(3L, 2L, "Hyundai HB20", true);
        ModeloCarro uno = modelo(11L, 1L, "Fiat Uno", false);
        when(cenario.grupoCarroDAO.listarTodos()).thenReturn(List.of(grupoA, grupoB));
        when(cenario.grupoCarroDAO.listarPorOrdemUpgrade()).thenReturn(List.of(grupoA, grupoB));
        when(cenario.grupoCarroDAO.buscarPorId(1L)).thenReturn(Optional.of(grupoA));
        when(cenario.modeloCarroDAO.listarTodos()).thenReturn(List.of(mobi, hb20, uno));
        when(cenario.modeloCarroDAO.buscarPorId(1L)).thenReturn(Optional.of(mobi));
        when(cenario.modeloCarroDAO.buscarPorId(3L)).thenReturn(Optional.of(hb20));
        when(cenario.modeloCarroDAO.buscarPorId(11L)).thenReturn(Optional.of(uno));
        Filial centro = filial(1L, "Rio Centro");
        Filial barra = filial(2L, "Rio Barra");
        when(cenario.filialDAO.listarTodos()).thenReturn(List.of(centro, barra));
        when(cenario.filialDAO.buscarPorId(1L)).thenReturn(Optional.of(centro));
        when(cenario.filialDAO.buscarPorId(2L)).thenReturn(Optional.of(barra));
    }

    /**
     * @param id     identificador e ordem de upgrade
     * @param codigo código do grupo
     * @return grupo montado
     */
    private static GrupoCarro grupo(Long id, String codigo) {
        GrupoCarro g = new GrupoCarro();
        g.setId(id);
        g.setCodigo(codigo);
        return g;
    }

    /**
     * @param id         identificador
     * @param grupoId    grupo do modelo
     * @param nome       nome do modelo
     * @param autorizado se consta da lista de compra autorizada
     * @return modelo montado
     */
    private static ModeloCarro modelo(Long id, Long grupoId, String nome, boolean autorizado) {
        ModeloCarro m = new ModeloCarro();
        m.setId(id);
        m.setGrupoCarroId(grupoId);
        m.setNome(nome);
        m.setCompraAutorizada(autorizado);
        return m;
    }

    /**
     * @param id   identificador
     * @param nome nome da filial
     * @return filial ativa
     */
    private static Filial filial(Long id, String nome) {
        Filial f = new Filial();
        f.setId(id);
        f.setNome(nome);
        return f;
    }

    /**
     * Cria um carro próprio e o registra no DAO simulado.
     *
     * @param id       identificador
     * @param modeloId modelo
     * @param filialId filial proprietária e de presença
     * @param km       quilometragem atual
     * @param status   situação do carro
     * @return carro montado
     */
    private Carro carro(Long id, Long modeloId, Long filialId, int km, StatusCarro status) {
        Carro c = new Carro();
        c.setId(id);
        c.setModeloCarroId(modeloId);
        c.setPlaca("RIO" + id);
        c.setOrigem(OrigemCarro.PROPRIO);
        c.setFilialProprietariaId(filialId);
        c.setFilialPresencaId(filialId);
        c.setQuilometragemAtual(km);
        c.setStatus(status);
        when(cenario.carroDAO.buscarPorId(id)).thenReturn(Optional.of(c));
        return c;
    }

    /**
     * Registra a data de compra do carro no DAO simulado.
     *
     * @param carroId carro
     * @param data    data da compra
     */
    private void compradoEm(Long carroId, LocalDate data) {
        CompraCarro compra = new CompraCarro();
        compra.setCarroId(carroId);
        compra.setCompradoEm(data);
        when(cenario.compraCarroDAO.buscarPorCarro(carroId)).thenReturn(Optional.of(compra));
    }

    /**
     * @param grupoId    grupo
     * @param quantidade cota da filial 1
     * @return cota montada
     */
    private static FilialGrupoCota cota(Long grupoId, int quantidade) {
        FilialGrupoCota c = new FilialGrupoCota();
        c.setFilialId(1L);
        c.setGrupoCarroId(grupoId);
        c.setCota(quantidade);
        return c;
    }

    /**
     * Consulta a frota filtrando por grupo e situação, com modelo e filiais (RF37).
     */
    @Test
    @DisplayName("CT-FRO-01: consulta a frota filtrando por grupo e situação, com modelo e filiais (RF37)")
    void consultaFrotaComFiltros() {
        Carro mobi = carro(1L, 1L, 1L, 8000, StatusCarro.DISPONIVEL);
        Carro hb20 = carro(2L, 3L, 2L, 9000, StatusCarro.DISPONIVEL);
        Carro mobiLocado = carro(3L, 1L, 1L, 7000, StatusCarro.LOCADO);
        when(cenario.carroDAO.listarTodos()).thenReturn(List.of(mobi, hb20, mobiLocado));

        List<CarroFrota> linhas = model.consultarFrota(null, 1L, StatusCarro.DISPONIVEL);

        assertEquals(1, linhas.size());
        assertEquals(mobi, linhas.get(0).getCarro());
        assertEquals("Fiat Mobi", linhas.get(0).getModelo().getNome());
        assertEquals("A", linhas.get(0).getGrupo().getCodigo());
        assertEquals("Rio Centro", linhas.get(0).getFilialProprietaria());
    }

    /**
     * Gerente torna um carro disponível indisponível manualmente.
     */
    @Test
    @DisplayName("CT-FRO-02: gerente torna um carro disponível indisponível manualmente")
    void alteraDisponibilidade() {
        Carro c = carro(1L, 1L, 1L, 8000, StatusCarro.DISPONIVEL);

        model.alterarDisponibilidade(1L, StatusCarro.INDISPONIVEL);

        assertEquals(StatusCarro.INDISPONIVEL, c.getStatus());
        verify(cenario.carroDAO).atualizar(c);
        verify(cenario.auditoriaDAO).inserir(any());
    }

    /**
     * Recusa alteração manual de carro locado ou para situação não manual.
     */
    @Test
    @DisplayName("CT-FRO-03: recusa alteração manual de carro locado ou para situação não manual")
    void recusaAlteracaoDeCarroLocado() {
        carro(1L, 1L, 1L, 8000, StatusCarro.LOCADO);
        carro(2L, 1L, 1L, 8000, StatusCarro.DISPONIVEL);

        assertThrows(RegraNegocioException.class, () -> model.alterarDisponibilidade(1L, StatusCarro.INDISPONIVEL));
        assertThrows(RegraNegocioException.class, () -> model.alterarDisponibilidade(2L, StatusCarro.VENDIDO));
        verify(cenario.carroDAO, never()).atualizar(any());
    }

    /**
     * Agente não pode executar operações de frota (RNF02).
     */
    @Test
    @DisplayName("CT-FRO-04: agente não pode executar operações de frota (RNF02)")
    void agenteNaoAlteraFrota() {
        cenario.entrarComo(PapelFuncionario.AGENTE);
        carro(1L, 1L, 1L, 8000, StatusCarro.DISPONIVEL);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> model.alterarDisponibilidade(1L, StatusCarro.INDISPONIVEL));
        assertTrue(erro.getMessage().contains("gerente"));
        assertThrows(RegraNegocioException.class,
                () -> model.comprarCarro(1L, 1L, "ABC1D23", "CHASSI1", new BigDecimal("60000"), null));
    }

    /**
     * Registra solicitação de carros da filial do gerente com justificativa.
     */
    @Test
    @DisplayName("CT-FRO-05: registra solicitação de carros da filial do gerente com justificativa")
    void registraSolicitacao() {
        SolicitacaoCarro solicitacao = model.solicitarCarros(1L, 2, "Feriado prolongado");

        assertEquals(1L, solicitacao.getFilialSolicitanteId());
        assertEquals(1L, solicitacao.getGerenteId());
        assertEquals(StatusSolicitacaoCarro.ABERTA, solicitacao.getStatus());
        assertEquals(Cenario.AGORA, solicitacao.getSolicitadaEm());
        verify(cenario.solicitacaoCarroDAO).inserir(solicitacao);
    }

    /**
     * Lista como transferíveis apenas carros livres de outras filiais sem compromisso futuro.
     */
    @Test
    @DisplayName("CT-FRO-06: lista como transferíveis apenas carros livres de outras filiais sem compromisso futuro")
    void consultaTransferiveis() {
        Carro daPropria = carro(1L, 1L, 1L, 1000, StatusCarro.DISPONIVEL);
        Carro livre = carro(2L, 1L, 2L, 2000, StatusCarro.DISPONIVEL);
        Carro comprometido = carro(3L, 1L, 2L, 3000, StatusCarro.DISPONIVEL);
        LocalDateTime retirada = Cenario.AGORA.plusDays(1);
        when(cenario.carroDAO.listarLivres(null, 1L, Cenario.AGORA, retirada)).thenReturn(List.of(daPropria, livre, comprometido));
        when(cenario.carroDAO.listarTodos()).thenReturn(List.of(daPropria, livre, comprometido));
        when(cenario.carroDAO.existeLocacaoOuAlocacaoDoCarroNoPeriodo(eq(3L), any(), any())).thenReturn(true);

        List<CarroFrota> transferiveis = model.consultarCarrosTransferiveis(1L, 1L, retirada);

        assertEquals(1, transferiveis.size());
        assertEquals(livre, transferiveis.get(0).getCarro());
    }

    /**
     * Informa impossibilidade quando não há tempo de preparo antes da retirada (RN08).
     */
    @Test
    @DisplayName("CT-FRO-07: informa impossibilidade quando não há tempo de preparo antes da retirada (RN08)")
    void recusaSemTempoDePreparo() {
        assertThrows(RegraNegocioException.class,
                () -> model.consultarCarrosTransferiveis(1L, 1L, Cenario.AGORA.plusHours(5)));
    }

    /**
     * Transfere carro, passando propriedade e presença à filial recebedora (RF04, RN13).
     */
    @Test
    @DisplayName("CT-FRO-08: transfere carro, passando propriedade e presença à filial recebedora (RF04, RN13)")
    void transfereCarro() {
        cenario.entrarComo(PapelFuncionario.GERENTE, 2L);
        Carro c = carro(2L, 1L, 2L, 2000, StatusCarro.DISPONIVEL);

        TransferenciaCarro transferencia = model.transferirCarro(2L, 1L, null);

        assertEquals(TipoTransferencia.ENTRE_FILIAIS, transferencia.getTipo());
        assertEquals(2L, transferencia.getFilialOrigemId());
        assertEquals(1L, transferencia.getFilialDestinoId());
        assertEquals(1L, c.getFilialProprietariaId());
        assertEquals(1L, c.getFilialPresencaId());
        verify(cenario.transferenciaCarroDAO).inserir(transferencia);
        verify(cenario.carroDAO).atualizar(c);
        verify(cenario.atendimentoSolicitacaoCarroDAO, never()).inserir(any());
    }

    /**
     * Transferência que atende solicitação registra o atendimento e atualiza o andamento.
     */
    @Test
    @DisplayName("CT-FRO-09: transferência que atende solicitação registra o atendimento e atualiza o andamento")
    void transferenciaAtendeSolicitacao() {
        cenario.entrarComo(PapelFuncionario.GERENTE, 2L);
        carro(2L, 1L, 2L, 2000, StatusCarro.DISPONIVEL);
        carro(4L, 1L, 2L, 2500, StatusCarro.DISPONIVEL);
        SolicitacaoCarro solicitacao = new SolicitacaoCarro();
        solicitacao.setId(7L);
        solicitacao.setFilialSolicitanteId(1L);
        solicitacao.setGrupoCarroId(1L);
        solicitacao.setQuantidade(2);
        solicitacao.setStatus(StatusSolicitacaoCarro.ABERTA);
        when(cenario.solicitacaoCarroDAO.buscarPorId(7L)).thenReturn(Optional.of(solicitacao));
        List<AtendimentoSolicitacaoCarro> atendimentos = new ArrayList<>();
        when(cenario.atendimentoSolicitacaoCarroDAO.listarPorSolicitacaoCarroId(7L)).thenReturn(atendimentos);
        doAnswer(chamada -> atendimentos.add(chamada.getArgument(0)))
                .when(cenario.atendimentoSolicitacaoCarroDAO).inserir(any());

        model.transferirCarro(2L, 1L, 7L);
        assertEquals(StatusSolicitacaoCarro.PARCIAL, solicitacao.getStatus());
        model.transferirCarro(4L, 1L, 7L);

        assertEquals(StatusSolicitacaoCarro.ATENDIDA, solicitacao.getStatus());
        assertEquals(2, atendimentos.size());
    }

    /**
     * Recusa transferência de carro locado ou com compromisso futuro.
     */
    @Test
    @DisplayName("CT-FRO-10: recusa transferência de carro locado ou com compromisso futuro")
    void recusaTransferenciaDeCarroComprometido() {
        cenario.entrarComo(PapelFuncionario.GERENTE, 2L);
        carro(2L, 1L, 2L, 2000, StatusCarro.LOCADO);
        carro(3L, 1L, 2L, 2000, StatusCarro.DISPONIVEL);
        Manutencao agendada = new Manutencao();
        agendada.setStatus(StatusManutencao.AGENDADA);
        when(cenario.manutencaoDAO.listarPorCarro(3L)).thenReturn(List.of(agendada));

        assertThrows(RegraNegocioException.class, () -> model.transferirCarro(2L, 1L, null));
        assertThrows(RegraNegocioException.class, () -> model.transferirCarro(3L, 1L, null));
        verify(cenario.transferenciaCarroDAO, never()).inserir(any());
    }

    /**
     * Recusa transferência feita por gerente que não é da filial proprietária do carro (RF16).
     */
    @Test
    @DisplayName("CT-FRO-21: recusa transferência feita por gerente que não é da filial proprietária (RF16)")
    void recusaTransferenciaDeGerenteDeOutraFilial() {
        carro(2L, 1L, 2L, 2000, StatusCarro.DISPONIVEL);

        assertThrows(RegraNegocioException.class, () -> model.transferirCarro(2L, 1L, null));
        verify(cenario.transferenciaCarroDAO, never()).inserir(any());
    }

    /**
     * Recusa solicitação de grupo diferente do carro transferido.
     */
    @Test
    @DisplayName("CT-FRO-11: recusa solicitação de grupo diferente do carro transferido")
    void recusaSolicitacaoDeOutroGrupo() {
        cenario.entrarComo(PapelFuncionario.GERENTE, 2L);
        carro(2L, 1L, 2L, 2000, StatusCarro.DISPONIVEL);
        SolicitacaoCarro solicitacao = new SolicitacaoCarro();
        solicitacao.setId(7L);
        solicitacao.setFilialSolicitanteId(1L);
        solicitacao.setGrupoCarroId(2L);
        solicitacao.setQuantidade(1);
        solicitacao.setStatus(StatusSolicitacaoCarro.ABERTA);
        when(cenario.solicitacaoCarroDAO.buscarPorId(7L)).thenReturn(Optional.of(solicitacao));

        assertThrows(RegraNegocioException.class, () -> model.transferirCarro(2L, 1L, 7L));
        verify(cenario.transferenciaCarroDAO, never()).inserir(any());
    }

    /**
     * Compra modelo autorizado e inclui o carro na frota da filial (RF52, RN31).
     */
    @Test
    @DisplayName("CT-FRO-12: compra modelo autorizado e inclui o carro na frota da filial (RF52, RN31)")
    void compraCarroAutorizado() {
        doAnswer(chamada -> {
            chamada.<Carro>getArgument(0).setId(30L);
            return 30L;
        }).when(cenario.carroDAO).inserir(any());
        doAnswer(chamada -> {
            chamada.<TransferenciaCarro>getArgument(0).setId(40L);
            return 40L;
        }).when(cenario.transferenciaCarroDAO).inserir(any());

        Carro carro = model.comprarCarro(1L, 1L, "abc1d23", "9bw0099", new BigDecimal("62000"), null);

        assertEquals(OrigemCarro.PROPRIO, carro.getOrigem());
        assertEquals(StatusCarro.DISPONIVEL, carro.getStatus());
        assertEquals(0, carro.getQuilometragemAtual());
        assertEquals("ABC1D23", carro.getPlaca());
        assertEquals(1L, carro.getFilialProprietariaId());
        ArgumentCaptor<TransferenciaCarro> entrada = ArgumentCaptor.forClass(TransferenciaCarro.class);
        verify(cenario.transferenciaCarroDAO).inserir(entrada.capture());
        assertEquals(TipoTransferencia.COMPRA, entrada.getValue().getTipo());
        assertNull(entrada.getValue().getFilialOrigemId());
        ArgumentCaptor<CompraCarro> compra = ArgumentCaptor.forClass(CompraCarro.class);
        verify(cenario.compraCarroDAO).inserir(compra.capture());
        assertEquals(30L, compra.getValue().getCarroId());
        assertEquals(40L, compra.getValue().getTransferenciaCarroId());
        assertEquals(new BigDecimal("62000.00"), compra.getValue().getValor());
        assertEquals(LocalDate.of(2025, 3, 10), compra.getValue().getCompradoEm());
    }

    /**
     * Recusa compra de modelo fora da lista autorizada (RN31).
     */
    @Test
    @DisplayName("CT-FRO-13: recusa compra de modelo fora da lista autorizada (RN31)")
    void recusaModeloNaoAutorizado() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> model.comprarCarro(1L, 11L, "ABC1D23", "CHASSI1", new BigDecimal("50000"), null));

        assertTrue(erro.getMessage().contains("autorizados"));
        verify(cenario.carroDAO, never()).inserir(any());
    }

    /**
     * Recusa compra com placa já cadastrada.
     */
    @Test
    @DisplayName("CT-FRO-14: recusa compra com placa já cadastrada")
    void recusaPlacaDuplicada() {
        when(cenario.carroDAO.buscarPorPlaca("RIO1A01")).thenReturn(Optional.of(new Carro()));

        assertThrows(RegraNegocioException.class,
                () -> model.comprarCarro(1L, 1L, "RIO1A01", "CHASSI1", new BigDecimal("50000"), null));
        verify(cenario.carroDAO, never()).inserir(any());
    }

    /**
     * Vende carro que atingiu 40 mil km e o remove da frota ativa (RF53, RN32).
     */
    @Test
    @DisplayName("CT-FRO-15: vende carro que atingiu 40 mil km e o remove da frota ativa (RF53, RN32)")
    void vendeCarroPorQuilometragem() {
        Carro c = carro(7L, 1L, 1L, 41000, StatusCarro.DISPONIVEL);
        compradoEm(7L, LocalDate.of(2024, 9, 1));

        VendaCarro venda = model.venderCarro(7L, new BigDecimal("90000"), null);

        assertEquals(1L, venda.getFilialId());
        assertEquals(41000, venda.getQuilometragem());
        assertEquals(new BigDecimal("90000.00"), venda.getValor());
        assertEquals(StatusCarro.VENDIDO, c.getStatus());
        assertNull(c.getFilialPresencaId());
        verify(cenario.vendaCarroDAO).inserir(venda);
    }

    /**
     * Carro com 1 ano de uso atende ao critério de venda mesmo com pouca quilometragem (RN32).
     */
    @Test
    @DisplayName("CT-FRO-16: carro com 1 ano de uso atende ao critério de venda mesmo com pouca quilometragem (RN32)")
    void carroComUmAnoEElegivel() {
        carro(7L, 1L, 1L, 15000, StatusCarro.DISPONIVEL);
        compradoEm(7L, LocalDate.of(2024, 3, 10));

        AnaliseVendaCarro analise = model.analisarVenda(7L);

        assertTrue(analise.isElegivel());
        assertEquals(12L, analise.getMesesUso());
    }

    /**
     * Informa que carro novo e com pouca quilometragem não atende ao critério de venda.
     */
    @Test
    @DisplayName("CT-FRO-17: informa que carro novo e com pouca quilometragem não atende ao critério de venda")
    void recusaVendaForaDoCriterio() {
        carro(7L, 1L, 1L, 15000, StatusCarro.DISPONIVEL);
        compradoEm(7L, LocalDate.of(2024, 6, 1));

        assertFalse(model.analisarVenda(7L).isElegivel());
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> model.venderCarro(7L, new BigDecimal("70000"), null));
        assertTrue(erro.getMessage().contains("não atende"));
        verify(cenario.vendaCarroDAO, never()).inserir(any());
    }

    /**
     * Recusa venda de carro reservado ou com reserva futura.
     */
    @Test
    @DisplayName("CT-FRO-18: recusa venda de carro reservado ou com reserva futura")
    void recusaVendaDeCarroComprometido() {
        carro(7L, 1L, 1L, 45000, StatusCarro.RESERVADO);
        carro(8L, 1L, 1L, 45000, StatusCarro.DISPONIVEL);
        when(cenario.carroDAO.existeLocacaoOuAlocacaoDoCarroNoPeriodo(eq(8L), any(), any())).thenReturn(true);

        assertThrows(RegraNegocioException.class, () -> model.venderCarro(7L, new BigDecimal("70000"), null));
        assertThrows(RegraNegocioException.class, () -> model.venderCarro(8L, new BigDecimal("70000"), null));
        verify(cenario.vendaCarroDAO, never()).inserir(any());
    }

    /**
     * Lista apenas os carros elegíveis para venda.
     */
    @Test
    @DisplayName("CT-FRO-19: lista apenas os carros elegíveis para venda")
    void listaElegiveisVenda() {
        Carro velho = carro(7L, 1L, 1L, 41000, StatusCarro.DISPONIVEL);
        Carro novo = carro(8L, 1L, 1L, 1000, StatusCarro.DISPONIVEL);
        Carro vendido = carro(9L, 1L, 1L, 80000, StatusCarro.VENDIDO);
        when(cenario.carroDAO.listarTodos()).thenReturn(List.of(velho, novo, vendido));
        when(cenario.compraCarroDAO.buscarPorCarro(anyLong())).thenReturn(Optional.empty());

        List<AnaliseVendaCarro> elegiveis = model.listarElegiveisVenda();

        assertEquals(1, elegiveis.size());
        assertEquals(velho, elegiveis.get(0).getCarro());
    }

    /**
     * Análise de cota sugere redução acima de 10% e aumento abaixo de 10% (RN33).
     */
    @Test
    @DisplayName("CT-FRO-20: análise de cota sugere redução acima de 10% e aumento abaixo de 10% (RN33)")
    void analisaCotas() {
        GrupoCarro grupoC = grupo(3L, "C");
        when(cenario.grupoCarroDAO.listarPorOrdemUpgrade()).thenReturn(List.of(grupoA, grupoB, grupoC));
        ModeloCarro corolla = modelo(5L, 3L, "Toyota Corolla", true);
        when(cenario.modeloCarroDAO.listarTodos()).thenReturn(List.of(modelo(1L, 1L, "Fiat Mobi", true),
                modelo(3L, 2L, "Hyundai HB20", true), corolla));
        when(cenario.filialGrupoCotaDAO.listarPorFilialId(1L)).thenReturn(List.of(cota(1L, 4), cota(2L, 3), cota(3L, 10)));
        List<Carro> carros = new ArrayList<>();
        for (long i = 1; i <= 5; i++) {
            carros.add(carro(i, 1L, 1L, 1000, StatusCarro.DISPONIVEL));
        }
        carros.add(carro(6L, 3L, 1L, 1000, StatusCarro.DISPONIVEL));
        carros.add(carro(7L, 3L, 2L, 1000, StatusCarro.DISPONIVEL));
        carros.add(carro(8L, 3L, 1L, 1000, StatusCarro.VENDIDO));
        for (long i = 9; i <= 17; i++) {
            carros.add(carro(i, 5L, 1L, 1000, StatusCarro.LOCADO));
        }
        when(cenario.carroDAO.listarTodos()).thenReturn(carros);

        List<AnaliseCotaGrupo> linhas = model.analisarCotas(1L);

        assertEquals(3, linhas.size());
        assertEquals(5, linhas.get(0).getEstoque());
        assertEquals(-1, linhas.get(0).getAjuste());
        assertTrue(linhas.get(0).getRecomendacao().contains("Reduzir"));
        assertEquals(1, linhas.get(1).getEstoque());
        assertEquals(2, linhas.get(1).getAjuste());
        assertTrue(linhas.get(1).getRecomendacao().contains("Aumentar"));
        assertEquals(9, linhas.get(2).getEstoque());
        assertEquals(0, linhas.get(2).getAjuste());
        assertTrue(linhas.get(2).getRecomendacao().contains("Dentro da margem"));
    }
}
