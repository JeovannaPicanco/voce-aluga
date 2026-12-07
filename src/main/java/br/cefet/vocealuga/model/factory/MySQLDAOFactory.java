package br.cefet.vocealuga.model.factory;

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
import br.cefet.vocealuga.model.dao.LocacaoDAO;
import br.cefet.vocealuga.model.dao.LocacaoCarroConcorrenteDAO;
import br.cefet.vocealuga.model.dao.LocadoraExternaDAO;
import br.cefet.vocealuga.model.dao.ManutencaoDAO;
import br.cefet.vocealuga.model.dao.ModeloCarroDAO;
import br.cefet.vocealuga.model.dao.MovimentoPontosDAO;
import br.cefet.vocealuga.model.dao.NotaFiscalDAO;
import br.cefet.vocealuga.model.dao.NotaFiscalItemDAO;
import br.cefet.vocealuga.model.dao.OcorrenciaClienteDAO;
import br.cefet.vocealuga.model.dao.OperadoraCartaoDAO;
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
import br.cefet.vocealuga.model.dao.mysql.AlocacaoReservaDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.AssinaturaAutorizacaoLocacaoDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.AtendimentoSolicitacaoCarroDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.AuditoriaDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.CarroDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.CartaoCreditoDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.ClienteDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.ClienteFidelidadeDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.CompraCarroDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.ContratoDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.EstacaoServicoDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.EstacaoServicoFilialDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.FilialDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.FilialGrupoCotaDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.FuncionarioDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.GrupoCarroDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.HabilitacaoDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.ListaNegraDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.LocacaoDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.LocacaoCarroConcorrenteDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.LocadoraExternaDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.ManutencaoDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.ModeloCarroDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.MovimentoPontosDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.NotaFiscalDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.NotaFiscalItemDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.OcorrenciaClienteDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.PagamentoDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.ParametroSistemaDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.PreAutorizacaoCreditoDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.ProgramaFidelidadeDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.ReservaDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.SeguroMotoristaDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.SolicitacaoCarroDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.SolicitacaoExtensaoLocacaoDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.TransferenciaCarroDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.VendaCarroDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.VistoriaCarroDAOMySQL;
import br.cefet.vocealuga.model.dao.mysql.TransacaoMySQL;
import br.cefet.vocealuga.model.dao.simulated.OperadoraCartaoDAOSimulada;

/**
 * Fábrica que entrega as implementações JDBC para MySQL de cada DAO.
 * <p>
 * A operadora de cartão não faz parte do banco da Você Aluga e é atendida por uma
 * implementação simulada.
 */
public class MySQLDAOFactory extends DAOFactory {

