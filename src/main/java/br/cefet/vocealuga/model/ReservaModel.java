package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.data.factory.DAOFactory;
import br.cefet.vocealuga.model.dto.admin.Filial;
import br.cefet.vocealuga.model.dto.customer.Cliente;
import br.cefet.vocealuga.model.dto.enums.OrigemCarro;
import br.cefet.vocealuga.model.dto.enums.StatusAlocacao;
import br.cefet.vocealuga.model.dto.enums.StatusCarro;
import br.cefet.vocealuga.model.dto.enums.StatusContrato;
import br.cefet.vocealuga.model.dto.enums.StatusLocacao;
import br.cefet.vocealuga.model.dto.enums.StatusPreAutorizacao;
import br.cefet.vocealuga.model.dto.enums.StatusReserva;
import br.cefet.vocealuga.model.dto.finance.PreAutorizacaoCredito;
import br.cefet.vocealuga.model.dto.fleet.Carro;
import br.cefet.vocealuga.model.dto.fleet.GrupoCarro;
import br.cefet.vocealuga.model.dto.fleet.ModeloCarro;
import br.cefet.vocealuga.model.dto.operation.CapacidadeFilial;
import br.cefet.vocealuga.model.dto.rental.AlocacaoReserva;
import br.cefet.vocealuga.model.dto.rental.Reserva;
import br.cefet.vocealuga.model.shared.RegraNegocioException;
import br.cefet.vocealuga.model.shared.Sessao;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Reservas: aceitação, aprovação, rejeição, cancelamento e capacidade das filiais.
 */
public class ReservaModel extends ModeloBase {

    /** Código do grupo usado quando o cliente não informa grupo nem modelo. */
    static final String GRUPO_PADRAO = "A";

    /** Formato do dia usado nas mensagens. */
    private static final DateTimeFormatter FORMATO_DIA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Cria o Model com a fábrica de DAOs, o relógio e a sessão informados.
     *
     * @param daos    fábrica de DAOs
     * @param relogio relógio de referência
     * @param sessao  sessão do usuário autenticado
     */
    public ReservaModel(DAOFactory daos, Clock relogio, Sessao sessao) {
        super(daos, relogio, sessao);
    }

    /**
     * Registra um pedido de reserva.
     * <p>
     * Verifica, nesta ordem: cadastro do cliente, lista negra, posse de outro
     * carro no período, validade do período, grupo ou modelo e
     * capacidade da filial de retirada no dia. A reserva aceita fica
     * pendente de aprovação e alocação. Reservas futuras em períodos distintos do
     * mesmo cliente são permitidas.
     * <p>
     * O cliente escolhe onde devolver o carro somente na devolução; a reserva guarda a
     * filial de retirada como referência de devolução, usada para a taxa de retorno
     * fora de ponto (RN28).
     *
     * @param dados cliente, filial de retirada, período, grupo e/ou modelo e garantia por cartão
     * @return reserva registrada, com identificador
     */
    public Reserva registrar(Reserva dados) {
        Long clienteId = exigir(dados.getClienteId(), "o cliente");
        if (this.daos.getClienteDAO().buscarPorId(clienteId).isEmpty()) {
            throw new RegraNegocioException("Cliente não cadastrado. Faça o cadastro prévio do cliente antes de reservar.");
        }
        if (this.daos.getListaNegraDAO().buscarAtivaPorCliente(clienteId).isPresent()) {
            throw new RegraNegocioException("Reserva rejeitada: o cliente consta na lista negra.");
        }
        LocalDateTime retirada = exigir(dados.getRetiradaPrevista(), "a data e hora de retirada");
        LocalDateTime devolucao = exigir(dados.getDevolucaoPrevista(), "a data e hora de devolução");
        if (this.daos.getLocacaoDAO().existeLocacaoDoClienteNoPeriodo(clienteId, retirada, devolucao)) {
            throw new RegraNegocioException("Reserva rejeitada: o cliente já possui carro alugado no período.");
        }
        validarPeriodo(retirada, devolucao);
        buscarFilialAtiva(exigir(dados.getFilialRetiradaId(), "a filial de retirada"));
        GrupoCarro grupo = definirGrupo(dados.getGrupoCarroId(), dados.getModeloCarroId());
        CapacidadeFilial capacidade = consultarCapacidade(dados.getFilialRetiradaId(), grupo.getId(), retirada.toLocalDate());
        if (!capacidade.temVaga()) {
            throw new RegraNegocioException("Reserva rejeitada: capacidade da filial para o grupo " + grupo.getCodigo()
                    + " excedida no dia " + retirada.toLocalDate().format(FORMATO_DIA) + ".");
        }
        Reserva reserva = new Reserva();
        reserva.setClienteId(clienteId);
        reserva.setFilialRetiradaId(dados.getFilialRetiradaId());
        reserva.setFilialDevolucaoPrevistaId(dados.getFilialRetiradaId());
        reserva.setGrupoCarroId(grupo.getId());
        reserva.setModeloCarroId(dados.getModeloCarroId());
        reserva.setRetiradaPrevista(retirada);
        reserva.setDevolucaoPrevista(devolucao);
        reserva.setGarantidaCartao(Boolean.TRUE.equals(dados.getGarantidaCartao()));
        reserva.setStatus(StatusReserva.PENDENTE);
        reserva.setCriadaEm(this.agora());
        this.emTransacao(() -> {
            this.daos.getReservaDAO().inserir(reserva);
            this.auditar("REGISTRO_RESERVA", "reserva", reserva.getId(),
                    "Cliente " + clienteId + ", grupo " + grupo.getCodigo() + ", pendente de alocação");
        });
        this.notificarObservadores();
        return reserva;
    }

