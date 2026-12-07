package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.entity.Carro;
import br.cefet.vocealuga.model.entity.CartaoCredito;
import br.cefet.vocealuga.model.entity.Cliente;
import br.cefet.vocealuga.model.entity.Contrato;
import br.cefet.vocealuga.model.entity.Filial;
import br.cefet.vocealuga.model.entity.GrupoCarro;
import br.cefet.vocealuga.model.entity.Habilitacao;
import br.cefet.vocealuga.model.entity.Locacao;
import br.cefet.vocealuga.model.entity.ModeloCarro;
import br.cefet.vocealuga.model.entity.enums.StatusContrato;
import br.cefet.vocealuga.model.entity.enums.StatusLocacao;
import br.cefet.vocealuga.model.factory.DAOFactory;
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
 * Implementa o diagrama de atividades 04 (Aluguel Imediato sem Reserva) e os
 * requisitos RF02, RF30 e RF31, aplicando as regras RN02, RN15, RN16 e RN17.
 * A locação registrada fica programada e segue para a entrega do carro.
 */
public class LocacaoModel extends ModeloBase {

    /** Cálculos de tarifa usados na estimativa do contrato. */
    private final CalculoTarifaModel calculoTarifa;

    /**
     * @param daos          fábrica de DAOs
     * @param relogio       relógio de referência
     * @param sessao        sessão do usuário autenticado
     * @param calculoTarifa cálculos de tarifa
     */
    public LocacaoModel(DAOFactory daos, Clock relogio, Sessao sessao, CalculoTarifaModel calculoTarifa) {
        super(daos, relogio, sessao);
        this.calculoTarifa = calculoTarifa;
    }

    /**
     * @return clientes cadastrados
     */
    public List<Cliente> listarClientes() {
        return daos.getClienteDAO().listarTodos();
    }

    /**
     * @return filiais em operação
     */
    public List<Filial> listarFiliais() {
        return daos.getFilialDAO().listarTodos().stream()
                .filter(filial -> !Boolean.FALSE.equals(filial.getAtiva()))
                .toList();
    }

    /**
     * @return grupos de carro na ordem de upgrade
     */
    public List<GrupoCarro> listarGrupos() {
        return daos.getGrupoCarroDAO().listarPorOrdemUpgrade();
    }

    /**
     * @param clienteId cliente
     * @return cartões do cliente, candidatos a cartão garantidor
     */
    public List<CartaoCredito> listarCartoes(Long clienteId) {
        return clienteId == null ? List.of() : daos.getCartaoCreditoDAO().listarPorCliente(clienteId);
    }

    /**
     * @return filial do agente autenticado, usada como filial de retirada
     */
    public Long filialDaSessao() {
        return sessao.getFilialId();
    }

    /**
     * Simula a disponibilidade para um aluguel imediato: carros do grupo presentes
     * na filial e livres de agora até a devolução prevista, já sem os que têm
     * reserva alocada ou manutenção antes ou na data de devolução (RF30).
     *
     * @param filialId          filial da retirada; nula usa a filial do agente
     * @param grupoCarroId      grupo requisitado
     * @param devolucaoPrevista devolução prevista
     * @return carros livres, do de menor quilometragem para o de maior (RN02)
     */
    public List<CarroDisponivel> simularDisponibilidade(Long filialId, Long grupoCarroId, LocalDateTime devolucaoPrevista) {
        Long filial = exigir(filialId != null ? filialId : sessao.getFilialId(), "a filial de retirada");
        exigir(grupoCarroId, "o grupo de carro");
        LocalDateTime retirada = agora();
        validarPeriodo(retirada, exigir(devolucaoPrevista, "a devolução prevista"));
        return daos.getCarroDAO().listarLivres(filial, grupoCarroId, retirada, devolucaoPrevista).stream()
                .sorted(Comparator.comparing(Carro::getQuilometragemAtual))
                .map(carro -> new CarroDisponivel(carro, nomeModelo(carro)))
                .toList();
    }