    /** Transação compartilhada pelos DAOs. */
    private final Transacao transacao = new TransacaoMySQL();
    /** Operadora de cartão simulada. */
    private final OperadoraCartaoDAO operadoraCartaoDAO = new OperadoraCartaoDAOSimulada();
    /** DAO da tabela {@code filial}. */
    private final FilialDAO filialDAO = new FilialDAOMySQL();
    /** DAO da tabela {@code funcionario}. */
    private final FuncionarioDAO funcionarioDAO = new FuncionarioDAOMySQL();
    /** DAO da tabela {@code grupo_carro}. */
    private final GrupoCarroDAO grupoCarroDAO = new GrupoCarroDAOMySQL();
    /** DAO da tabela {@code modelo_carro}. */
    private final ModeloCarroDAO modeloCarroDAO = new ModeloCarroDAOMySQL();
    /** DAO da tabela {@code filial_grupo_cota}. */
    private final FilialGrupoCotaDAO filialGrupoCotaDAO = new FilialGrupoCotaDAOMySQL();
    /** DAO da tabela {@code locadora_externa}. */
    private final LocadoraExternaDAO locadoraExternaDAO = new LocadoraExternaDAOMySQL();
    /** DAO da tabela {@code carro}. */
    private final CarroDAO carroDAO = new CarroDAOMySQL();
    /** DAO da tabela {@code cliente}. */
    private final ClienteDAO clienteDAO = new ClienteDAOMySQL();
    /** DAO da tabela {@code habilitacao}. */
    private final HabilitacaoDAO habilitacaoDAO = new HabilitacaoDAOMySQL();
    /** DAO da tabela {@code cartao_credito}. */
    private final CartaoCreditoDAO cartaoCreditoDAO = new CartaoCreditoDAOMySQL();
    /** DAO da tabela {@code seguro_motorista}. */
    private final SeguroMotoristaDAO seguroMotoristaDAO = new SeguroMotoristaDAOMySQL();
    /** DAO da tabela {@code lista_negra}. */
    private final ListaNegraDAO listaNegraDAO = new ListaNegraDAOMySQL();
    /** DAO da tabela {@code reserva}. */
    private final ReservaDAO reservaDAO = new ReservaDAOMySQL();
    /** DAO da tabela {@code alocacao_reserva}. */
    private final AlocacaoReservaDAO alocacaoReservaDAO = new AlocacaoReservaDAOMySQL();
    /** DAO da tabela {@code locacao}. */
    private final LocacaoDAO locacaoDAO = new LocacaoDAOMySQL();
    /** DAO da tabela {@code contrato}. */
    private final ContratoDAO contratoDAO = new ContratoDAOMySQL();
    /** DAO da tabela {@code assinatura_autorizacao_locacao}. */
    private final AssinaturaAutorizacaoLocacaoDAO assinaturaAutorizacaoLocacaoDAO = new AssinaturaAutorizacaoLocacaoDAOMySQL();
    /** DAO da tabela {@code pre_autorizacao_credito}. */
    private final PreAutorizacaoCreditoDAO preAutorizacaoCreditoDAO = new PreAutorizacaoCreditoDAOMySQL();
    /** DAO da tabela {@code solicitacao_extensao_locacao}. */
    private final SolicitacaoExtensaoLocacaoDAO solicitacaoExtensaoLocacaoDAO = new SolicitacaoExtensaoLocacaoDAOMySQL();
    /** DAO da tabela {@code ocorrencia_cliente}. */
    private final OcorrenciaClienteDAO ocorrenciaClienteDAO = new OcorrenciaClienteDAOMySQL();
    /** DAO da tabela {@code estacao_servico}. */
    private final EstacaoServicoDAO estacaoServicoDAO = new EstacaoServicoDAOMySQL();
    /** DAO da tabela {@code estacao_servico_filial}. */
    private final EstacaoServicoFilialDAO estacaoServicoFilialDAO = new EstacaoServicoFilialDAOMySQL();
    /** DAO da tabela {@code manutencao}. */
    private final ManutencaoDAO manutencaoDAO = new ManutencaoDAOMySQL();
    /** DAO da tabela {@code solicitacao_carro}. */
    private final SolicitacaoCarroDAO solicitacaoCarroDAO = new SolicitacaoCarroDAOMySQL();
    /** DAO da tabela {@code transferencia_carro}. */
    private final TransferenciaCarroDAO transferenciaCarroDAO = new TransferenciaCarroDAOMySQL();
    /** DAO da tabela {@code atendimento_solicitacao_carro}. */
    private final AtendimentoSolicitacaoCarroDAO atendimentoSolicitacaoCarroDAO = new AtendimentoSolicitacaoCarroDAOMySQL();
    /** DAO da tabela {@code compra_carro}. */
    private final CompraCarroDAO compraCarroDAO = new CompraCarroDAOMySQL();
    /** DAO da tabela {@code venda_carro}. */
    private final VendaCarroDAO vendaCarroDAO = new VendaCarroDAOMySQL();
    /** DAO da tabela {@code locacao_carro_concorrente}. */
    private final LocacaoCarroConcorrenteDAO locacaoCarroConcorrenteDAO = new LocacaoCarroConcorrenteDAOMySQL();
    /** DAO da tabela {@code vistoria_carro}. */
    private final VistoriaCarroDAO vistoriaCarroDAO = new VistoriaCarroDAOMySQL();
    /** DAO da tabela {@code programa_fidelidade}. */
    private final ProgramaFidelidadeDAO programaFidelidadeDAO = new ProgramaFidelidadeDAOMySQL();
    /** DAO da tabela {@code cliente_fidelidade}. */
    private final ClienteFidelidadeDAO clienteFidelidadeDAO = new ClienteFidelidadeDAOMySQL();
    /** DAO da tabela {@code movimento_pontos}. */
    private final MovimentoPontosDAO movimentoPontosDAO = new MovimentoPontosDAOMySQL();
    /** DAO da tabela {@code nota_fiscal}. */
    private final NotaFiscalDAO notaFiscalDAO = new NotaFiscalDAOMySQL();
    /** DAO da tabela {@code nota_fiscal_item}. */
    private final NotaFiscalItemDAO notaFiscalItemDAO = new NotaFiscalItemDAOMySQL();
    /** DAO da tabela {@code pagamento}. */
    private final PagamentoDAO pagamentoDAO = new PagamentoDAOMySQL();
    /** DAO da tabela {@code parametro_sistema}. */
    private final ParametroSistemaDAO parametroSistemaDAO = new ParametroSistemaDAOMySQL();
    /** DAO da tabela {@code auditoria}. */
    private final AuditoriaDAO auditoriaDAO = new AuditoriaDAOMySQL();

    @Override
    public Transacao getTransacao() {
        return this.transacao;
    }

    @Override
    public OperadoraCartaoDAO getOperadoraCartaoDAO() {
        return this.operadoraCartaoDAO;
    }

    @Override
    public FilialDAO getFilialDAO() {
        return this.filialDAO;
    }

    @Override
    public FuncionarioDAO getFuncionarioDAO() {
        return this.funcionarioDAO;
    }