    /**
     * Consulta a capacidade de um grupo na filial em um dia.
     * <p>
     * Disponível = cota do grupo na filial menos as reservas não canceladas do grupo
     * e as locações programadas ou em andamento de carros do grupo retirados na
     * filial que ocupam o dia. Sem cota cadastrada a capacidade é zero.
     *
     * @param filialId filial de retirada
     * @param grupoId  grupo de carros
     * @param dia      dia consultado
     * @return cota, ocupação e vagas disponíveis
     */
    public CapacidadeFilial consultarCapacidade(Long filialId, Long grupoId, LocalDate dia) {
        exigir(filialId, "a filial");
        exigir(grupoId, "o grupo");
        exigir(dia, "o dia");
        int cota = this.daos.getFilialGrupoCotaDAO().buscar(filialId, grupoId)
                .map(c -> c.getCota() == null ? 0 : c.getCota())
                .orElse(0);
        LocalDateTime inicio = dia.atStartOfDay();
        LocalDateTime fim = dia.plusDays(1).atStartOfDay();
        int reservas = this.daos.getReservaDAO().contarOcupandoCapacidadeNoPeriodo(filialId, grupoId, inicio, fim);
        int locacoes = this.daos.getLocacaoDAO().contarOcupandoCapacidadeNoPeriodo(filialId, grupoId, inicio, fim);
        return new CapacidadeFilial(cota, reservas, locacoes, Math.max(0, cota - reservas - locacoes));
    }

    /**
     * Aprova uma reserva pendente, verificando novamente a lista negra.
     *
     * @param reservaId reserva a aprovar
     */
    public void aprovar(Long reservaId) {
        Reserva reserva = this.buscar(reservaId);
        exigirStatus(reserva, StatusReserva.PENDENTE, "aprovadas");
        if (this.daos.getListaNegraDAO().buscarAtivaPorCliente(reserva.getClienteId()).isPresent()) {
            throw new RegraNegocioException("Não é possível aprovar: o cliente consta na lista negra.");
        }
        reserva.setStatus(StatusReserva.CONFIRMADA);
        this.emTransacao(() -> {
            this.daos.getReservaDAO().atualizar(reserva);
            this.auditar("APROVACAO_RESERVA", "reserva", reserva.getId(), null);
        });
        this.notificarObservadores();
    }

    /**
     * Rejeita uma reserva pendente. O motivo fica registrado na auditoria.
     *
     * @param reservaId reserva a rejeitar
     * @param motivo    justificativa obrigatória
     */
    public void rejeitar(Long reservaId, String motivo) {
        String justificativa = exigirTexto(motivo, "o motivo da rejeição");
        Reserva reserva = this.buscar(reservaId);
        exigirStatus(reserva, StatusReserva.PENDENTE, "rejeitadas");
        reserva.setStatus(StatusReserva.CANCELADA);
        this.emTransacao(() -> {
            this.daos.getReservaDAO().atualizar(reserva);
            this.auditar("REJEICAO_RESERVA", "reserva", reserva.getId(), justificativa);
        });
        this.notificarObservadores();
    }

