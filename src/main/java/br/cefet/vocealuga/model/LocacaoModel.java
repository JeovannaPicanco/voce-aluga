package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.data.factory.DAOFactory;
import br.cefet.vocealuga.model.dto.admin.Filial;
import br.cefet.vocealuga.model.dto.customer.CartaoCredito;
import br.cefet.vocealuga.model.dto.customer.Cliente;
import br.cefet.vocealuga.model.dto.customer.Habilitacao;
import br.cefet.vocealuga.model.dto.enums.StatusContrato;
import br.cefet.vocealuga.model.dto.enums.StatusLocacao;
import br.cefet.vocealuga.model.dto.fleet.Carro;
import br.cefet.vocealuga.model.dto.fleet.GrupoCarro;
import br.cefet.vocealuga.model.dto.fleet.ModeloCarro;
import br.cefet.vocealuga.model.dto.operation.CarroDisponivel;
import br.cefet.vocealuga.model.dto.operation.DadosLocacaoImediata;
import br.cefet.vocealuga.model.dto.rental.Contrato;
import br.cefet.vocealuga.model.dto.rental.Locacao;
import br.cefet.vocealuga.model.shared.Parametros;
import br.cefet.vocealuga.model.shared.RegraNegocioException;
import br.cefet.vocealuga.model.shared.Sessao;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Locação imediata, sem reserva prévia.
 * <p>
 * A locação registrada fica programada e segue para a entrega do carro.
 */
public class LocacaoModel extends ModeloBase {

    /** Cálculos de tarifa usados na estimativa do contrato. */
    private final CalculoTarifaModel calculoTarifa;

    /**
     * Cria o Model com a fábrica de DAOs, o relógio, a sessão e os cálculos de tarifa informados.
     *
     * @param daos          fábrica de DAOs
     * @param relogio       relógio de referência
     * @param sessao        sessão do usuário autenticado
     * @param calculoTarifa {@link #calculoTarifa}
     */
    public LocacaoModel(DAOFactory daos, Clock relogio, Sessao sessao, CalculoTarifaModel calculoTarifa) {
        super(daos, relogio, sessao);
        this.calculoTarifa = calculoTarifa;
    }

    /**
     * Lista clientes cadastrados.
     *
     * @return clientes cadastrados
     */
    public List<Cliente> listarClientes() {
        return this.daos.getClienteDAO().listarTodos();
    }

    /**
     * Lista filiais em operação.
     *
     * @return filiais em operação
     */
    public List<Filial> listarFiliais() {
        return this.daos.getFilialDAO().listarTodos().stream()
                .filter(filial -> !Boolean.FALSE.equals(filial.getAtiva()))
                .toList();
    }

    /**
     * Lista grupos de carro na ordem de upgrade.
     *
     * @return grupos de carro na ordem de upgrade
     */
    public List<GrupoCarro> listarGrupos() {
        return this.daos.getGrupoCarroDAO().listarPorOrdemUpgrade();
    }

    /**
     * Lista cartões do cliente, candidatos a cartão garantidor.
     *
     * @param clienteId cliente
     * @return cartões do cliente, candidatos a cartão garantidor
     */
    public List<CartaoCredito> listarCartoes(Long clienteId) {
        return clienteId == null ? List.of() : this.daos.getCartaoCreditoDAO().listarPorCliente(clienteId);
    }

    /**
     * Obtém filial do agente autenticado, usada como filial de retirada.
     *
     * @return filial do agente autenticado, usada como filial de retirada
     */
    public Long filialDaSessao() {
        return this.sessao.getFilialId();
    }

    /**
     * Simula a disponibilidade para um aluguel imediato: carros do grupo presentes
     * na filial e livres de agora até a devolução prevista, já sem os que têm
     * reserva alocada ou manutenção antes ou na data de devolução.
     *
     * @param filialId          filial da retirada; nula usa a filial do agente
     * @param grupoCarroId      grupo requisitado
     * @param devolucaoPrevista devolução prevista
     * @return carros livres, do de menor quilometragem para o de maior
     */
    public List<CarroDisponivel> simularDisponibilidade(Long filialId, Long grupoCarroId, LocalDateTime devolucaoPrevista) {
        Long filial = exigir(filialId != null ? filialId : this.sessao.getFilialId(), "a filial de retirada");
        exigir(grupoCarroId, "o grupo de carro");
        LocalDateTime retirada = this.agora();
        this.validarPeriodo(retirada, exigir(devolucaoPrevista, "a devolução prevista"));
        return this.daos.getCarroDAO().listarLivres(filial, grupoCarroId, retirada, devolucaoPrevista).stream()
                .sorted(Comparator.comparing(Carro::getQuilometragemAtual))
                .map(carro -> new CarroDisponivel(carro, this.nomeModelo(carro)))
                .toList();
    }

