package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.entity.AlocacaoReserva;
import br.cefet.vocealuga.model.entity.Carro;
import br.cefet.vocealuga.model.entity.Cliente;
import br.cefet.vocealuga.model.entity.Filial;
import br.cefet.vocealuga.model.entity.GrupoCarro;
import br.cefet.vocealuga.model.entity.ModeloCarro;
import br.cefet.vocealuga.model.entity.PreAutorizacaoCredito;
import br.cefet.vocealuga.model.entity.Reserva;
import br.cefet.vocealuga.model.entity.enums.OrigemCarro;
import br.cefet.vocealuga.model.entity.enums.StatusAlocacao;
import br.cefet.vocealuga.model.entity.enums.StatusCarro;
import br.cefet.vocealuga.model.entity.enums.StatusContrato;
import br.cefet.vocealuga.model.entity.enums.StatusLocacao;
import br.cefet.vocealuga.model.entity.enums.StatusPreAutorizacao;
import br.cefet.vocealuga.model.entity.enums.StatusReserva;
import br.cefet.vocealuga.model.factory.DAOFactory;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Reservas: aceitação, aprovação, rejeição, cancelamento e capacidade das filiais.
 * <p>
 * Implementa o diagrama de atividades 02 (Aceitação de Reserva) e os requisitos
 * RF01, RF10, RF12 e RF38, com as regras RN01, RN15 e RN16.
 */
public class ReservaModel extends ModeloBase {

    /** Código do grupo usado quando o cliente não informa grupo nem modelo (RN01). */
    static final String GRUPO_PADRAO = "A";

    /** Formato do dia usado nas mensagens. */
    private static final DateTimeFormatter FORMATO_DIA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * @param daos    fábrica de DAOs
     * @param relogio relógio de referência
     * @param sessao  sessão do usuário autenticado
     */
    public ReservaModel(DAOFactory daos, Clock relogio, Sessao sessao) {
        super(daos, relogio, sessao);
    }

    /**
     * Registra um pedido de reserva seguindo o diagrama 02 (RF01, RF10).
     * <p>
     * Verifica, nesta ordem: cadastro do cliente, lista negra (RN15), posse de outro
     * carro no período (RN16), validade do período, grupo ou modelo (RN01) e
     * capacidade da filial de retirada no dia (RF38). A reserva aceita fica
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
        if (daos.getClienteDAO().buscarPorId(clienteId).isEmpty()) {
            throw new RegraNegocioException("Cliente não cadastrado. Faça o cadastro prévio do cliente antes de reservar.");
        }
        if (daos.getListaNegraDAO().buscarAtivaPorCliente(clienteId).isPresent()) {
            throw new RegraNegocioException("Reserva rejeitada: o cliente consta na lista negra.");
        }
        LocalDateTime retirada = exigir(dados.getRetiradaPrevista(), "a data e hora de retirada");
        LocalDateTime devolucao = exigir(dados.getDevolucaoPrevista(), "a data e hora de devolução");
        if (daos.getLocacaoDAO().existeLocacaoDoClienteNoPeriodo(clienteId, retirada, devolucao)) {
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
        reserva.setCriadaEm(agora());
        emTransacao(() -> {
            daos.getReservaDAO().inserir(reserva);
            auditar("REGISTRO_RESERVA", "reserva", reserva.getId(),
                    "Cliente " + clienteId + ", grupo " + grupo.getCodigo() + ", pendente de alocação");
        });
        notificarObservadores();
        return reserva;
    }

    /**
     * Consulta a capacidade de um grupo na filial em um dia (RF38).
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
        int cota = daos.getFilialGrupoCotaDAO().buscar(filialId, grupoId)
                .map(c -> c.getCota() == null ? 0 : c.getCota())
                .orElse(0);
        LocalDateTime inicio = dia.atStartOfDay();
        LocalDateTime fim = dia.plusDays(1).atStartOfDay();
        int reservas = daos.getReservaDAO().contarOcupandoCapacidadeNoPeriodo(filialId, grupoId, inicio, fim);
        int locacoes = daos.getLocacaoDAO().contarOcupandoCapacidadeNoPeriodo(filialId, grupoId, inicio, fim);
        return new CapacidadeFilial(cota, reservas, locacoes, Math.max(0, cota - reservas - locacoes));
    }

    /**
     * Aprova uma reserva pendente (RF12), verificando novamente a lista negra (RN15).
     *
     * @param reservaId reserva a aprovar
     */
    public void aprovar(Long reservaId) {
        Reserva reserva = buscar(reservaId);
        exigirStatus(reserva, StatusReserva.PENDENTE, "aprovadas");
        if (daos.getListaNegraDAO().buscarAtivaPorCliente(reserva.getClienteId()).isPresent()) {
            throw new RegraNegocioException("Não é possível aprovar: o cliente consta na lista negra.");
        }
        reserva.setStatus(StatusReserva.CONFIRMADA);
        emTransacao(() -> {
            daos.getReservaDAO().atualizar(reserva);
            auditar("APROVACAO_RESERVA", "reserva", reserva.getId(), null);
        });
        notificarObservadores();
    }

