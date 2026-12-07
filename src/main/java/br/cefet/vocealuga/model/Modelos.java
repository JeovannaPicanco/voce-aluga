package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.factory.DAOFactory;
import java.time.Clock;

/**
 * Conjunto dos Models da aplicação.
 * <p>
 * É criado uma única vez na inicialização, de modo que todas as visões observem
 * as mesmas instâncias e sejam notificadas das mesmas mudanças.
 */
public class Modelos {

    /** Sessão do usuário autenticado, compartilhada pelos Models. */
    private final Sessao sessao = new Sessao();
    /** Model de controle de acesso. */
    private final AutenticacaoModel autenticacao;
    /** Model de cálculo de tarifas. */
    private final CalculoTarifaModel calculoTarifa;
    /** Model de clientes. */
    private final ClienteModel cliente;
    /** Model de reservas. */
    private final ReservaModel reserva;
    /** Model de alocação de carros. */
    private final AlocacaoModel alocacao;
    /** Model de locação imediata. */
    private final LocacaoModel locacao;
    /** Model de entrega do carro. */
    private final EntregaModel entrega;
    /** Model de não comparecimento. */
    private final NaoComparecimentoModel naoComparecimento;
    /** Model de devolução do carro. */
    private final DevolucaoModel devolucao;
    /** Model de atrasos e extensões. */
    private final AtrasoExtensaoModel atrasoExtensao;
    /** Model de manutenção. */
    private final ManutencaoModel manutencao;
    /** Model de frota. */
    private final FrotaModel frota;
    /** Model de fidelidade. */
    private final FidelidadeModel fidelidade;
    /** Model de pagamentos. */
    private final PagamentoModel pagamento;
    /** Model de cadastros de apoio. */
    private final CadastrosModel cadastros;

    /**
     * Cria todos os Models compartilhando a mesma fábrica de DAOs, relógio e sessão.
     *
     * @param daos    fábrica de DAOs
     * @param relogio relógio de referência
     */
    public Modelos(DAOFactory daos, Clock relogio) {
        autenticacao = new AutenticacaoModel(daos, relogio, sessao);
        calculoTarifa = new CalculoTarifaModel(daos, relogio, sessao);
        cliente = new ClienteModel(daos, relogio, sessao);
        reserva = new ReservaModel(daos, relogio, sessao);
        alocacao = new AlocacaoModel(daos, relogio, sessao);
        locacao = new LocacaoModel(daos, relogio, sessao, calculoTarifa);
        entrega = new EntregaModel(daos, relogio, sessao, calculoTarifa);
        naoComparecimento = new NaoComparecimentoModel(daos, relogio, sessao, calculoTarifa);
        devolucao = new DevolucaoModel(daos, relogio, sessao, calculoTarifa);
        atrasoExtensao = new AtrasoExtensaoModel(daos, relogio, sessao);
        manutencao = new ManutencaoModel(daos, relogio, sessao);
        frota = new FrotaModel(daos, relogio, sessao);
        fidelidade = new FidelidadeModel(daos, relogio, sessao, calculoTarifa);
        pagamento = new PagamentoModel(daos, relogio, sessao, fidelidade);
        cadastros = new CadastrosModel(daos, relogio, sessao);
    }

    /** @return sessão do usuário autenticado */
    public Sessao getSessao() {
        return sessao;
    }

    /** @return controle de acesso */
    public AutenticacaoModel getAutenticacao() {
        return autenticacao;
    }

    /** @return cálculos de tarifa */
    public CalculoTarifaModel getCalculoTarifa() {
        return calculoTarifa;
    }

    /** @return clientes, histórico e lista negra */
    public ClienteModel getCliente() {
        return cliente;
    }

    /** @return reservas */
    public ReservaModel getReserva() {
        return reserva;
    }

    /** @return alocação de carros para reservas */
    public AlocacaoModel getAlocacao() {
        return alocacao;
    }

    /** @return locações imediatas */
    public LocacaoModel getLocacao() {
        return locacao;
    }

    /** @return entrega do carro ao cliente */
    public EntregaModel getEntrega() {
        return entrega;
    }

    /** @return não comparecimento na retirada */
    public NaoComparecimentoModel getNaoComparecimento() {
        return naoComparecimento;
    }

    /** @return devolução do carro */
    public DevolucaoModel getDevolucao() {
        return devolucao;
    }

    /** @return atrasos e extensões de locação */
    public AtrasoExtensaoModel getAtrasoExtensao() {
        return atrasoExtensao;
    }

    /** @return manutenção da frota */
    public ManutencaoModel getManutencao() {
        return manutencao;
    }

    /** @return movimentação e controle da frota */
    public FrotaModel getFrota() {
        return frota;
    }

    /** @return programa de fidelidade */
    public FidelidadeModel getFidelidade() {
        return fidelidade;
    }

    /** @return pagamentos e notas fiscais */
    public PagamentoModel getPagamento() {
        return pagamento;
    }

    /** @return cadastros de apoio */
    public CadastrosModel getCadastros() {
        return cadastros;
    }
}