    /**
     * Registra uma locação imediata, sem reserva.
     * <p>
     * Verifica o cadastro do cliente, a lista negra, se ele já está de posse
     * de outro carro, o período e os requisitos do motorista principal.
     * Escolhe o carro livre do grupo com menor quilometragem e grava a
     * locação programada com o contrato pendente, cujo valor estimado servirá para a
     * pré-autorização na entrega.
     *
     * @param dados dados informados pelo agente
     * @return locação registrada, pronta para a entrega do carro
     */
    public Locacao registrarLocacaoImediata(DadosLocacaoImediata dados) {
        exigir(dados, "os dados da locação");
        LocalDateTime retirada = this.agora();
        Cliente cliente = this.verificarCadastro(exigir(dados.getClienteId(), "o cliente"));
        Filial filialRetirada = this.buscarFilial(exigir(
                dados.getFilialRetiradaId() != null ? dados.getFilialRetiradaId() : this.sessao.getFilialId(), "a filial de retirada"));
        GrupoCarro grupo = this.daos.getGrupoCarroDAO().buscarPorId(exigir(dados.getGrupoCarroId(), "o grupo de carro"))
                .orElseThrow(() -> new RegraNegocioException("Grupo de carro não encontrado."));
        LocalDateTime devolucao = exigir(dados.getDevolucaoPrevista(), "a devolução prevista");
        CartaoCredito cartao = this.daos.getCartaoCreditoDAO().buscarPorId(exigir(dados.getCartaoGarantidorId(), "o cartão garantidor"))
                .orElseThrow(() -> new RegraNegocioException("Cartão garantidor não encontrado."));

        this.verificarListaNegra(cliente);
        this.verificarPosseDeOutroCarro(cliente, retirada, devolucao);
        this.validarPeriodo(retirada, devolucao);
        this.verificarRequisitosMotorista(cliente, retirada.toLocalDate());
        if (!Objects.equals(cartao.getClienteId(), cliente.getId())) {
            throw new RegraNegocioException("O cartão garantidor deve pertencer ao cliente da locação.");
        }

        List<Carro> livres = this.daos.getCarroDAO().listarLivres(filialRetirada.getId(), grupo.getId(), retirada, devolucao);
        if (livres.isEmpty()) {
            throw new RegraNegocioException("Indisponibilidade para aluguel imediato: não há carro livre do grupo "
                    + grupo.getCodigo() + " na filial para o período informado.");
        }
        Carro carro = this.selecionarCarro(livres);

        Locacao locacao = new Locacao();
        locacao.setCarroId(carro.getId());
        locacao.setFilialRetiradaId(filialRetirada.getId());
        locacao.setFilialDevolucaoPrevistaId(filialRetirada.getId());
        locacao.setRetiradaPrevista(retirada);
        locacao.setDevolucaoPrevista(devolucao);
        locacao.setStatus(StatusLocacao.PROGRAMADA);

        Contrato contrato = new Contrato();
        contrato.setClientePrincipalId(cliente.getId());
        contrato.setCartaoGarantiaId(cartao.getId());
        contrato.setValorEstimado(this.calculoTarifa.estimarValorLocacao(grupo, retirada, devolucao));
        contrato.setStatus(StatusContrato.PENDENTE);

        this.emTransacao(() -> {
            this.daos.getLocacaoDAO().inserir(locacao);
            contrato.setLocacaoId(locacao.getId());
            this.daos.getContratoDAO().inserir(contrato);
            this.auditar("LOCACAO_IMEDIATA", "locacao", locacao.getId(),
                    "Cliente " + cliente.getId() + ", carro " + carro.getId() + ", valor estimado " + contrato.getValorEstimado());
        });
        this.notificarObservadores();
        return locacao;
    }

    /**
     * Obtém valor estimado no contrato da locação, ou nulo se ainda não há contrato.
     *
     * @param locacaoId locação
     * @return valor estimado no contrato da locação, ou nulo se ainda não há contrato
     */
    public BigDecimal valorEstimado(Long locacaoId) {
        return this.daos.getContratoDAO().buscarPorLocacao(locacaoId).map(Contrato::getValorEstimado).orElse(null);
    }

    /**
     * Escolhe o carro da locação: havendo mais de um livre, o de menor
     * quilometragem; havendo um só, o único.
     *
     * @param livres carros livres do grupo, não vazio
     * @return carro escolhido
     */
    private Carro selecionarCarro(List<Carro> livres) {
        if (livres.size() > 1) {
            return livres.stream().min(Comparator.comparing(Carro::getQuilometragemAtual)).orElseThrow();
        }
        return livres.get(0);
    }