    /**
     * Rejeita uma reserva pendente (RF12). O motivo fica registrado na auditoria (RNF13).
     *
     * @param reservaId reserva a rejeitar
     * @param motivo    justificativa obrigatória
     */
    public void rejeitar(Long reservaId, String motivo) {
        String justificativa = exigirTexto(motivo, "o motivo da rejeição");
        Reserva reserva = buscar(reservaId);
        exigirStatus(reserva, StatusReserva.PENDENTE, "rejeitadas");
        reserva.setStatus(StatusReserva.CANCELADA);
        emTransacao(() -> {
            daos.getReservaDAO().atualizar(reserva);
            auditar("REJEICAO_RESERVA", "reserva", reserva.getId(), justificativa);
        });
        notificarObservadores();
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
        Reserva reserva = buscar(reservaId);
        StatusReserva anterior = reserva.getStatus();
        if (anterior != StatusReserva.PENDENTE && anterior != StatusReserva.CONFIRMADA && anterior != StatusReserva.ALOCADA) {
            throw new RegraNegocioException("Somente reservas pendentes, confirmadas ou alocadas podem ser canceladas.");
        }
        reserva.setStatus(StatusReserva.CANCELADA);
        emTransacao(() -> {
            daos.getReservaDAO().atualizar(reserva);
            if (anterior == StatusReserva.ALOCADA) {
                liberarAlocacao(reserva);
            }
            auditar("CANCELAMENTO_RESERVA", "reserva", reserva.getId(),
                    "Status anterior: " + anterior.name() + (motivo == null || motivo.isBlank() ? "" : ". Motivo: " + motivo.trim()));
        });
        notificarObservadores();
    }

    /**
     * @param reservaId identificador da reserva
     * @return a reserva
     */
    public Reserva buscar(Long reservaId) {
        exigir(reservaId, "a reserva");
        return daos.getReservaDAO().buscarPorId(reservaId)
                .orElseThrow(() -> new RegraNegocioException("Reserva não encontrada."));
    }

    /**
     * @param status estado procurado; nulo lista todas
     * @return reservas no estado, ordenadas pela retirada prevista
     */
    public List<Reserva> listarPorStatus(StatusReserva status) {
        return status == null ? listarTodas() : daos.getReservaDAO().listarPorStatus(status);
    }

    /**
     * @param clienteId cliente
     * @return reservas do cliente
     */
    public List<Reserva> listarPorCliente(Long clienteId) {
        return daos.getReservaDAO().listarPorCliente(clienteId);
    }

    /**
     * @return todas as reservas, ordenadas pela retirada prevista
     */
    public List<Reserva> listarTodas() {
        return daos.getReservaDAO().listarTodos().stream()
                .sorted(Comparator.comparing(Reserva::getRetiradaPrevista))
                .toList();
    }

