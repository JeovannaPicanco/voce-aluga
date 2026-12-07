package br.cefet.vocealuga.model.data.factory;

import br.cefet.vocealuga.model.data.dao.Transacao;
import br.cefet.vocealuga.model.data.dao.admin.AuditoriaDAO;
import br.cefet.vocealuga.model.data.dao.admin.FilialDAO;
import br.cefet.vocealuga.model.data.dao.admin.FilialGrupoCotaDAO;
import br.cefet.vocealuga.model.data.dao.admin.FuncionarioDAO;
import br.cefet.vocealuga.model.data.dao.admin.ParametroSistemaDAO;
import br.cefet.vocealuga.model.data.dao.customer.CartaoCreditoDAO;
import br.cefet.vocealuga.model.data.dao.customer.ClienteDAO;
import br.cefet.vocealuga.model.data.dao.customer.HabilitacaoDAO;
import br.cefet.vocealuga.model.data.dao.customer.ListaNegraDAO;
import br.cefet.vocealuga.model.data.dao.customer.OcorrenciaClienteDAO;
import br.cefet.vocealuga.model.data.dao.customer.SeguroMotoristaDAO;
import br.cefet.vocealuga.model.data.dao.finance.ClienteFidelidadeDAO;
import br.cefet.vocealuga.model.data.dao.finance.MovimentoPontosDAO;
import br.cefet.vocealuga.model.data.dao.finance.NotaFiscalDAO;
import br.cefet.vocealuga.model.data.dao.finance.NotaFiscalItemDAO;
import br.cefet.vocealuga.model.data.dao.finance.OperadoraCartaoDAO;
import br.cefet.vocealuga.model.data.dao.finance.PagamentoDAO;
import br.cefet.vocealuga.model.data.dao.finance.PreAutorizacaoCreditoDAO;
import br.cefet.vocealuga.model.data.dao.finance.ProgramaFidelidadeDAO;
import br.cefet.vocealuga.model.data.dao.fleet.AtendimentoSolicitacaoCarroDAO;
import br.cefet.vocealuga.model.data.dao.fleet.CarroDAO;
import br.cefet.vocealuga.model.data.dao.fleet.CompraCarroDAO;
import br.cefet.vocealuga.model.data.dao.fleet.EstacaoServicoDAO;
import br.cefet.vocealuga.model.data.dao.fleet.EstacaoServicoFilialDAO;
import br.cefet.vocealuga.model.data.dao.fleet.GrupoCarroDAO;
import br.cefet.vocealuga.model.data.dao.fleet.LocacaoCarroConcorrenteDAO;
import br.cefet.vocealuga.model.data.dao.fleet.LocadoraExternaDAO;
import br.cefet.vocealuga.model.data.dao.fleet.ManutencaoDAO;
import br.cefet.vocealuga.model.data.dao.fleet.ModeloCarroDAO;
import br.cefet.vocealuga.model.data.dao.fleet.SolicitacaoCarroDAO;
import br.cefet.vocealuga.model.data.dao.fleet.TransferenciaCarroDAO;
import br.cefet.vocealuga.model.data.dao.fleet.VendaCarroDAO;
import br.cefet.vocealuga.model.data.dao.rental.AlocacaoReservaDAO;
import br.cefet.vocealuga.model.data.dao.rental.AssinaturaAutorizacaoLocacaoDAO;
import br.cefet.vocealuga.model.data.dao.rental.ContratoDAO;
import br.cefet.vocealuga.model.data.dao.rental.LocacaoDAO;
import br.cefet.vocealuga.model.data.dao.rental.ReservaDAO;
import br.cefet.vocealuga.model.data.dao.rental.SolicitacaoExtensaoLocacaoDAO;
import br.cefet.vocealuga.model.data.dao.rental.VistoriaCarroDAO;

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
     * Obtém controle de transação compartilhado pelos DAOs desta fábrica.
     *
     * @return controle de transação compartilhado pelos DAOs desta fábrica
     */
    public abstract Transacao getTransacao();

    /**
     * Obtém DAO de comunicação com a operadora de cartão de crédito.
     *
     * @return DAO de comunicação com a operadora de cartão de crédito
     */
    public abstract OperadoraCartaoDAO getOperadoraCartaoDAO();

    /**
     * Obtém DAO da tabela {@code filial}.
     *
     * @return DAO da tabela {@code filial}
     */
    public abstract FilialDAO getFilialDAO();

    /**
     * Obtém DAO da tabela {@code funcionario}.
     *
     * @return DAO da tabela {@code funcionario}
     */
    public abstract FuncionarioDAO getFuncionarioDAO();

    /**
     * Obtém DAO da tabela {@code grupo_carro}.
     *
     * @return DAO da tabela {@code grupo_carro}
     */
    public abstract GrupoCarroDAO getGrupoCarroDAO();

    /**
     * Obtém DAO da tabela {@code modelo_carro}.
     *
     * @return DAO da tabela {@code modelo_carro}
     */
    public abstract ModeloCarroDAO getModeloCarroDAO();

    /**
     * Obtém DAO da tabela {@code filial_grupo_cota}.
     *
     * @return DAO da tabela {@code filial_grupo_cota}
     */
    public abstract FilialGrupoCotaDAO getFilialGrupoCotaDAO();

    /**
     * Obtém DAO da tabela {@code locadora_externa}.
     *
     * @return DAO da tabela {@code locadora_externa}
     */
    public abstract LocadoraExternaDAO getLocadoraExternaDAO();

    /**
     * Obtém DAO da tabela {@code carro}.
     *
     * @return DAO da tabela {@code carro}
     */
    public abstract CarroDAO getCarroDAO();

    /**
     * Obtém DAO da tabela {@code cliente}.
     *
     * @return DAO da tabela {@code cliente}
     */
    public abstract ClienteDAO getClienteDAO();

    /**
     * Obtém DAO da tabela {@code habilitacao}.
     *
     * @return DAO da tabela {@code habilitacao}
     */
    public abstract HabilitacaoDAO getHabilitacaoDAO();

    /**
     * Obtém DAO da tabela {@code cartao_credito}.
     *
     * @return DAO da tabela {@code cartao_credito}
     */
    public abstract CartaoCreditoDAO getCartaoCreditoDAO();

    /**
     * Obtém DAO da tabela {@code seguro_motorista}.
     *
     * @return DAO da tabela {@code seguro_motorista}
     */
    public abstract SeguroMotoristaDAO getSeguroMotoristaDAO();

    /**
     * Obtém DAO da tabela {@code lista_negra}.
     *
     * @return DAO da tabela {@code lista_negra}
     */
    public abstract ListaNegraDAO getListaNegraDAO();

    /**
     * Obtém DAO da tabela {@code reserva}.
     *
     * @return DAO da tabela {@code reserva}
     */
    public abstract ReservaDAO getReservaDAO();

    /**
     * Obtém DAO da tabela {@code alocacao_reserva}.
     *
     * @return DAO da tabela {@code alocacao_reserva}
     */
    public abstract AlocacaoReservaDAO getAlocacaoReservaDAO();

    /**
     * Obtém DAO da tabela {@code locacao}.
     *
     * @return DAO da tabela {@code locacao}
     */
    public abstract LocacaoDAO getLocacaoDAO();

    /**
     * Obtém DAO da tabela {@code contrato}.
     *
     * @return DAO da tabela {@code contrato}
     */
    public abstract ContratoDAO getContratoDAO();

    /**
     * Obtém DAO da tabela {@code assinatura_autorizacao_locacao}.
     *
     * @return DAO da tabela {@code assinatura_autorizacao_locacao}
     */
    public abstract AssinaturaAutorizacaoLocacaoDAO getAssinaturaAutorizacaoLocacaoDAO();

    /**
     * Obtém DAO da tabela {@code pre_autorizacao_credito}.
     *
     * @return DAO da tabela {@code pre_autorizacao_credito}
     */
    public abstract PreAutorizacaoCreditoDAO getPreAutorizacaoCreditoDAO();

    /**
     * Obtém DAO da tabela {@code solicitacao_extensao_locacao}.
     *
     * @return DAO da tabela {@code solicitacao_extensao_locacao}
     */
    public abstract SolicitacaoExtensaoLocacaoDAO getSolicitacaoExtensaoLocacaoDAO();

    /**
     * Obtém DAO da tabela {@code ocorrencia_cliente}.
     *
     * @return DAO da tabela {@code ocorrencia_cliente}
     */
    public abstract OcorrenciaClienteDAO getOcorrenciaClienteDAO();

    /**
     * Obtém DAO da tabela {@code estacao_servico}.
     *
     * @return DAO da tabela {@code estacao_servico}
     */
    public abstract EstacaoServicoDAO getEstacaoServicoDAO();

    /**
     * Obtém DAO da tabela {@code estacao_servico_filial}.
     *
     * @return DAO da tabela {@code estacao_servico_filial}
     */
    public abstract EstacaoServicoFilialDAO getEstacaoServicoFilialDAO();

    /**
     * Obtém DAO da tabela {@code manutencao}.
     *
     * @return DAO da tabela {@code manutencao}
     */
    public abstract ManutencaoDAO getManutencaoDAO();

    /**
     * Obtém DAO da tabela {@code solicitacao_carro}.
     *
     * @return DAO da tabela {@code solicitacao_carro}
     */
    public abstract SolicitacaoCarroDAO getSolicitacaoCarroDAO();

    /**
     * Obtém DAO da tabela {@code transferencia_carro}.
     *
     * @return DAO da tabela {@code transferencia_carro}
     */
    public abstract TransferenciaCarroDAO getTransferenciaCarroDAO();

    /**
     * Obtém DAO da tabela {@code atendimento_solicitacao_carro}.
     *
     * @return DAO da tabela {@code atendimento_solicitacao_carro}
     */
    public abstract AtendimentoSolicitacaoCarroDAO getAtendimentoSolicitacaoCarroDAO();

    /**
     * Obtém DAO da tabela {@code compra_carro}.
     *
     * @return DAO da tabela {@code compra_carro}
     */
    public abstract CompraCarroDAO getCompraCarroDAO();

    /**
     * Obtém DAO da tabela {@code venda_carro}.
     *
     * @return DAO da tabela {@code venda_carro}
     */
    public abstract VendaCarroDAO getVendaCarroDAO();

    /**
     * Obtém DAO da tabela {@code locacao_carro_concorrente}.
     *
     * @return DAO da tabela {@code locacao_carro_concorrente}
     */
    public abstract LocacaoCarroConcorrenteDAO getLocacaoCarroConcorrenteDAO();

    /**
     * Obtém DAO da tabela {@code vistoria_carro}.
     *
     * @return DAO da tabela {@code vistoria_carro}
     */
    public abstract VistoriaCarroDAO getVistoriaCarroDAO();

    /**
     * Obtém DAO da tabela {@code programa_fidelidade}.
     *
     * @return DAO da tabela {@code programa_fidelidade}
     */
    public abstract ProgramaFidelidadeDAO getProgramaFidelidadeDAO();

    /**
     * Obtém DAO da tabela {@code cliente_fidelidade}.
     *
     * @return DAO da tabela {@code cliente_fidelidade}
     */
    public abstract ClienteFidelidadeDAO getClienteFidelidadeDAO();

    /**
     * Obtém DAO da tabela {@code movimento_pontos}.
     *
     * @return DAO da tabela {@code movimento_pontos}
     */
    public abstract MovimentoPontosDAO getMovimentoPontosDAO();

    /**
     * Obtém DAO da tabela {@code nota_fiscal}.
     *
     * @return DAO da tabela {@code nota_fiscal}
     */
    public abstract NotaFiscalDAO getNotaFiscalDAO();

    /**
     * Obtém DAO da tabela {@code nota_fiscal_item}.
     *
     * @return DAO da tabela {@code nota_fiscal_item}
     */
    public abstract NotaFiscalItemDAO getNotaFiscalItemDAO();

    /**
     * Obtém DAO da tabela {@code pagamento}.
     *
     * @return DAO da tabela {@code pagamento}
     */
    public abstract PagamentoDAO getPagamentoDAO();

    /**
     * Obtém DAO da tabela {@code parametro_sistema}.
     *
     * @return DAO da tabela {@code parametro_sistema}
     */
    public abstract ParametroSistemaDAO getParametroSistemaDAO();

    /**
     * Obtém DAO da tabela {@code auditoria}.
     *
     * @return DAO da tabela {@code auditoria}
     */
    public abstract AuditoriaDAO getAuditoriaDAO();
}