    /**
     * Obtém cliente cadastrado.
     *
     * @param clienteId cliente informado
     * @return cliente cadastrado
     */
    private Cliente verificarCadastro(Long clienteId) {
        return this.daos.getClienteDAO().buscarPorId(clienteId)
                .orElseThrow(() -> new RegraNegocioException("Cliente não cadastrado. Faça o cadastro antes do aluguel."));
    }

    /**
     * Recusa o aluguel a cliente com inclusão ativa na lista negra.
     *
     * @param cliente cliente
     */
    private void verificarListaNegra(Cliente cliente) {
        if (this.daos.getListaNegraDAO().buscarAtivaPorCliente(cliente.getId()).isPresent()) {
            throw new RegraNegocioException("Aluguel imediato não permitido: o cliente " + cliente.getNome()
                    + " está na lista negra (RN15).");
        }
    }

    /**
     * Recusa o aluguel a cliente que já está com um carro ou tem locação no período.
     *
     * @param cliente   cliente
     * @param retirada  início do período
     * @param devolucao fim do período
     */
    private void verificarPosseDeOutroCarro(Cliente cliente, LocalDateTime retirada, LocalDateTime devolucao) {
        boolean comCarro = this.daos.getLocacaoDAO().listarPorCliente(cliente.getId()).stream()
                .anyMatch(l -> l.getStatus() == StatusLocacao.EM_ANDAMENTO);
        if (comCarro || this.daos.getLocacaoDAO().existeLocacaoDoClienteNoPeriodo(cliente.getId(), retirada, devolucao)) {
            throw new RegraNegocioException("Aluguel imediato não permitido: o cliente " + cliente.getNome()
                    + " já está de posse de outro carro ou tem locação no período (RN16).");
        }
    }

    /**
     * Valida o período informado para a locação.
     *
     * @param retirada  início do período
     * @param devolucao fim do período
     */
    private void validarPeriodo(LocalDateTime retirada, LocalDateTime devolucao) {
        if (!devolucao.isAfter(retirada)) {
            throw new RegraNegocioException("Aluguel imediato não permitido: a devolução prevista deve ser posterior ao momento da retirada.");
        }
    }

    /**
     * Verifica os requisitos do motorista principal: habilitação válida na data,
     * idade superior ao mínimo e tempo mínimo de habilitação.
     *
     * @param cliente motorista principal
     * @param data    data da retirada
     */
    private void verificarRequisitosMotorista(Cliente cliente, LocalDate data) {
        int idadeMinima = this.parametros.inteiro(Parametros.IDADE_MINIMA_MOTORISTA);
        int anosHabilitacao = this.parametros.inteiro(Parametros.TEMPO_MINIMO_HABILITACAO_ANOS);
        List<String> pendencias = new ArrayList<>();
        List<Habilitacao> validas = this.daos.getHabilitacaoDAO().listarPorCliente(cliente.getId()).stream()
                .filter(h -> !h.getDataValidade().isBefore(data))
                .toList();
        if (validas.isEmpty()) {
            pendencias.add("não possui habilitação válida");
        } else if (validas.stream().noneMatch(h -> !h.getDataPrimeiraHabilitacao().plusYears(anosHabilitacao).isAfter(data))) {
            pendencias.add("é habilitado há menos de " + anosHabilitacao + " ano(s)");
        }
        int idade = Period.between(cliente.getDataNascimento(), data).getYears();
        if (idade <= idadeMinima) {
            pendencias.add("tem " + idade + " anos e a idade deve ser superior a " + idadeMinima);
        }
        if (!pendencias.isEmpty()) {
            throw new RegraNegocioException("Aluguel imediato não permitido: o motorista " + cliente.getNome()
                    + " " + String.join("; ", pendencias) + " (RN17).");
        }
    }

    /**
     * Busca filial cadastrada e ativa.
     *
     * @param filialId filial
     * @return filial cadastrada e ativa
     */
    private Filial buscarFilial(Long filialId) {
        Filial filial = this.daos.getFilialDAO().buscarPorId(filialId)
                .orElseThrow(() -> new RegraNegocioException("Filial não encontrada."));
        if (Boolean.FALSE.equals(filial.getAtiva())) {
            throw new RegraNegocioException("A filial " + filial.getNome() + " não está em operação.");
        }
        return filial;
    }

    /**
     * Obtém nome do modelo do carro.
     *
     * @param carro carro
     * @return nome do modelo do carro
     */
    private String nomeModelo(Carro carro) {
        return this.daos.getModeloCarroDAO().buscarPorId(carro.getModeloCarroId()).map(ModeloCarro::getNome).orElse("");
    }
}
