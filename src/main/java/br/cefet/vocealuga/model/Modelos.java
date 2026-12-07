package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.data.factory.DAOFactory;
import br.cefet.vocealuga.model.shared.Sessao;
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
        this.autenticacao = new AutenticacaoModel(daos, relogio, this.sessao);
        this.calculoTarifa = new CalculoTarifaModel(daos, relogio, this.sessao);
        this.cliente = new ClienteModel(daos, relogio, this.sessao);
        this.reserva = new ReservaModel(daos, relogio, this.sessao);
        this.alocacao = new AlocacaoModel(daos, relogio, this.sessao);
        this.locacao = new LocacaoModel(daos, relogio, this.sessao, this.calculoTarifa);
        this.entrega = new EntregaModel(daos, relogio, this.sessao, this.calculoTarifa);
        this.naoComparecimento = new NaoComparecimentoModel(daos, relogio, this.sessao, this.calculoTarifa);
        this.devolucao = new DevolucaoModel(daos, relogio, this.sessao, this.calculoTarifa);
        this.atrasoExtensao = new AtrasoExtensaoModel(daos, relogio, this.sessao);
        this.manutencao = new ManutencaoModel(daos, relogio, this.sessao);
        this.frota = new FrotaModel(daos, relogio, this.sessao);
        this.fidelidade = new FidelidadeModel(daos, relogio, this.sessao, this.calculoTarifa);
        this.pagamento = new PagamentoModel(daos, relogio, this.sessao, this.fidelidade);
        this.cadastros = new CadastrosModel(daos, relogio, this.sessao);
    }

    /**
     * Obtém o valor de {@link #sessao}.
     *
     * @return sessão do usuário autenticado
     */
    public Sessao getSessao() {
        return this.sessao;
    }

    /**
     * Obtém o valor de {@link #autenticacao}.
     *
     * @return controle de acesso
     */
    public AutenticacaoModel getAutenticacao() {
        return this.autenticacao;
    }

    /**
     * Obtém o valor de {@link #calculoTarifa}.
     *
     * @return cálculos de tarifa
     */
    public CalculoTarifaModel getCalculoTarifa() {
        return this.calculoTarifa;
    }

    /**
     * Obtém o valor de {@link #cliente}.
     *
     * @return clientes, histórico e lista negra
     */
    public ClienteModel getCliente() {
        return this.cliente;
    }

    /**
     * Obtém o valor de {@link #reserva}.
     *
     * @return reservas
     */
    public ReservaModel getReserva() {
        return this.reserva;
    }

    /**
     * Obtém o valor de {@link #alocacao}.
     *
     * @return alocação de carros para reservas
     */
    public AlocacaoModel getAlocacao() {
        return this.alocacao;
    }

    /**
     * Obtém o valor de {@link #locacao}.
     *
     * @return locações imediatas
     */
    public LocacaoModel getLocacao() {
        return this.locacao;
    }

    /**
     * Obtém o valor de {@link #entrega}.
     *
     * @return entrega do carro ao cliente
     */
    public EntregaModel getEntrega() {
        return this.entrega;
    }

    /**
     * Obtém o valor de {@link #naoComparecimento}.
     *
     * @return não comparecimento na retirada
     */
    public NaoComparecimentoModel getNaoComparecimento() {
        return this.naoComparecimento;
    }

    /**
     * Obtém o valor de {@link #devolucao}.
     *
     * @return devolução do carro
     */
    public DevolucaoModel getDevolucao() {
        return this.devolucao;
    }

    /**
     * Obtém o valor de {@link #atrasoExtensao}.
     *
     * @return atrasos e extensões de locação
     */
    public AtrasoExtensaoModel getAtrasoExtensao() {
        return this.atrasoExtensao;
    }

    /**
     * Obtém o valor de {@link #manutencao}.
     *
     * @return manutenção da frota
     */
    public ManutencaoModel getManutencao() {
        return this.manutencao;
    }

    /**
     * Obtém o valor de {@link #frota}.
     *
     * @return movimentação e controle da frota
     */
    public FrotaModel getFrota() {
        return this.frota;
    }

    /**
     * Obtém o valor de {@link #fidelidade}.
     *
     * @return programa de fidelidade
     */
    public FidelidadeModel getFidelidade() {
        return this.fidelidade;
    }

    /**
     * Obtém o valor de {@link #pagamento}.
     *
     * @return pagamentos e notas fiscais
     */
    public PagamentoModel getPagamento() {
        return this.pagamento;
    }

    /**
     * Obtém o valor de {@link #cadastros}.
     *
     * @return cadastros de apoio
     */
    public CadastrosModel getCadastros() {
        return this.cadastros;
    }
}
