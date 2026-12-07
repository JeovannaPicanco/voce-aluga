package br.cefet.vocealuga.model;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import br.cefet.vocealuga.model.dao.OperadoraCartaoDAO;
import br.cefet.vocealuga.model.dao.AlocacaoReservaDAO;
import br.cefet.vocealuga.model.dao.AssinaturaAutorizacaoLocacaoDAO;
import br.cefet.vocealuga.model.dao.AtendimentoSolicitacaoCarroDAO;
import br.cefet.vocealuga.model.dao.AuditoriaDAO;
import br.cefet.vocealuga.model.dao.CarroDAO;
import br.cefet.vocealuga.model.dao.CartaoCreditoDAO;
import br.cefet.vocealuga.model.dao.ClienteDAO;
import br.cefet.vocealuga.model.dao.ClienteFidelidadeDAO;
import br.cefet.vocealuga.model.dao.CompraCarroDAO;
import br.cefet.vocealuga.model.dao.ContratoDAO;
import br.cefet.vocealuga.model.dao.EstacaoServicoDAO;
import br.cefet.vocealuga.model.dao.EstacaoServicoFilialDAO;
import br.cefet.vocealuga.model.dao.FilialDAO;
import br.cefet.vocealuga.model.dao.FilialGrupoCotaDAO;
import br.cefet.vocealuga.model.dao.FuncionarioDAO;
import br.cefet.vocealuga.model.dao.GrupoCarroDAO;
import br.cefet.vocealuga.model.dao.HabilitacaoDAO;
import br.cefet.vocealuga.model.dao.ListaNegraDAO;
import br.cefet.vocealuga.model.dao.LocacaoCarroConcorrenteDAO;
import br.cefet.vocealuga.model.dao.LocacaoDAO;
import br.cefet.vocealuga.model.dao.LocadoraExternaDAO;
import br.cefet.vocealuga.model.dao.ManutencaoDAO;
import br.cefet.vocealuga.model.dao.ModeloCarroDAO;
import br.cefet.vocealuga.model.dao.MovimentoPontosDAO;
import br.cefet.vocealuga.model.dao.NotaFiscalDAO;
import br.cefet.vocealuga.model.dao.NotaFiscalItemDAO;
import br.cefet.vocealuga.model.dao.OcorrenciaClienteDAO;
import br.cefet.vocealuga.model.dao.PagamentoDAO;
import br.cefet.vocealuga.model.dao.ParametroSistemaDAO;
import br.cefet.vocealuga.model.dao.PreAutorizacaoCreditoDAO;
import br.cefet.vocealuga.model.dao.ProgramaFidelidadeDAO;
import br.cefet.vocealuga.model.dao.ReservaDAO;
import br.cefet.vocealuga.model.dao.SeguroMotoristaDAO;
import br.cefet.vocealuga.model.dao.SolicitacaoCarroDAO;
import br.cefet.vocealuga.model.dao.SolicitacaoExtensaoLocacaoDAO;
import br.cefet.vocealuga.model.dao.TransferenciaCarroDAO;
import br.cefet.vocealuga.model.dao.VendaCarroDAO;
import br.cefet.vocealuga.model.dao.VistoriaCarroDAO;
import br.cefet.vocealuga.model.dao.Transacao;
import br.cefet.vocealuga.model.entity.Funcionario;
import br.cefet.vocealuga.model.entity.ParametroSistema;
import br.cefet.vocealuga.model.entity.enums.PapelFuncionario;
import br.cefet.vocealuga.model.factory.DAOFactory;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Ambiente comum dos testes de Model.
 * <p>
 * Monta uma {@link DAOFactory} simulada em que todos os DAOs são mocks, a
 * transação apenas executa a operação, o relógio está parado em
 * {@link #AGORA} e os parâmetros do sistema têm os valores do {@code seed.sql}.
 */
class Cenario {

    /** Instante fixo usado como "agora" nos testes: segunda-feira, 10/03/2025, 10h. */
    static final LocalDateTime AGORA = LocalDateTime.of(2025, 3, 10, 10, 0);

    /** Fábrica de DAOs simulada entregue aos Models. */
    final DAOFactory daos = mock(DAOFactory.class);
    /** Transação simulada, que apenas executa a operação. */
    final Transacao transacao = mock(Transacao.class);
    /** Operadora de cartão simulada. */
    final OperadoraCartaoDAO operadoraCartaoDAO = mock(OperadoraCartaoDAO.class);
    /** DAO simulado da tabela {@code alocacao_reserva}. */
    final AlocacaoReservaDAO alocacaoReservaDAO = mock(AlocacaoReservaDAO.class);
    /** DAO simulado da tabela {@code assinatura_autorizacao_locacao}. */
    final AssinaturaAutorizacaoLocacaoDAO assinaturaAutorizacaoLocacaoDAO = mock(AssinaturaAutorizacaoLocacaoDAO.class);
    /** DAO simulado da tabela {@code atendimento_solicitacao_carro}. */
    final AtendimentoSolicitacaoCarroDAO atendimentoSolicitacaoCarroDAO = mock(AtendimentoSolicitacaoCarroDAO.class);
    /** DAO simulado da tabela {@code auditoria}. */
    final AuditoriaDAO auditoriaDAO = mock(AuditoriaDAO.class);
    /** DAO simulado da tabela {@code carro}. */
    final CarroDAO carroDAO = mock(CarroDAO.class);
    /** DAO simulado da tabela {@code cartao_credito}. */
    final CartaoCreditoDAO cartaoCreditoDAO = mock(CartaoCreditoDAO.class);
    /** DAO simulado da tabela {@code cliente}. */
    final ClienteDAO clienteDAO = mock(ClienteDAO.class);
    /** DAO simulado da tabela {@code cliente_fidelidade}. */
    final ClienteFidelidadeDAO clienteFidelidadeDAO = mock(ClienteFidelidadeDAO.class);
    /** DAO simulado da tabela {@code compra_carro}. */
    final CompraCarroDAO compraCarroDAO = mock(CompraCarroDAO.class);
    /** DAO simulado da tabela {@code contrato}. */
    final ContratoDAO contratoDAO = mock(ContratoDAO.class);
    /** DAO simulado da tabela {@code estacao_servico}. */
    final EstacaoServicoDAO estacaoServicoDAO = mock(EstacaoServicoDAO.class);
    /** DAO simulado da tabela {@code estacao_servico_filial}. */
    final EstacaoServicoFilialDAO estacaoServicoFilialDAO = mock(EstacaoServicoFilialDAO.class);
    /** DAO simulado da tabela {@code filial}. */
    final FilialDAO filialDAO = mock(FilialDAO.class);
    /** DAO simulado da tabela {@code filial_grupo_cota}. */
    final FilialGrupoCotaDAO filialGrupoCotaDAO = mock(FilialGrupoCotaDAO.class);
    /** DAO simulado da tabela {@code funcionario}. */
    final FuncionarioDAO funcionarioDAO = mock(FuncionarioDAO.class);
    /** DAO simulado da tabela {@code grupo_carro}. */
    final GrupoCarroDAO grupoCarroDAO = mock(GrupoCarroDAO.class);
    /** DAO simulado da tabela {@code habilitacao}. */
    final HabilitacaoDAO habilitacaoDAO = mock(HabilitacaoDAO.class);
    /** DAO simulado da tabela {@code lista_negra}. */
    final ListaNegraDAO listaNegraDAO = mock(ListaNegraDAO.class);
    /** DAO simulado da tabela {@code locacao_carro_concorrente}. */
    final LocacaoCarroConcorrenteDAO locacaoCarroConcorrenteDAO = mock(LocacaoCarroConcorrenteDAO.class);
    /** DAO simulado da tabela {@code locacao}. */
    final LocacaoDAO locacaoDAO = mock(LocacaoDAO.class);
    /** DAO simulado da tabela {@code locadora_externa}. */
    final LocadoraExternaDAO locadoraExternaDAO = mock(LocadoraExternaDAO.class);
    /** DAO simulado da tabela {@code manutencao}. */
    final ManutencaoDAO manutencaoDAO = mock(ManutencaoDAO.class);
    /** DAO simulado da tabela {@code modelo_carro}. */
    final ModeloCarroDAO modeloCarroDAO = mock(ModeloCarroDAO.class);
    /** DAO simulado da tabela {@code movimento_pontos}. */
    final MovimentoPontosDAO movimentoPontosDAO = mock(MovimentoPontosDAO.class);
    /** DAO simulado da tabela {@code nota_fiscal}. */
    final NotaFiscalDAO notaFiscalDAO = mock(NotaFiscalDAO.class);
    /** DAO simulado da tabela {@code nota_fiscal_item}. */
    final NotaFiscalItemDAO notaFiscalItemDAO = mock(NotaFiscalItemDAO.class);
    /** DAO simulado da tabela {@code ocorrencia_cliente}. */
    final OcorrenciaClienteDAO ocorrenciaClienteDAO = mock(OcorrenciaClienteDAO.class);
    /** DAO simulado da tabela {@code pagamento}. */
    final PagamentoDAO pagamentoDAO = mock(PagamentoDAO.class);
    /** DAO simulado da tabela {@code parametro_sistema}. */
    final ParametroSistemaDAO parametroSistemaDAO = mock(ParametroSistemaDAO.class);
    /** DAO simulado da tabela {@code pre_autorizacao_credito}. */
    final PreAutorizacaoCreditoDAO preAutorizacaoCreditoDAO = mock(PreAutorizacaoCreditoDAO.class);
    /** DAO simulado da tabela {@code programa_fidelidade}. */
    final ProgramaFidelidadeDAO programaFidelidadeDAO = mock(ProgramaFidelidadeDAO.class);
    /** DAO simulado da tabela {@code reserva}. */
    final ReservaDAO reservaDAO = mock(ReservaDAO.class);
    /** DAO simulado da tabela {@code seguro_motorista}. */
    final SeguroMotoristaDAO seguroMotoristaDAO = mock(SeguroMotoristaDAO.class);
    /** DAO simulado da tabela {@code solicitacao_carro}. */
    final SolicitacaoCarroDAO solicitacaoCarroDAO = mock(SolicitacaoCarroDAO.class);
    /** DAO simulado da tabela {@code solicitacao_extensao_locacao}. */
    final SolicitacaoExtensaoLocacaoDAO solicitacaoExtensaoLocacaoDAO = mock(SolicitacaoExtensaoLocacaoDAO.class);
    /** DAO simulado da tabela {@code transferencia_carro}. */
    final TransferenciaCarroDAO transferenciaCarroDAO = mock(TransferenciaCarroDAO.class);
    /** DAO simulado da tabela {@code venda_carro}. */
    final VendaCarroDAO vendaCarroDAO = mock(VendaCarroDAO.class);
    /** DAO simulado da tabela {@code vistoria_carro}. */
    final VistoriaCarroDAO vistoriaCarroDAO = mock(VistoriaCarroDAO.class);
    /** Relógio parado em {@link #AGORA}. */
    final Clock relogio = Clock.fixed(AGORA.atZone(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());
    /** Sessão do funcionário usada pelos Models. */
    final Sessao sessao = new Sessao();
    /** Valores dos parâmetros do sistema devolvidos pelo DAO simulado. */
    final Map<String, String> parametros = new HashMap<>();

    /**
     * Cria os mocks e define o comportamento padrão da fábrica, da transação e dos parâmetros.
     */
    Cenario() {
        when(daos.getAlocacaoReservaDAO()).thenReturn(alocacaoReservaDAO);
        when(daos.getAssinaturaAutorizacaoLocacaoDAO()).thenReturn(assinaturaAutorizacaoLocacaoDAO);
        when(daos.getAtendimentoSolicitacaoCarroDAO()).thenReturn(atendimentoSolicitacaoCarroDAO);
        when(daos.getAuditoriaDAO()).thenReturn(auditoriaDAO);
        when(daos.getCarroDAO()).thenReturn(carroDAO);
        when(daos.getCartaoCreditoDAO()).thenReturn(cartaoCreditoDAO);
        when(daos.getClienteDAO()).thenReturn(clienteDAO);
        when(daos.getClienteFidelidadeDAO()).thenReturn(clienteFidelidadeDAO);
        when(daos.getCompraCarroDAO()).thenReturn(compraCarroDAO);
        when(daos.getContratoDAO()).thenReturn(contratoDAO);
        when(daos.getEstacaoServicoDAO()).thenReturn(estacaoServicoDAO);
        when(daos.getEstacaoServicoFilialDAO()).thenReturn(estacaoServicoFilialDAO);
        when(daos.getFilialDAO()).thenReturn(filialDAO);
        when(daos.getFilialGrupoCotaDAO()).thenReturn(filialGrupoCotaDAO);
        when(daos.getFuncionarioDAO()).thenReturn(funcionarioDAO);
        when(daos.getGrupoCarroDAO()).thenReturn(grupoCarroDAO);
        when(daos.getHabilitacaoDAO()).thenReturn(habilitacaoDAO);
        when(daos.getListaNegraDAO()).thenReturn(listaNegraDAO);
        when(daos.getLocacaoCarroConcorrenteDAO()).thenReturn(locacaoCarroConcorrenteDAO);
        when(daos.getLocacaoDAO()).thenReturn(locacaoDAO);
        when(daos.getLocadoraExternaDAO()).thenReturn(locadoraExternaDAO);
        when(daos.getManutencaoDAO()).thenReturn(manutencaoDAO);
        when(daos.getModeloCarroDAO()).thenReturn(modeloCarroDAO);
        when(daos.getMovimentoPontosDAO()).thenReturn(movimentoPontosDAO);
        when(daos.getNotaFiscalDAO()).thenReturn(notaFiscalDAO);
        when(daos.getNotaFiscalItemDAO()).thenReturn(notaFiscalItemDAO);
        when(daos.getOcorrenciaClienteDAO()).thenReturn(ocorrenciaClienteDAO);
        when(daos.getPagamentoDAO()).thenReturn(pagamentoDAO);
        when(daos.getParametroSistemaDAO()).thenReturn(parametroSistemaDAO);
        when(daos.getPreAutorizacaoCreditoDAO()).thenReturn(preAutorizacaoCreditoDAO);
        when(daos.getProgramaFidelidadeDAO()).thenReturn(programaFidelidadeDAO);
        when(daos.getReservaDAO()).thenReturn(reservaDAO);
        when(daos.getSeguroMotoristaDAO()).thenReturn(seguroMotoristaDAO);
        when(daos.getSolicitacaoCarroDAO()).thenReturn(solicitacaoCarroDAO);
        when(daos.getSolicitacaoExtensaoLocacaoDAO()).thenReturn(solicitacaoExtensaoLocacaoDAO);
        when(daos.getTransferenciaCarroDAO()).thenReturn(transferenciaCarroDAO);
        when(daos.getVendaCarroDAO()).thenReturn(vendaCarroDAO);
        when(daos.getVistoriaCarroDAO()).thenReturn(vistoriaCarroDAO);
        when(daos.getTransacao()).thenReturn(transacao);
        when(daos.getOperadoraCartaoDAO()).thenReturn(operadoraCartaoDAO);
        doAnswer(chamada -> {
            chamada.<Runnable>getArgument(0).run();
            return null;
        }).when(transacao).executar(any(Runnable.class));
        when(transacao.executarComResultado(any())).thenAnswer(chamada -> chamada.<Supplier<?>>getArgument(0).get());
        parametrosPadrao();
        when(parametroSistemaDAO.buscarPorChave(anyString())).thenAnswer(chamada -> {
            String chave = chamada.getArgument(0);
            if (!parametros.containsKey(chave)) {
                return Optional.empty();
            }
            ParametroSistema parametro = new ParametroSistema();
            parametro.setChave(chave);
            parametro.setValor(parametros.get(chave));
            return Optional.of(parametro);
        });
        entrarComo(PapelFuncionario.AGENTE);
    }

    /**
     * Coloca na sessão um funcionário da filial 1 com o papel indicado.
     *
     * @param papel papel do funcionário
     */
    void entrarComo(PapelFuncionario papel) {
        Funcionario funcionario = new Funcionario();
        funcionario.setId(papel == PapelFuncionario.GERENTE ? 1L : 2L);
        funcionario.setFilialId(1L);
        funcionario.setNome(papel == PapelFuncionario.GERENTE ? "Gerente" : "Agente");
        funcionario.setPapel(papel);
        funcionario.setAtivo(true);
        sessao.setUsuario(funcionario);
    }

    /**
     * Preenche os parâmetros com os mesmos valores do {@code seed.sql}.
     */
    private void parametrosPadrao() {
        parametros.put(Parametros.TAXA_RETORNO_FORA_PONTO, "150.00");
        parametros.put(Parametros.ALIQUOTA_IMPOSTO, "0.05");
        parametros.put(Parametros.TOLERANCIA_NAO_COMPARECIMENTO_MIN, "90");
        parametros.put(Parametros.LIMITE_ATRASO_HORARIO_HORAS, "6");
        parametros.put(Parametros.ANTECEDENCIA_LOCACAO_GRATUITA_DIAS, "14");
        parametros.put(Parametros.VALIDADE_PONTOS_ANOS, "3");
        parametros.put(Parametros.VALOR_RESGATE_PONTO, "0.10");
        parametros.put(Parametros.PERCENTUAL_RESERVA_IMEDIATA, "10");
        parametros.put(Parametros.IDADE_MINIMA_MOTORISTA, "25");
        parametros.put(Parametros.TEMPO_MINIMO_HABILITACAO_ANOS, "1");
        parametros.put(Parametros.DIAS_ATRASO_ACIONAMENTO, "3");
        parametros.put(Parametros.REVISAO_INTERVALO_MESES, "3");
        parametros.put(Parametros.REVISAO_INTERVALO_KM, "10000");
        parametros.put(Parametros.TOLERANCIA_ATRASO_REVISAO_PERCENTUAL, "10");
        parametros.put(Parametros.VENDA_IDADE_MESES, "12");
        parametros.put(Parametros.VENDA_KM, "40000");
        parametros.put(Parametros.MARGEM_COTA_PERCENTUAL, "10");
        parametros.put(Parametros.HORAS_PREPARO_TRANSFERENCIA, "6");
    }
}
