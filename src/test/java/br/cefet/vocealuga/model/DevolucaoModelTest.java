package br.cefet.vocealuga.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.cefet.vocealuga.model.data.dao.RespostaOperadora;
import br.cefet.vocealuga.model.dto.admin.Filial;
import br.cefet.vocealuga.model.dto.customer.CartaoCredito;
import br.cefet.vocealuga.model.dto.customer.OcorrenciaCliente;
import br.cefet.vocealuga.model.dto.enums.FormaPagamento;
import br.cefet.vocealuga.model.dto.enums.OrigemCarro;
import br.cefet.vocealuga.model.dto.enums.StatusCarro;
import br.cefet.vocealuga.model.dto.enums.StatusLocacao;
import br.cefet.vocealuga.model.dto.enums.StatusManutencao;
import br.cefet.vocealuga.model.dto.enums.StatusNotaFiscal;
import br.cefet.vocealuga.model.dto.enums.StatusPagamento;
import br.cefet.vocealuga.model.dto.enums.TipoItemNotaFiscal;
import br.cefet.vocealuga.model.dto.enums.TipoManutencao;
import br.cefet.vocealuga.model.dto.enums.TipoOcorrencia;
import br.cefet.vocealuga.model.dto.enums.TipoTransferencia;
import br.cefet.vocealuga.model.dto.enums.TipoVistoria;
import br.cefet.vocealuga.model.dto.finance.NotaFiscal;
import br.cefet.vocealuga.model.dto.finance.NotaFiscalItem;
import br.cefet.vocealuga.model.dto.finance.Pagamento;
import br.cefet.vocealuga.model.dto.fleet.Carro;
import br.cefet.vocealuga.model.dto.fleet.EstacaoServico;
import br.cefet.vocealuga.model.dto.fleet.GrupoCarro;
import br.cefet.vocealuga.model.dto.fleet.Manutencao;
import br.cefet.vocealuga.model.dto.fleet.ModeloCarro;
import br.cefet.vocealuga.model.dto.fleet.TransferenciaCarro;
import br.cefet.vocealuga.model.dto.operation.DadosDevolucao;
import br.cefet.vocealuga.model.dto.operation.ItemCobranca;
import br.cefet.vocealuga.model.dto.operation.LocacaoEmCurso;
import br.cefet.vocealuga.model.dto.operation.ResumoDevolucao;
import br.cefet.vocealuga.model.dto.rental.Contrato;
import br.cefet.vocealuga.model.dto.rental.Locacao;
import br.cefet.vocealuga.model.dto.rental.VistoriaCarro;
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
 * Testes de {@link DevolucaoModel}: retorno do carro e cobrança final (diagrama 07).
 */
class DevolucaoModelTest {

    /** Instante fixo dos testes. */
    private static final LocalDateTime AGORA = Cenario.AGORA;

    /** Ambiente com DAOs simulados. */
    private Cenario cenario;
    /** Model em teste. */
    private DevolucaoModel model;
    /** Locação usada nos testes. */
    private Locacao locacao;
    /** Carro usado nos testes. */
    private Carro carro;

    /**
     * Monta o cenário com os DAOs simulados antes de cada teste.
     */
    @BeforeEach
    void preparar() {
    /** Ambiente com DAOs simulados. */
        cenario = new Cenario();
        model = new DevolucaoModel(cenario.daos, cenario.relogio, cenario.sessao,
                new CalculoTarifaModel(cenario.daos, cenario.relogio, cenario.sessao));

        locacao = new Locacao();
        locacao.setId(5L);
        locacao.setCarroId(9L);
        locacao.setFilialRetiradaId(1L);
        locacao.setFilialDevolucaoPrevistaId(1L);
        locacao.setRetiradaPrevista(AGORA.minusDays(3));
        locacao.setRetiradaReal(AGORA.minusDays(3));
        locacao.setDevolucaoPrevista(AGORA);
        locacao.setKmSaida(1000);
        locacao.setStatus(StatusLocacao.EM_ANDAMENTO);
        when(cenario.locacaoDAO.buscarPorId(5L)).thenReturn(Optional.of(locacao));

        carro = new Carro();
        carro.setId(9L);
        carro.setModeloCarroId(3L);
        carro.setOrigem(OrigemCarro.PROPRIO);
        carro.setFilialProprietariaId(1L);
        carro.setStatus(StatusCarro.LOCADO);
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

        when(cenario.filialDAO.buscarPorId(1L)).thenReturn(Optional.of(filial(1L)));
        when(cenario.filialDAO.buscarPorId(2L)).thenReturn(Optional.of(filial(2L)));

        Contrato contrato = new Contrato();
        contrato.setId(50L);
        contrato.setLocacaoId(5L);
        contrato.setClientePrincipalId(7L);
        contrato.setCartaoGarantiaId(70L);
        when(cenario.contratoDAO.buscarPorLocacao(5L)).thenReturn(Optional.of(contrato));
        CartaoCredito garantidor = new CartaoCredito();
        garantidor.setId(70L);
        garantidor.setClienteId(7L);
        garantidor.setUltimosQuatro("1111");
        when(cenario.cartaoCreditoDAO.buscarPorId(70L)).thenReturn(Optional.of(garantidor));

        when(cenario.notaFiscalDAO.inserir(any())).thenReturn(99L);
    }