    /**
     * Cancela uma reserva pendente, confirmada ou alocada.
     * <p>
     * Se a reserva já estava alocada, a alocação ativa é cancelada e o carro volta a
     * ficar disponível, a menos que esteja comprometido com outra reserva. Uma
     * locação programada ligada à reserva também é cancelada, junto com seu contrato
     * ainda não assinado.
     *
     * @param reservaId reserva a cancelar
     * @param motivo    justificativa, opcional
     */
    public void cancelar(Long reservaId, String motivo) {
        Reserva reserva = this.buscar(reservaId);
        StatusReserva anterior = reserva.getStatus();
        if (anterior != StatusReserva.PENDENTE && anterior != StatusReserva.CONFIRMADA && anterior != StatusReserva.ALOCADA) {
            throw new RegraNegocioException("Somente reservas pendentes, confirmadas ou alocadas podem ser canceladas.");
        }
        reserva.setStatus(StatusReserva.CANCELADA);
        this.emTransacao(() -> {
            this.daos.getReservaDAO().atualizar(reserva);
            if (anterior == StatusReserva.ALOCADA) {
                this.liberarAlocacao(reserva);
            }
            this.auditar("CANCELAMENTO_RESERVA", "reserva", reserva.getId(),
                    "Status anterior: " + anterior.name() + (motivo == null || motivo.isBlank() ? "" : ". Motivo: " + motivo.trim()));
        });
        this.notificarObservadores();
    }

    /**
     * Busca a reserva.
     *
     * @param reservaId identificador da reserva
     * @return a reserva
     */
    public Reserva buscar(Long reservaId) {
        exigir(reservaId, "a reserva");
        return this.daos.getReservaDAO().buscarPorId(reservaId)
                .orElseThrow(() -> new RegraNegocioException("Reserva não encontrada."));
    }

    /**
     * Lista reservas no estado, ordenadas pela retirada prevista.
     *
     * @param status estado procurado; nulo lista todas
     * @return reservas no estado, ordenadas pela retirada prevista
     */
    public List<Reserva> listarPorStatus(StatusReserva status) {
        return status == null ? this.listarTodas() : this.daos.getReservaDAO().listarPorStatus(status);
    }

    /**
     * Lista reservas do cliente.
     *
     * @param clienteId cliente
     * @return reservas do cliente
     */
    public List<Reserva> listarPorCliente(Long clienteId) {
        return this.daos.getReservaDAO().listarPorCliente(clienteId);
    }