    @Override
    public GrupoCarroDAO getGrupoCarroDAO() {
        return this.grupoCarroDAO;
    }

    @Override
    public ModeloCarroDAO getModeloCarroDAO() {
        return this.modeloCarroDAO;
    }

    @Override
    public FilialGrupoCotaDAO getFilialGrupoCotaDAO() {
        return this.filialGrupoCotaDAO;
    }

    @Override
    public LocadoraExternaDAO getLocadoraExternaDAO() {
        return this.locadoraExternaDAO;
    }

    @Override
    public CarroDAO getCarroDAO() {
        return this.carroDAO;
    }

    @Override
    public ClienteDAO getClienteDAO() {
        return this.clienteDAO;
    }

    @Override
    public HabilitacaoDAO getHabilitacaoDAO() {
        return this.habilitacaoDAO;
    }

    @Override
    public CartaoCreditoDAO getCartaoCreditoDAO() {
        return this.cartaoCreditoDAO;
    }

    @Override
    public SeguroMotoristaDAO getSeguroMotoristaDAO() {
        return this.seguroMotoristaDAO;
    }

    @Override
    public ListaNegraDAO getListaNegraDAO() {
        return this.listaNegraDAO;
    }

    @Override
    public ReservaDAO getReservaDAO() {
        return this.reservaDAO;
    }

    @Override
    public AlocacaoReservaDAO getAlocacaoReservaDAO() {
        return this.alocacaoReservaDAO;
    }

    @Override
    public LocacaoDAO getLocacaoDAO() {
        return this.locacaoDAO;
    }

    @Override
    public ContratoDAO getContratoDAO() {
        return this.contratoDAO;
    }

    @Override
    public AssinaturaAutorizacaoLocacaoDAO getAssinaturaAutorizacaoLocacaoDAO() {
        return this.assinaturaAutorizacaoLocacaoDAO;
    }

    @Override
    public PreAutorizacaoCreditoDAO getPreAutorizacaoCreditoDAO() {
        return this.preAutorizacaoCreditoDAO;
    }

    @Override
    public SolicitacaoExtensaoLocacaoDAO getSolicitacaoExtensaoLocacaoDAO() {
        return this.solicitacaoExtensaoLocacaoDAO;
    }

    @Override
    public OcorrenciaClienteDAO getOcorrenciaClienteDAO() {
        return this.ocorrenciaClienteDAO;
    }

    @Override
    public EstacaoServicoDAO getEstacaoServicoDAO() {
        return this.estacaoServicoDAO;
    }

    @Override
    public EstacaoServicoFilialDAO getEstacaoServicoFilialDAO() {
        return this.estacaoServicoFilialDAO;
    }

    @Override
    public ManutencaoDAO getManutencaoDAO() {
        return this.manutencaoDAO;
    }

    @Override
    public SolicitacaoCarroDAO getSolicitacaoCarroDAO() {
        return this.solicitacaoCarroDAO;
    }

    @Override
    public TransferenciaCarroDAO getTransferenciaCarroDAO() {
        return this.transferenciaCarroDAO;
    }

    @Override
    public AtendimentoSolicitacaoCarroDAO getAtendimentoSolicitacaoCarroDAO() {
        return this.atendimentoSolicitacaoCarroDAO;
    }

    @Override
    public CompraCarroDAO getCompraCarroDAO() {
        return this.compraCarroDAO;
    }

    @Override
    public VendaCarroDAO getVendaCarroDAO() {
        return this.vendaCarroDAO;
    }

    @Override
    public LocacaoCarroConcorrenteDAO getLocacaoCarroConcorrenteDAO() {
        return this.locacaoCarroConcorrenteDAO;
    }

    @Override
    public VistoriaCarroDAO getVistoriaCarroDAO() {
        return this.vistoriaCarroDAO;
    }

    @Override
    public ProgramaFidelidadeDAO getProgramaFidelidadeDAO() {
        return this.programaFidelidadeDAO;
    }

    @Override
    public ClienteFidelidadeDAO getClienteFidelidadeDAO() {
        return this.clienteFidelidadeDAO;
    }

    @Override
    public MovimentoPontosDAO getMovimentoPontosDAO() {
        return this.movimentoPontosDAO;
    }

    @Override
    public NotaFiscalDAO getNotaFiscalDAO() {
        return this.notaFiscalDAO;
    }

    @Override
    public NotaFiscalItemDAO getNotaFiscalItemDAO() {
        return this.notaFiscalItemDAO;
    }

    @Override
    public PagamentoDAO getPagamentoDAO() {
        return this.pagamentoDAO;
    }

    @Override
    public ParametroSistemaDAO getParametroSistemaDAO() {
        return this.parametroSistemaDAO;
    }

    @Override
    public AuditoriaDAO getAuditoriaDAO() {
        return this.auditoriaDAO;
    }
}