    /**
     * @param id identificador da filial
     * @return filial ativa
     */
    private static Filial filial(Long id) {
        Filial filial = new Filial();
        filial.setId(id);
        filial.setNome("Filial " + id);
        filial.setAtiva(true);
        return filial;
    }

    /**
     * Dados de uma devolução sem dano e com tanque cheio.
     *
     * @param filial  filial de retorno
     * @param retorno data e hora do retorno
     * @param km      quilometragem de retorno
     * @return dados da devolução
     */
    private static DadosDevolucao dados(Long filial, LocalDateTime retorno, int km) {
        return new DadosDevolucao(5L, filial, retorno, km, "Pneus e luzes em ordem", false, false, null, true, null, null);
    }

    /**
     * Dados de uma devolução no prazo com dano que exige reparo.
     *
     * @param responsavel se o cliente é responsável pelo dano
     * @return dados da devolução
     */
    private static DadosDevolucao comDano(boolean responsavel) {
        return new DadosDevolucao(5L, 1L, AGORA, 1500, "Para-choque amassado", true, responsavel,
                new BigDecimal("500"), true, null, null);
    }

    /**
     * @param resumo resultado da devolução
     * @param tipo   tipo de item procurado
     * @return valor do item, ou nulo se não existir
     */
    private static BigDecimal valorDo(ResumoDevolucao resumo, TipoItemNotaFiscal tipo) {
        return resumo.getItens().stream().filter(i -> i.getTipo() == tipo).map(ItemCobranca::getValor).findFirst().orElse(null);
    }

    /**
     * Devolução no prazo grava retorno, libera o carro, registra vistoria e emite nota com diárias e imposto.
     */
    @Test
    @DisplayName("CT-DEV-01: devolução no prazo grava retorno, libera o carro, registra vistoria e emite nota com diárias e imposto")
    void devolucaoNoPrazo() {
        ResumoDevolucao resumo = model.registrarDevolucao(dados(1L, AGORA, 1500));

        assertEquals(new BigDecimal("300.00"), valorDo(resumo, TipoItemNotaFiscal.DIARIA));
        assertEquals(new BigDecimal("15.00"), valorDo(resumo, TipoItemNotaFiscal.IMPOSTO));
        assertEquals(new BigDecimal("315.00"), resumo.getTotal());
        assertEquals(2, resumo.getItens().size());
        assertTrue(resumo.getItens().get(0).isElegivelPontos());
        assertFalse(resumo.getItens().get(1).isElegivelPontos());

        assertEquals(AGORA, locacao.getDevolucaoReal());
        assertEquals(1L, locacao.getFilialDevolucaoRealId());
        assertEquals(1500, locacao.getKmRetorno());
        assertEquals(StatusLocacao.EM_ANDAMENTO, locacao.getStatus());
        verify(cenario.locacaoDAO).atualizar(locacao);

        assertEquals(StatusCarro.DISPONIVEL, carro.getStatus());
        assertEquals(1500, carro.getQuilometragemAtual());
        assertEquals(1L, carro.getFilialPresencaId());
        verify(cenario.carroDAO).atualizar(carro);
        verify(cenario.transferenciaCarroDAO, never()).inserir(any());

        ArgumentCaptor<NotaFiscal> nota = ArgumentCaptor.forClass(NotaFiscal.class);
        verify(cenario.notaFiscalDAO).atualizar(nota.capture());
        assertEquals(StatusNotaFiscal.EMITIDA, nota.getValue().getStatus());
        assertEquals("NF-2025000099", nota.getValue().getNumero());
        assertEquals(new BigDecimal("315.00"), nota.getValue().getValorTotal());
        verify(cenario.notaFiscalItemDAO, times(2)).inserir(any(NotaFiscalItem.class));

        ArgumentCaptor<VistoriaCarro> vistoria = ArgumentCaptor.forClass(VistoriaCarro.class);
        verify(cenario.vistoriaCarroDAO).inserir(vistoria.capture());
        assertEquals(TipoVistoria.DEVOLUCAO, vistoria.getValue().getTipo());
        assertEquals(2L, vistoria.getValue().getFuncionarioId());
        assertTrue(vistoria.getValue().getAprovada());
        verify(cenario.auditoriaDAO).inserir(any());
    }

