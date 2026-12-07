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

/**
 * Fábrica abstrata de DAOs.
 * <p>
 * O restante do Model pede os DAOs a esta fábrica sem conhecer a fonte de dados
 * concreta, o que permite trocar a implementação (MySQL, simulada) sem alterar
 * as regras de negócio.
 */
public abstract class DAOFactory {

    /** Fábrica em uso pela aplicação. */
    private static DAOFactory instancia;

    /**
     * Retorna a fábrica configurada para a aplicação, criando a fábrica MySQL na primeira chamada.
     *
     * @return fábrica de DAOs em uso
     */
    public static synchronized DAOFactory getDAOFactory() {
        if (instancia == null) {
            instancia = new MySQLDAOFactory();
        }
        return instancia;
    }

    /**
     * @return controle de transação compartilhado pelos DAOs desta fábrica
     */
    public abstract Transacao getTransacao();

    /**
     * @return DAO de comunicação com a operadora de cartão de crédito
     */
    public abstract OperadoraCartaoDAO getOperadoraCartaoDAO();

    /**
     * @return DAO da tabela {@code filial}
     */
    public abstract FilialDAO getFilialDAO();

    /**
     * @return DAO da tabela {@code funcionario}
     */
    public abstract FuncionarioDAO getFuncionarioDAO();

    /**
     * @return DAO da tabela {@code grupo_carro}
     */
    public abstract GrupoCarroDAO getGrupoCarroDAO();

    /**
     * @return DAO da tabela {@code modelo_carro}
     */
    public abstract ModeloCarroDAO getModeloCarroDAO();

    /**
     * @return DAO da tabela {@code filial_grupo_cota}
     */
    public abstract FilialGrupoCotaDAO getFilialGrupoCotaDAO();

    /**
     * @return DAO da tabela {@code locadora_externa}
     */
    public abstract LocadoraExternaDAO getLocadoraExternaDAO();

    /**
     * @return DAO da tabela {@code carro}
     */
    public abstract CarroDAO getCarroDAO();

    /**
     * @return DAO da tabela {@code cliente}
     */
    public abstract ClienteDAO getClienteDAO();

    /**
     * @return DAO da tabela {@code habilitacao}
     */
    public abstract HabilitacaoDAO getHabilitacaoDAO();

    /**
     * @return DAO da tabela {@code cartao_credito}
     */
    public abstract CartaoCreditoDAO getCartaoCreditoDAO();

    /**
     * @return DAO da tabela {@code seguro_motorista}
     */
    public abstract SeguroMotoristaDAO getSeguroMotoristaDAO();

    /**
     * @return DAO da tabela {@code lista_negra}
     */
    public abstract ListaNegraDAO getListaNegraDAO();

    /**
     * @return DAO da tabela {@code reserva}
     */
    public abstract ReservaDAO getReservaDAO();

    /**
     * @return DAO da tabela {@code alocacao_reserva}
     */
    public abstract AlocacaoReservaDAO getAlocacaoReservaDAO();

    /**
     * @return DAO da tabela {@code locacao}
     */
    public abstract LocacaoDAO getLocacaoDAO();

    /**
     * @return DAO da tabela {@code contrato}
     */
    public abstract ContratoDAO getContratoDAO();

    /**
     * @return DAO da tabela {@code assinatura_autorizacao_locacao}
     */
    public abstract AssinaturaAutorizacaoLocacaoDAO getAssinaturaAutorizacaoLocacaoDAO();

    /**
     * @return DAO da tabela {@code pre_autorizacao_credito}
     */
    public abstract PreAutorizacaoCreditoDAO getPreAutorizacaoCreditoDAO();

    /**
     * @return DAO da tabela {@code solicitacao_extensao_locacao}
     */
    public abstract SolicitacaoExtensaoLocacaoDAO getSolicitacaoExtensaoLocacaoDAO();

    /**
     * @return DAO da tabela {@code ocorrencia_cliente}
     */
    public abstract OcorrenciaClienteDAO getOcorrenciaClienteDAO();

    /**
     * @return DAO da tabela {@code estacao_servico}
     */
    public abstract EstacaoServicoDAO getEstacaoServicoDAO();

    /**
     * @return DAO da tabela {@code estacao_servico_filial}
     */
    public abstract EstacaoServicoFilialDAO getEstacaoServicoFilialDAO();

    /**
     * @return DAO da tabela {@code manutencao}
     */
    public abstract ManutencaoDAO getManutencaoDAO();

    /**
     * @return DAO da tabela {@code solicitacao_carro}
     */
    public abstract SolicitacaoCarroDAO getSolicitacaoCarroDAO();

    /**
     * @return DAO da tabela {@code transferencia_carro}
     */
    public abstract TransferenciaCarroDAO getTransferenciaCarroDAO();

    /**
     * @return DAO da tabela {@code atendimento_solicitacao_carro}
     */
    public abstract AtendimentoSolicitacaoCarroDAO getAtendimentoSolicitacaoCarroDAO();

    /**
     * @return DAO da tabela {@code compra_carro}
     */
    public abstract CompraCarroDAO getCompraCarroDAO();

    /**
     * @return DAO da tabela {@code venda_carro}
     */
    public abstract VendaCarroDAO getVendaCarroDAO();

    /**
     * @return DAO da tabela {@code locacao_carro_concorrente}
     */
    public abstract LocacaoCarroConcorrenteDAO getLocacaoCarroConcorrenteDAO();

    /**
     * @return DAO da tabela {@code vistoria_carro}
     */
    public abstract VistoriaCarroDAO getVistoriaCarroDAO();

    /**
     * @return DAO da tabela {@code programa_fidelidade}
     */
    public abstract ProgramaFidelidadeDAO getProgramaFidelidadeDAO();

    /**
     * @return DAO da tabela {@code cliente_fidelidade}
     */
    public abstract ClienteFidelidadeDAO getClienteFidelidadeDAO();

    /**
     * @return DAO da tabela {@code movimento_pontos}
     */
    public abstract MovimentoPontosDAO getMovimentoPontosDAO();

    /**
     * @return DAO da tabela {@code nota_fiscal}
     */
    public abstract NotaFiscalDAO getNotaFiscalDAO();

    /**
     * @return DAO da tabela {@code nota_fiscal_item}
     */
    public abstract NotaFiscalItemDAO getNotaFiscalItemDAO();

    /**
     * @return DAO da tabela {@code pagamento}
     */
    public abstract PagamentoDAO getPagamentoDAO();

    /**
     * @return DAO da tabela {@code parametro_sistema}
     */
    public abstract ParametroSistemaDAO getParametroSistemaDAO();

    /**
     * @return DAO da tabela {@code auditoria}
     */
    public abstract AuditoriaDAO getAuditoriaDAO();
}