    /**
     * @return clientes cadastrados
     */
    public List<Cliente> listarClientes() {
        return daos.getClienteDAO().listarTodos();
    }

    /**
     * @return filiais ativas
     */
    public List<Filial> listarFiliais() {
        return daos.getFilialDAO().listarTodos().stream()
                .filter(f -> !Boolean.FALSE.equals(f.getAtiva()))
                .toList();
    }

    /**
     * @return grupos de carros pela ordem de upgrade
     */
    public List<GrupoCarro> listarGrupos() {
        return daos.getGrupoCarroDAO().listarPorOrdemUpgrade();
    }

    /**
     * @param grupoId grupo; nulo lista todos os modelos
     * @return modelos do grupo
     */
    public List<ModeloCarro> listarModelos(Long grupoId) {
        return grupoId == null ? daos.getModeloCarroDAO().listarTodos() : daos.getModeloCarroDAO().listarPorGrupo(grupoId);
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
        if (retirada.isBefore(agora())) {
            throw new RegraNegocioException("Período inválido: a retirada não pode ser no passado.");
        }
    }

    /**
     * @param filialId filial
     * @return a filial, se existir e estiver ativa
     */
    private Filial buscarFilialAtiva(Long filialId) {
        Filial filial = daos.getFilialDAO().buscarPorId(filialId)
                .orElseThrow(() -> new RegraNegocioException("Filial não encontrada."));
        if (Boolean.FALSE.equals(filial.getAtiva())) {
            throw new RegraNegocioException("A filial " + filial.getNome() + " não está ativa.");
        }
        return filial;
    }

    /**
     * Define o grupo da reserva (RN01): o do modelo, se informado; o grupo informado;
     * ou o grupo A quando nenhum dos dois foi informado.
     *
     * @param grupoId  grupo informado, opcional
     * @param modeloId modelo informado, opcional
     * @return grupo da reserva
     */
    private GrupoCarro definirGrupo(Long grupoId, Long modeloId) {
        if (modeloId != null) {
            ModeloCarro modelo = daos.getModeloCarroDAO().buscarPorId(modeloId)
                    .orElseThrow(() -> new RegraNegocioException("Modelo não encontrado."));
            if (grupoId != null && !Objects.equals(grupoId, modelo.getGrupoCarroId())) {
                throw new RegraNegocioException("O modelo " + modelo.getNome() + " não pertence ao grupo informado.");
            }
            grupoId = modelo.getGrupoCarroId();
        }
        if (grupoId != null) {
            return daos.getGrupoCarroDAO().buscarPorId(grupoId)
                    .orElseThrow(() -> new RegraNegocioException("Grupo de carros não encontrado."));
        }
        return daos.getGrupoCarroDAO().buscarPorCodigo(GRUPO_PADRAO)
                .orElseThrow(() -> new RegraNegocioException("Grupo padrão A não cadastrado."));
    }

    /**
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
        daos.getAlocacaoReservaDAO().buscarAtivaPorReserva(reserva.getId()).ifPresent(alocacao -> {
            alocacao.setStatus(StatusAlocacao.CANCELADA);
            daos.getAlocacaoReservaDAO().atualizar(alocacao);
            liberarCarro(alocacao, reserva.getId());
        });
        daos.getLocacaoDAO().buscarPorReserva(reserva.getId())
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
        Carro carro = daos.getCarroDAO().buscarPorId(alocacao.getCarroId()).orElse(null);
        if (carro == null || carro.getStatus() != StatusCarro.RESERVADO
                || daos.getAlocacaoReservaDAO().existeOutraAtivaDoCarro(carro.getId(), reservaId)) {
            return;
        }
        carro.setStatus(carro.getOrigem() == OrigemCarro.CONCORRENTE ? StatusCarro.INDISPONIVEL : StatusCarro.DISPONIVEL);
        daos.getCarroDAO().atualizar(carro);
    }
}