    /**
     * Informa inexistência de locação ativa quando a locação não está em andamento.
     */
    @Test
    @DisplayName("CT-DEV-02: informa inexistência de locação ativa quando a locação não está em andamento")
    void recusaLocacaoNaoAtiva() {
        locacao.setStatus(StatusLocacao.ENCERRADA);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> model.registrarDevolucao(dados(1L, AGORA, 1500)));

        assertTrue(erro.getMessage().contains("locação ativa"));
        verify(cenario.locacaoDAO, never()).atualizar(any());
    }

    /**
     * Recusa registrar a devolução duas vezes para a mesma locação.
     */
    @Test
    @DisplayName("CT-DEV-03: recusa registrar a devolução duas vezes para a mesma locação")
    void recusaDevolucaoJaRegistrada() {
        locacao.setDevolucaoReal(AGORA.minusHours(1));

        assertThrows(RegraNegocioException.class, () -> model.registrarDevolucao(dados(1L, AGORA, 1500)));
        verify(cenario.notaFiscalDAO, never()).inserir(any());
    }

    /**
     * Recusa quilometragem de retorno menor que a de saída (RN14).
     */
    @Test
    @DisplayName("CT-DEV-04: recusa quilometragem de retorno menor que a de saída (RN14)")
    void recusaKmMenorQueSaida() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> model.registrarDevolucao(dados(1L, AGORA, 999)));

        assertTrue(erro.getMessage().contains("quilometragem"));
        verify(cenario.carroDAO, never()).atualizar(any());
    }

    /**
     * Devolução antecipada recalcula pelas diárias usadas e a simulação não grava nada (RN37).
     */
    @Test
    @DisplayName("CT-DEV-05: devolução antecipada recalcula pelas diárias usadas e a simulação não grava nada (RN37)")
    void devolucaoAntecipadaSimulada() {
        locacao.setDevolucaoPrevista(AGORA.plusDays(2));

        ResumoDevolucao resumo = model.simularCobranca(dados(1L, AGORA, 1500));

        assertEquals(new BigDecimal("300.00"), valorDo(resumo, TipoItemNotaFiscal.DIARIA));
        assertTrue(resumo.getItens().get(0).getDescricao().contains("antecipada"));
        assertNull(valorDo(resumo, TipoItemNotaFiscal.ATRASO));
        assertNull(resumo.getNotaFiscalId());
        verify(cenario.locacaoDAO, never()).atualizar(any());
        verify(cenario.notaFiscalDAO, never()).inserir(any());
    }

    /**
     * Atraso de até 6 horas cobra tarifa horária além das diárias previstas (RN12).
     */
    @Test
    @DisplayName("CT-DEV-06: atraso de até 6 horas cobra tarifa horária além das diárias previstas (RN12)")
    void atrasoHorario() {
        locacao.setDevolucaoPrevista(AGORA.minusHours(4));
        locacao.setRetiradaReal(AGORA.minusHours(4).minusDays(3));

        ResumoDevolucao resumo = model.simularCobranca(dados(1L, AGORA, 1500));

        assertEquals(new BigDecimal("300.00"), valorDo(resumo, TipoItemNotaFiscal.DIARIA));
        assertEquals(new BigDecimal("60.00"), valorDo(resumo, TipoItemNotaFiscal.ATRASO));
        assertEquals(new BigDecimal("378.00"), resumo.getTotal());
    }

    /**
     * Atraso acima de 6 horas cobra um dia inteiro por dia iniciado (RN12).
     */
    @Test
    @DisplayName("CT-DEV-07: atraso acima de 6 horas cobra um dia inteiro por dia iniciado (RN12)")
    void atrasoDiaInteiro() {
        locacao.setDevolucaoPrevista(AGORA.minusHours(30));
        locacao.setRetiradaReal(AGORA.minusHours(30).minusDays(3));

        ResumoDevolucao resumo = model.simularCobranca(dados(1L, AGORA, 1500));

        assertEquals(new BigDecimal("200.00"), valorDo(resumo, TipoItemNotaFiscal.ATRASO));
    }

    /**
     * Retorno em outra filial cobra taxa fora de ponto e transfere a propriedade do carro (RN28, RN13).
     */
    @Test
    @DisplayName("CT-DEV-08: retorno em outra filial cobra taxa fora de ponto e transfere a propriedade do carro (RN28, RN13)")
    void retornoEmOutraFilial() {
        ResumoDevolucao resumo = model.registrarDevolucao(dados(2L, AGORA, 1500));

        assertEquals(new BigDecimal("150.00"), valorDo(resumo, TipoItemNotaFiscal.RETORNO_FORA_PONTO));
        assertEquals(new BigDecimal("22.50"), valorDo(resumo, TipoItemNotaFiscal.IMPOSTO));
        ArgumentCaptor<TransferenciaCarro> transferencia = ArgumentCaptor.forClass(TransferenciaCarro.class);
        verify(cenario.transferenciaCarroDAO).inserir(transferencia.capture());
        assertEquals(TipoTransferencia.DEVOLUCAO_OUTRA_FILIAL, transferencia.getValue().getTipo());
        assertEquals(1L, transferencia.getValue().getFilialOrigemId());
        assertEquals(2L, transferencia.getValue().getFilialDestinoId());
        assertEquals(2L, carro.getFilialProprietariaId());
        assertEquals(2L, carro.getFilialPresencaId());
    }

    /**
     * Dano do cliente é cobrado no cartão garantidor, carro fica indisponível e conserto é agendado (RN36, RF36).
     */
    @Test
    @DisplayName("CT-DEV-09: dano do cliente é cobrado no cartão garantidor, carro fica indisponível e conserto é agendado (RN36, RF36)")
    void danoDoClienteComCartaoAprovado() {
        EstacaoServico estacao = new EstacaoServico();
        estacao.setId(3L);
        estacao.setNome("Auto Center");
        when(cenario.estacaoServicoDAO.listarAtivasQueAtendemFilial(1L)).thenReturn(List.of(estacao));
        when(cenario.operadoraCartaoDAO.cobrar(any(), eq(new BigDecimal("500.00")), anyString()))
                .thenReturn(new RespostaOperadora(true, "COB-1", "Transação aprovada"));

        ResumoDevolucao resumo = model.registrarDevolucao(comDano(true));

        assertEquals(new BigDecimal("500.00"), valorDo(resumo, TipoItemNotaFiscal.DANO));
        assertEquals(new BigDecimal("15.00"), valorDo(resumo, TipoItemNotaFiscal.IMPOSTO));
        assertEquals(StatusCarro.INDISPONIVEL, carro.getStatus());
        ArgumentCaptor<Manutencao> conserto = ArgumentCaptor.forClass(Manutencao.class);
        verify(cenario.manutencaoDAO).inserir(conserto.capture());
        assertEquals(TipoManutencao.CONSERTO, conserto.getValue().getTipo());
        assertEquals(StatusManutencao.AGENDADA, conserto.getValue().getStatus());
        assertEquals(3L, conserto.getValue().getEstacaoServicoId());
        assertEquals(LocalDateTime.of(2025, 3, 11, 8, 0), conserto.getValue().getInicioPrevisto());
        ArgumentCaptor<Pagamento> pagamento = ArgumentCaptor.forClass(Pagamento.class);
        verify(cenario.pagamentoDAO).inserir(pagamento.capture());
        assertEquals(StatusPagamento.CONFIRMADO, pagamento.getValue().getStatus());
        assertEquals(FormaPagamento.CARTAO_CREDITO, pagamento.getValue().getForma());
        assertEquals(70L, pagamento.getValue().getCartaoCreditoId());
        ArgumentCaptor<VistoriaCarro> vistoria = ArgumentCaptor.forClass(VistoriaCarro.class);
        verify(cenario.vistoriaCarroDAO).inserir(vistoria.capture());
        assertFalse(vistoria.getValue().getAprovada());
    }

    /**
     * Cobrança do dano recusada pela operadora registra problema de pagamento e mantém o item na nota.
     */
    @Test
    @DisplayName("CT-DEV-10: cobrança do dano recusada pela operadora registra problema de pagamento e mantém o item na nota")
    void danoComCartaoRecusado() {
        when(cenario.operadoraCartaoDAO.cobrar(any(), any(), anyString()))
                .thenReturn(new RespostaOperadora(false, null, "Transação negada"));

        ResumoDevolucao resumo = model.registrarDevolucao(comDano(true));

        assertEquals(new BigDecimal("500.00"), valorDo(resumo, TipoItemNotaFiscal.DANO));
        verify(cenario.pagamentoDAO, never()).inserir(any());
        ArgumentCaptor<OcorrenciaCliente> ocorrencia = ArgumentCaptor.forClass(OcorrenciaCliente.class);
        verify(cenario.ocorrenciaClienteDAO).inserir(ocorrencia.capture());
        assertEquals(TipoOcorrencia.PAGAMENTO, ocorrencia.getValue().getTipo());
        assertEquals(7L, ocorrencia.getValue().getClienteId());
        assertTrue(resumo.getAvisos().stream().anyMatch(a -> a.contains("recusou")));
    }

    /**
     * Dano sem responsabilidade do cliente não é cobrado, mas o carro vai para reparo.
     */
    @Test
    @DisplayName("CT-DEV-11: dano sem responsabilidade do cliente não é cobrado, mas o carro vai para reparo")
    void danoSemResponsabilidadeDoCliente() {
        ResumoDevolucao resumo = model.registrarDevolucao(comDano(false));

        assertNull(valorDo(resumo, TipoItemNotaFiscal.DANO));
        verify(cenario.operadoraCartaoDAO, never()).cobrar(any(), any(), anyString());
        assertEquals(StatusCarro.INDISPONIVEL, carro.getStatus());
    }

    /**
     * Sem estação de serviço para a filial, o carro fica indisponível e o agente é avisado.
     */
    @Test
    @DisplayName("CT-DEV-12: sem estação de serviço para a filial, o carro fica indisponível e o agente é avisado")
    void danoSemEstacaoDisponivel() {
        ResumoDevolucao resumo = model.registrarDevolucao(comDano(false));

        verify(cenario.manutencaoDAO, never()).inserir(any());
        assertTrue(resumo.getAvisos().stream().anyMatch(a -> a.contains("Nenhuma estação")));
        assertEquals(StatusCarro.INDISPONIVEL, carro.getStatus());
    }

    /**
     * Tanque abaixo do cheio cobra combustível, que exige valor informado.
     */
    @Test
    @DisplayName("CT-DEV-13: tanque abaixo do cheio cobra combustível, que exige valor informado")
    void cobraCombustivel() {
        DadosDevolucao semValor = new DadosDevolucao(5L, 1L, AGORA, 1500, "Ok", false, false, null, false, null, null);
        assertThrows(RegraNegocioException.class, () -> model.simularCobranca(semValor));

        DadosDevolucao comValor = new DadosDevolucao(5L, 1L, AGORA, 1500, "Ok", false, false, null, false,
                new BigDecimal("80"), null);
        ResumoDevolucao resumo = model.simularCobranca(comValor);

        assertEquals(new BigDecimal("80.00"), valorDo(resumo, TipoItemNotaFiscal.COMBUSTIVEL));
        assertEquals(new BigDecimal("19.00"), valorDo(resumo, TipoItemNotaFiscal.IMPOSTO));
    }

    /**
     * Carro de concorrente é devolvido à locadora externa, sem transferência de propriedade.
     */
    @Test
    @DisplayName("CT-DEV-14: carro de concorrente é devolvido à locadora externa, sem transferência de propriedade")
    void carroDeConcorrente() {
        carro.setOrigem(OrigemCarro.CONCORRENTE);
        carro.setFilialProprietariaId(null);

        model.registrarDevolucao(dados(2L, AGORA, 1500));

        assertEquals(StatusCarro.INDISPONIVEL, carro.getStatus());
        assertNull(carro.getFilialPresencaId());
        verify(cenario.transferenciaCarroDAO, never()).inserir(any());
    }

    /**
     * Acidente informado na devolução é registrado no histórico do cliente (RF25).
     */
    @Test
    @DisplayName("CT-DEV-15: acidente informado na devolução é registrado no histórico do cliente (RF25)")
    void registraAcidente() {
        DadosDevolucao dados = new DadosDevolucao(5L, 1L, AGORA, 1500, "Ok", false, false, null, true, null,
                "Colisão leve em estacionamento");

        model.registrarDevolucao(dados);

        ArgumentCaptor<OcorrenciaCliente> ocorrencia = ArgumentCaptor.forClass(OcorrenciaCliente.class);
        verify(cenario.ocorrenciaClienteDAO).inserir(ocorrencia.capture());
        assertEquals(TipoOcorrencia.ACIDENTE, ocorrencia.getValue().getTipo());
        assertEquals(5L, ocorrencia.getValue().getLocacaoId());
    }

    /**
     * Recusa retorno com data futura, anterior à retirada ou sem condições da vistoria.
     */
    @Test
    @DisplayName("CT-DEV-16: recusa retorno com data futura, anterior à retirada ou sem condições da vistoria")
    void recusaDadosInvalidos() {
        assertThrows(RegraNegocioException.class, () -> model.simularCobranca(dados(1L, AGORA.plusHours(1), 1500)));
        assertThrows(RegraNegocioException.class, () -> model.simularCobranca(dados(1L, AGORA.minusDays(4), 1500)));
        DadosDevolucao semCondicoes = new DadosDevolucao(5L, 1L, AGORA, 1500, " ", false, false, null, true, null, null);
        assertThrows(RegraNegocioException.class, () -> model.simularCobranca(semCondicoes));
    }

    /**
     * Recusa nova nota quando a locação já possui nota fiscal.
     */
    @Test
    @DisplayName("CT-DEV-17: recusa nova nota quando a locação já possui nota fiscal")
    void recusaNotaDuplicada() {
        when(cenario.notaFiscalDAO.buscarPorLocacao(5L)).thenReturn(Optional.of(new NotaFiscal()));

        assertThrows(RegraNegocioException.class, () -> model.registrarDevolucao(dados(1L, AGORA, 1500)));
        verify(cenario.notaFiscalDAO, never()).inserir(any());
    }

    /**
     * Lista apenas locações em andamento sem devolução e indica as atrasadas.
     */
    @Test
    @DisplayName("CT-DEV-18: lista apenas locações em andamento sem devolução e indica as atrasadas")
    void listaLocacoesEmAndamento() {
        locacao.setDevolucaoPrevista(AGORA.minusHours(5));
        Locacao devolvida = new Locacao();
        devolvida.setId(6L);
        devolvida.setCarroId(9L);
        devolvida.setDevolucaoPrevista(AGORA);
        devolvida.setDevolucaoReal(AGORA);
        when(cenario.locacaoDAO.listarPorStatus(StatusLocacao.EM_ANDAMENTO)).thenReturn(List.of(locacao, devolvida));

        List<LocacaoEmCurso> lista = model.listarLocacoesEmAndamento();

        assertEquals(1, lista.size());
        assertTrue(lista.get(0).atrasada());
        assertEquals(5, lista.get(0).getHorasAtraso());
    }

    /**
     * A taxa fora de ponto compara a filial de retorno com a de retirada, pois o cliente só escolhe onde devolver na devolução (RN28).
     */
    @Test
    @DisplayName("CT-DEV-19: devolução na própria filial de retirada não cobra taxa fora de ponto (RN28)")
    void retornoNaFilialDeRetiradaSemTaxa() {
        locacao.setFilialDevolucaoPrevistaId(2L);

        ResumoDevolucao resumo = model.simularCobranca(dados(1L, AGORA, 1500));

        assertNull(valorDo(resumo, TipoItemNotaFiscal.RETORNO_FORA_PONTO));
    }
}