    /**
     * Registra uma locação imediata, sem reserva (RF02, diagrama 04).
     * <p>
     * Verifica o cadastro do cliente, a lista negra (RN15), se ele já está de posse
     * de outro carro (RN16), o período e os requisitos do motorista principal (RN17).
     * Escolhe o carro livre do grupo com menor quilometragem (RF30, RN02) e grava a
     * locação programada com o contrato pendente, cujo valor estimado servirá para a
     * pré-autorização na entrega.
     *
     * @param dados dados informados pelo agente
     * @return locação registrada, pronta para a entrega do carro
     */
    public Locacao registrarLocacaoImediata(DadosLocacaoImediata dados) {
        exigir(dados, "os dados da locação");
        LocalDateTime retirada = agora();
        Cliente cliente = verificarCadastro(exigir(dados.clienteId(), "o cliente"));
        Filial filialRetirada = buscarFilial(exigir(
                dados.filialRetiradaId() != null ? dados.filialRetiradaId() : sessao.getFilialId(), "a filial de retirada"));
        Filial filialDevolucao = dados.filialDevolucaoId() == null ? filialRetirada : buscarFilial(dados.filialDevolucaoId());
        GrupoCarro grupo = daos.getGrupoCarroDAO().buscarPorId(exigir(dados.grupoCarroId(), "o grupo de carro"))
                .orElseThrow(() -> new RegraNegocioException("Grupo de carro não encontrado."));
        LocalDateTime devolucao = exigir(dados.devolucaoPrevista(), "a devolução prevista");
        CartaoCredito cartao = daos.getCartaoCreditoDAO().buscarPorId(exigir(dados.cartaoGarantidorId(), "o cartão garantidor"))
                .orElseThrow(() -> new RegraNegocioException("Cartão garantidor não encontrado."));

        verificarListaNegra(cliente);
        verificarPosseDeOutroCarro(cliente, retirada, devolucao);
        validarPeriodo(retirada, devolucao);
        verificarRequisitosMotorista(cliente, retirada.toLocalDate());
        if (!Objects.equals(cartao.getClienteId(), cliente.getId())) {
            throw new RegraNegocioException("O cartão garantidor deve pertencer ao cliente da locação.");
        }

        List<Carro> livres = daos.getCarroDAO().listarLivres(filialRetirada.getId(), grupo.getId(), retirada, devolucao);
        if (livres.isEmpty()) {
            throw new RegraNegocioException("Indisponibilidade para aluguel imediato: não há carro livre do grupo "
                    + grupo.getCodigo() + " na filial para o período informado.");
        }
        Carro carro = selecionarCarro(livres);

        Locacao locacao = new Locacao();
        locacao.setCarroId(carro.getId());
        locacao.setFilialRetiradaId(filialRetirada.getId());
        locacao.setFilialDevolucaoPrevistaId(filialDevolucao.getId());
        locacao.setRetiradaPrevista(retirada);
        locacao.setDevolucaoPrevista(devolucao);
        locacao.setStatus(StatusLocacao.PROGRAMADA);

        Contrato contrato = new Contrato();
        contrato.setClientePrincipalId(cliente.getId());
        contrato.setCartaoGarantiaId(cartao.getId());
        contrato.setValorEstimado(calculoTarifa.estimarValorLocacao(grupo, retirada, devolucao));
        contrato.setStatus(StatusContrato.PENDENTE);

        emTransacao(() -> {
            daos.getLocacaoDAO().inserir(locacao);
            contrato.setLocacaoId(locacao.getId());
            daos.getContratoDAO().inserir(contrato);
            auditar("LOCACAO_IMEDIATA", "locacao", locacao.getId(),
                    "Cliente " + cliente.getId() + ", carro " + carro.getId() + ", valor estimado " + contrato.getValorEstimado());
        });
        notificarObservadores();
        return locacao;
    }

    /**
     * @param locacaoId locação
     * @return valor estimado no contrato da locação, ou nulo se ainda não há contrato
     */
    public BigDecimal valorEstimado(Long locacaoId) {
        return daos.getContratoDAO().buscarPorLocacao(locacaoId).map(Contrato::getValorEstimado).orElse(null);
    }

    /**
     * Escolhe o carro da locação: havendo mais de um livre, o de menor
     * quilometragem (RN02); havendo um só, o único.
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
     * @param clienteId cliente informado
     * @return cliente cadastrado
     */
    private Cliente verificarCadastro(Long clienteId) {
        return daos.getClienteDAO().buscarPorId(clienteId)
                .orElseThrow(() -> new RegraNegocioException("Cliente não cadastrado. Faça o cadastro antes do aluguel."));
    }

    /**
     * Recusa o aluguel a cliente com inclusão ativa na lista negra (RN15).
     *
     * @param cliente cliente
     */
    private void verificarListaNegra(Cliente cliente) {
        if (daos.getListaNegraDAO().buscarAtivaPorCliente(cliente.getId()).isPresent()) {
            throw new RegraNegocioException("Aluguel imediato não permitido: o cliente " + cliente.getNome()
                    + " está na lista negra (RN15).");
        }
    }

    /**
     * Recusa o aluguel a cliente que já está com um carro ou tem locação no período (RN16).
     *
     * @param cliente   cliente
     * @param retirada  início do período
     * @param devolucao fim do período
     */
    private void verificarPosseDeOutroCarro(Cliente cliente, LocalDateTime retirada, LocalDateTime devolucao) {
        boolean comCarro = daos.getLocacaoDAO().listarPorCliente(cliente.getId()).stream()
                .anyMatch(l -> l.getStatus() == StatusLocacao.EM_ANDAMENTO);
        if (comCarro || daos.getLocacaoDAO().existeLocacaoDoClienteNoPeriodo(cliente.getId(), retirada, devolucao)) {
            throw new RegraNegocioException("Aluguel imediato não permitido: o cliente " + cliente.getNome()
                    + " já está de posse de outro carro ou tem locação no período (RN16).");
        }
    }

    /**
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
     * idade superior ao mínimo e tempo mínimo de habilitação (RN17).
     *
     * @param cliente motorista principal
     * @param data    data da retirada
     */
    private void verificarRequisitosMotorista(Cliente cliente, LocalDate data) {
        int idadeMinima = parametros.inteiro(Parametros.IDADE_MINIMA_MOTORISTA);
        int anosHabilitacao = parametros.inteiro(Parametros.TEMPO_MINIMO_HABILITACAO_ANOS);
        List<String> pendencias = new ArrayList<>();
        List<Habilitacao> validas = daos.getHabilitacaoDAO().listarPorCliente(cliente.getId()).stream()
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
     * @param filialId filial
     * @return filial cadastrada e ativa
     */
    private Filial buscarFilial(Long filialId) {
        Filial filial = daos.getFilialDAO().buscarPorId(filialId)
                .orElseThrow(() -> new RegraNegocioException("Filial não encontrada."));
        if (Boolean.FALSE.equals(filial.getAtiva())) {
            throw new RegraNegocioException("A filial " + filial.getNome() + " não está em operação.");
        }
        return filial;
    }

    /**
     * @param carro carro
     * @return nome do modelo do carro
     */
    private String nomeModelo(Carro carro) {
        return daos.getModeloCarroDAO().buscarPorId(carro.getModeloCarroId()).map(ModeloCarro::getNome).orElse("");
    }
}