    /**
     * Lista todas as reservas, ordenadas pela retirada prevista.
     *
     * @return todas as reservas, ordenadas pela retirada prevista
     */
    public List<Reserva> listarTodas() {
        return this.daos.getReservaDAO().listarTodos().stream()
                .sorted(Comparator.comparing(Reserva::getRetiradaPrevista))
                .toList();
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
     * Lista filiais ativas.
     *
     * @return filiais ativas
     */
    public List<Filial> listarFiliais() {
        return this.daos.getFilialDAO().listarTodos().stream()
                .filter(f -> !Boolean.FALSE.equals(f.getAtiva()))
                .toList();
    }

    /**
     * Lista grupos de carros pela ordem de upgrade.
     *
     * @return grupos de carros pela ordem de upgrade
     */
    public List<GrupoCarro> listarGrupos() {
        return this.daos.getGrupoCarroDAO().listarPorOrdemUpgrade();
    }

    /**
     * Lista modelos do grupo.
     *
     * @param grupoId grupo; nulo lista todos os modelos
     * @return modelos do grupo
     */
    public List<ModeloCarro> listarModelos(Long grupoId) {
        return grupoId == null ? this.daos.getModeloCarroDAO().listarTodos() : this.daos.getModeloCarroDAO().listarPorGrupo(grupoId);
    }

    /**
     * Valida o período da reserva: devolução posterior à retirada e retirada não passada.
     *
     * @param retirada  retirada prevista
     * @param devolucao devolução prevista
     */
    private void validarPeriodo(LocalDateTime retirada, LocalDateTime devolucao) {
        if (!devolucao.isAfter(retirada)) {
            throw new RegraNegocioException("Período inválido: a devolução deve ser posterior à retirada.");
        }
        if (retirada.isBefore(this.agora())) {
            throw new RegraNegocioException("Período inválido: a retirada não pode ser no passado.");
        }
    }

    /**
     * Busca a filial, se existir e estiver ativa.
     *
     * @param filialId filial
     * @return a filial, se existir e estiver ativa
     */
    private Filial buscarFilialAtiva(Long filialId) {
        Filial filial = this.daos.getFilialDAO().buscarPorId(filialId)
                .orElseThrow(() -> new RegraNegocioException("Filial não encontrada."));
        if (Boolean.FALSE.equals(filial.getAtiva())) {
            throw new RegraNegocioException("A filial " + filial.getNome() + " não está ativa.");
        }
        return filial;
    }

    /**
     * Define o grupo da reserva: o do modelo, se informado; o grupo informado;
     * ou o grupo A quando nenhum dos dois foi informado.
     *
     * @param grupoId  grupo informado, opcional
     * @param modeloId modelo informado, opcional
     * @return grupo da reserva
     */
    private GrupoCarro definirGrupo(Long grupoId, Long modeloId) {
        if (modeloId != null) {
            ModeloCarro modelo = this.daos.getModeloCarroDAO().buscarPorId(modeloId)
                    .orElseThrow(() -> new RegraNegocioException("Modelo não encontrado."));
            if (grupoId != null && !Objects.equals(grupoId, modelo.getGrupoCarroId())) {
                throw new RegraNegocioException("O modelo " + modelo.getNome() + " não pertence ao grupo informado.");
            }
            grupoId = modelo.getGrupoCarroId();
        }
        if (grupoId != null) {
            return this.daos.getGrupoCarroDAO().buscarPorId(grupoId)
                    .orElseThrow(() -> new RegraNegocioException("Grupo de carros não encontrado."));
        }
        return this.daos.getGrupoCarroDAO().buscarPorCodigo(GRUPO_PADRAO)
                .orElseThrow(() -> new RegraNegocioException("Grupo padrão A não cadastrado."));
    }

    /**
     * Exige que a reserva esteja no estado esperado.
     *
     * @param reserva  reserva verificada
     * @param esperado estado exigido
     * @param acao     ação no particípio plural, usada na mensagem
     */
    private static void exigirStatus(Reserva reserva, StatusReserva esperado, String acao) {
        if (reserva.getStatus() != esperado) {
            throw new RegraNegocioException("Somente reservas " + esperado.getDescricao().toLowerCase() + "s podem ser " + acao
                    + ". Situação atual: " + reserva.getStatus().getDescricao() + ".");
        }
    }

    /**
     * Desfaz a alocação ativa de uma reserva cancelada, liberando o carro e
     * cancelando a locação programada ligada a ela, se houver.
     *
     * @param reserva reserva cancelada
     */
    private void liberarAlocacao(Reserva reserva) {
        this.daos.getAlocacaoReservaDAO().buscarAtivaPorReserva(reserva.getId()).ifPresent(alocacao -> {
            alocacao.setStatus(StatusAlocacao.CANCELADA);
            this.daos.getAlocacaoReservaDAO().atualizar(alocacao);
            this.liberarCarro(alocacao, reserva.getId());
        });
        this.daos.getLocacaoDAO().buscarPorReserva(reserva.getId())
                .filter(locacao -> locacao.getStatus() == StatusLocacao.PROGRAMADA)
                .ifPresent(locacao -> {
                    locacao.setStatus(StatusLocacao.CANCELADA);
                    daos.getLocacaoDAO().atualizar(locacao);
                    cancelarContrato(locacao.getId());
                });
    }

    /**
     * Cancela o contrato ainda não assinado de uma locação cancelada e libera na
     * operadora o crédito que já tiver sido reservado no cartão garantidor.
     *
     * @param locacaoId locação cancelada
     */
    private void cancelarContrato(Long locacaoId) {
        daos.getContratoDAO().buscarPorLocacao(locacaoId)
                .filter(contrato -> contrato.getStatus() == StatusContrato.PENDENTE)
                .ifPresent(contrato -> {
                    for (PreAutorizacaoCredito pre : daos.getPreAutorizacaoCreditoDAO().listarPorContrato(contrato.getId())) {
                        if (pre.getStatus() == StatusPreAutorizacao.AUTORIZADA) {
                            daos.getOperadoraCartaoDAO().cancelarPreAutorizacao(pre.getCodigoReferencia());
                            pre.setStatus(StatusPreAutorizacao.CANCELADA);
                            daos.getPreAutorizacaoCreditoDAO().atualizar(pre);
                        }
                    }
                    contrato.setStatus(StatusContrato.CANCELADO);
                    daos.getContratoDAO().atualizar(contrato);
                });
    }

    /**
     * Volta o carro reservado para disponível, ou indisponível se for de concorrente,
     * desde que ele não esteja alocado a outra reserva.
     *
     * @param alocacao  alocação cancelada
     * @param reservaId reserva cancelada
     */
    private void liberarCarro(AlocacaoReserva alocacao, Long reservaId) {
        Carro carro = this.daos.getCarroDAO().buscarPorId(alocacao.getCarroId()).orElse(null);
        if (carro == null || carro.getStatus() != StatusCarro.RESERVADO
                || this.daos.getAlocacaoReservaDAO().existeOutraAtivaDoCarro(carro.getId(), reservaId)) {
            return;
        }
        carro.setStatus(carro.getOrigem() == OrigemCarro.CONCORRENTE ? StatusCarro.INDISPONIVEL : StatusCarro.DISPONIVEL);
        this.daos.getCarroDAO().atualizar(carro);
    }
}
