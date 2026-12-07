package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.data.factory.DAOFactory;
import br.cefet.vocealuga.model.dto.customer.OcorrenciaCliente;
import br.cefet.vocealuga.model.dto.enums.StatusExtensao;
import br.cefet.vocealuga.model.dto.enums.StatusLocacao;
import br.cefet.vocealuga.model.dto.enums.TipoOcorrencia;
import br.cefet.vocealuga.model.dto.operation.LocacaoEmCurso;
import br.cefet.vocealuga.model.dto.operation.RelatorioRotina;
import br.cefet.vocealuga.model.dto.rental.Contrato;
import br.cefet.vocealuga.model.dto.rental.Locacao;
import br.cefet.vocealuga.model.dto.rental.SolicitacaoExtensaoLocacao;
import br.cefet.vocealuga.model.shared.Parametros;
import br.cefet.vocealuga.model.shared.RegraNegocioException;
import br.cefet.vocealuga.model.shared.Sessao;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Extensão de prazo e acompanhamento de locações atrasadas.
 * <p>
 * O sistema apenas registra contatos e acionamentos; quem efetivamente atende são a
 * seguradora e a polícia.
 */
public class AtrasoExtensaoModel extends ModeloBase {

    /** Formato de data e hora usado nas descrições. */
    private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** Cálculos de tarifa, usados para atualizar o valor estimado na extensão. */
    private final CalculoTarifaModel calculoTarifa;

    /**
     * Cria o Model com a fábrica de DAOs, o relógio e a sessão informados.
     *
     * @param daos    fábrica de DAOs
     * @param relogio relógio de referência
     * @param sessao  sessão do usuário autenticado
     */
    public AtrasoExtensaoModel(DAOFactory daos, Clock relogio, Sessao sessao) {
        super(daos, relogio, sessao);
        this.calculoTarifa = new CalculoTarifaModel(daos, relogio, sessao);
    }

    /**
     * Lista as locações em andamento cujo carro ainda não foi devolvido.
     *
     * @return locações com cliente, carro e atraso
     */
    public List<LocacaoEmCurso> listarLocacoesEmAndamento() {
        LocalDateTime agora = this.agora();
        return this.daos.getLocacaoDAO().listarPorStatus(StatusLocacao.EM_ANDAMENTO).stream()
                .filter(l -> l.getDevolucaoReal() == null)
                .map(l -> LocacaoEmCurso.montar(this.daos, l, agora))
                .toList();
    }

    /**
     * Lista as locações cuja devolução prevista já passou sem retorno do carro.
     *
     * @return locações em atraso, com dias e horas de atraso
     */
    public List<LocacaoEmCurso> listarLocacoesEmAtraso() {
        return this.listarLocacoesEmAndamento().stream().filter(LocacaoEmCurso::atrasada).toList();
    }

    /**
     * Lista solicitações de extensão da locação, das mais recentes para as mais antigas.
     *
     * @param locacaoId locação
     * @return solicitações de extensão da locação, das mais recentes para as mais antigas
     */
    public List<SolicitacaoExtensaoLocacao> listarSolicitacoes(Long locacaoId) {
        return this.daos.getSolicitacaoExtensaoLocacaoDAO().listarPorLocacao(locacaoId);
    }

    /**
     * Registra e decide o pedido de extensão feito pelo cliente por telefone.
     * <p>
     * A extensão é recusada se o carro tiver manutenção programada para começar
     * até a nova data ou se estiver alocado a outra reserva com retirada antes
     * dela. Aprovada, a devolução prevista e o valor estimado do contrato são atualizados.
     *
     * @param locacaoId      locação a estender
     * @param novaDevolucao  nova data e hora de devolução pedida
     * @return solicitação gravada, aprovada ou recusada
     */
    public SolicitacaoExtensaoLocacao solicitarExtensao(Long locacaoId, LocalDateTime novaDevolucao) {
        Locacao locacao = this.buscarLocacaoAtiva(locacaoId);
        exigir(novaDevolucao, "a nova data de devolução");
        if (!novaDevolucao.isAfter(locacao.getDevolucaoPrevista())) {
            throw new RegraNegocioException("A nova data de devolução deve ser posterior à devolução prevista atual.");
        }
        SolicitacaoExtensaoLocacao solicitacao = new SolicitacaoExtensaoLocacao();
        solicitacao.setLocacaoId(locacao.getId());
        solicitacao.setDevolucaoAnterior(locacao.getDevolucaoPrevista());
        solicitacao.setDevolucaoSolicitada(novaDevolucao);
        solicitacao.setSolicitadaEm(this.agora());
        solicitacao.setDecididaEm(this.agora());
        String motivo = this.motivoRecusa(locacao, novaDevolucao);
        solicitacao.setStatus(motivo == null ? StatusExtensao.APROVADA : StatusExtensao.RECUSADA);
        solicitacao.setMotivoRecusa(motivo);
        this.emTransacao(() -> {
            this.daos.getSolicitacaoExtensaoLocacaoDAO().inserir(solicitacao);
            if (motivo == null) {
                locacao.setDevolucaoPrevista(novaDevolucao);
                this.daos.getLocacaoDAO().atualizar(locacao);
                this.daos.getContratoDAO().buscarPorLocacao(locacao.getId()).ifPresent(contrato -> {
                    contrato.setValorEstimado(this.calculoTarifa.estimarValorLocacao(this.calculoTarifa.obterGrupoTarifado(locacao),
                            inicioDaLocacao(locacao), novaDevolucao));
                    this.daos.getContratoDAO().atualizar(contrato);
                });
            }
            this.auditar("EXTENSAO_LOCACAO", "solicitacao_extensao_locacao", solicitacao.getId(),
                    "Locação " + locacao.getId() + ": " + solicitacao.getStatus() + (motivo == null ? "" : " - " + motivo));
        });
        this.notificarObservadores();
        return solicitacao;
    }

    /**
     * Rotina de verificação de atrasos.
     * <p>
     * Para cada locação cujo carro não voltou até o fim do dia previsto, registra
     * o contato com o cliente (no máximo um por dia) e, quando o atraso atinge o
     * número de dias configurado, registra uma única vez o acionamento da
     * seguradora e da polícia.
     *
     * @return relatório com uma linha por locação atrasada
     */
    public RelatorioRotina verificarAtrasos() {
        RelatorioRotina relatorio = new RelatorioRotina("Verificação de atrasos");
        int diasAcionamento = this.parametros.inteiro(Parametros.DIAS_ATRASO_ACIONAMENTO);
        LocalDateTime agora = this.agora();
        boolean houveRegistro = false;
        for (Locacao locacao : this.daos.getLocacaoDAO().listarPorStatus(StatusLocacao.EM_ANDAMENTO)) {
            if (locacao.getDevolucaoReal() != null || !this.hoje().isAfter(locacao.getDevolucaoPrevista().toLocalDate())
                    || this.possuiExtensaoPendente(locacao.getId())) {
                continue;
            }
            LocacaoEmCurso emCurso = LocacaoEmCurso.montar(this.daos, locacao, agora);
            Long clienteId = this.buscarContrato(locacao.getId()).getClientePrincipalId();
            StringBuilder linha = new StringBuilder("Locação ").append(locacao.getId())
                    .append(" (").append(emCurso.getCliente()).append(", ").append(emCurso.getCarro()).append("): ")
                    .append("atraso de ").append(descreverAtraso(emCurso));
            boolean notificar = !this.notificadaHoje(locacao.getId());
            boolean acionar = emCurso.diasAtraso() >= diasAcionamento && !this.possuiAcionamento(locacao.getId());
            if (notificar || acionar) {
                this.emTransacao(() -> {
                    if (notificar) {
                        this.gravarOcorrencia(clienteId, locacao.getId(), TipoOcorrencia.NOTIFICACAO_ATRASO,
                                "Cliente notificado do atraso de " + descreverAtraso(emCurso) + " na devolução prevista para "
                                        + locacao.getDevolucaoPrevista().format(FORMATO_DATA_HORA) + ".");
                        this.auditar("NOTIFICACAO_ATRASO", "locacao", locacao.getId(), null);
                    }
                    if (acionar) {
                        this.gravarOcorrencia(clienteId, locacao.getId(), TipoOcorrencia.ACIONAMENTO_SEGURADORA_POLICIA,
                                "Seguradora e polícia acionadas após " + emCurso.diasAtraso() + " dia(s) de atraso sem extensão.");
                        this.auditar("ACIONAMENTO_SEGURADORA_POLICIA", "locacao", locacao.getId(), "Registrado pela rotina");
                    }
                });
                houveRegistro = true;
            }
            linha.append(notificar ? "; contato com o cliente registrado" : "; contato já registrado hoje");
            if (acionar) {
                linha.append("; acionamento de seguradora e polícia registrado");
            } else if (emCurso.diasAtraso() >= diasAcionamento) {
                linha.append("; seguradora e polícia já acionadas");
            }
            relatorio.adicionar(linha.toString());
        }
        if (houveRegistro) {
            this.notificarObservadores();
        }
        return relatorio;
    }

    /**
     * Registra um contato feito pelo agente com o cliente de uma locação.
     *
     * @param locacaoId locação
     * @param descricao resumo do contato
     */
    public void registrarContatoCliente(Long locacaoId, String descricao) {
        String texto = exigirTexto(descricao, "o resumo do contato com o cliente");
        Locacao locacao = this.buscarLocacaoAtiva(locacaoId);
        Long clienteId = this.buscarContrato(locacao.getId()).getClientePrincipalId();
        this.emTransacao(() -> {
            this.gravarOcorrencia(clienteId, locacao.getId(), TipoOcorrencia.NOTIFICACAO_ATRASO, texto);
            this.auditar("CONTATO_CLIENTE", "locacao", locacao.getId(), texto);
        });
        this.notificarObservadores();
    }

    /**
     * Registra o acionamento da seguradora e da polícia feito pelo gerente.
     * <p>
     * Exige que o atraso tenha atingido o número de dias configurado e que o
     * acionamento ainda não tenha sido registrado para a locação.
     *
     * @param locacaoId locação atrasada
     */
    public void registrarAcionamento(Long locacaoId) {
        this.exigirGerente("registrar o acionamento de seguradora e polícia");
        Locacao locacao = this.buscarLocacaoAtiva(locacaoId);
        int diasAcionamento = this.parametros.inteiro(Parametros.DIAS_ATRASO_ACIONAMENTO);
        LocacaoEmCurso emCurso = LocacaoEmCurso.montar(this.daos, locacao, this.agora());
        if (emCurso.diasAtraso() < diasAcionamento) {
            throw new RegraNegocioException("O acionamento só é feito após " + diasAcionamento
                    + " dias de atraso; esta locação tem " + emCurso.diasAtraso() + ".");
        }
        if (this.possuiAcionamento(locacao.getId())) {
            throw new RegraNegocioException("O acionamento de seguradora e polícia já foi registrado para esta locação.");
        }
        Long clienteId = this.buscarContrato(locacao.getId()).getClientePrincipalId();
        this.emTransacao(() -> {
            this.gravarOcorrencia(clienteId, locacao.getId(), TipoOcorrencia.ACIONAMENTO_SEGURADORA_POLICIA,
                    "Gerente acionou seguradora e polícia após " + emCurso.diasAtraso() + " dia(s) de atraso.");
            this.auditar("ACIONAMENTO_SEGURADORA_POLICIA", "locacao", locacao.getId(), "Registrado pelo gerente");
        });
        this.notificarObservadores();
    }

    /**
     * Procura motivo para recusar a extensão.
     *
     * @param locacao       locação
     * @param novaDevolucao nova data pedida
     * @return motivo da recusa, ou nulo se a extensão pode ser concedida
     */
    private String motivoRecusa(Locacao locacao, LocalDateTime novaDevolucao) {
        if (this.daos.getManutencaoDAO().existeManutencaoAbertaDoCarroAte(locacao.getCarroId(), novaDevolucao)) {
            return "O carro tem manutenção programada para o período solicitado.";
        }
        if (this.daos.getAlocacaoReservaDAO().existeReservaAlocadaAoCarroComRetiradaAte(locacao.getCarroId(), novaDevolucao)) {
            return "O carro está alocado a outra reserva com retirada antes da nova data.";
        }
        return null;
    }

    /**
     * Verifica se há pedido de extensão ainda sem decisão.
     *
     * @param locacaoId locação
     * @return {@code true} se há pedido de extensão ainda sem decisão
     */
    private boolean possuiExtensaoPendente(Long locacaoId) {
        return this.daos.getSolicitacaoExtensaoLocacaoDAO().listarPorLocacao(locacaoId).stream()
                .anyMatch(s -> s.getStatus() == StatusExtensao.PENDENTE);
    }

    /**
     * Verifica se o cliente já foi notificado do atraso hoje.
     *
     * @param locacaoId locação
     * @return {@code true} se o cliente já foi notificado do atraso hoje
     */
    private boolean notificadaHoje(Long locacaoId) {
        return this.daos.getOcorrenciaClienteDAO().listarPorLocacaoETipo(locacaoId, TipoOcorrencia.NOTIFICACAO_ATRASO).stream()
                .anyMatch(o -> o.getDataHora().toLocalDate().equals(this.hoje()));
    }

    /**
     * Verifica se o acionamento de seguradora e polícia já foi registrado.
     *
     * @param locacaoId locação
     * @return {@code true} se o acionamento de seguradora e polícia já foi registrado
     */
    private boolean possuiAcionamento(Long locacaoId) {
        return !this.daos.getOcorrenciaClienteDAO()
                .listarPorLocacaoETipo(locacaoId, TipoOcorrencia.ACIONAMENTO_SEGURADORA_POLICIA).isEmpty();
    }

    /**
     * Busca a locação e confirma que o carro ainda está com o cliente.
     *
     * @param locacaoId locação
     * @return a locação
     */
    private Locacao buscarLocacaoAtiva(Long locacaoId) {
        exigir(locacaoId, "a locação");
        Locacao locacao = this.daos.getLocacaoDAO().buscarPorId(locacaoId)
                .orElseThrow(() -> new RegraNegocioException("Locação não encontrada."));
        if (locacao.getStatus() != StatusLocacao.EM_ANDAMENTO || locacao.getDevolucaoReal() != null) {
            throw new RegraNegocioException("A locação não está em andamento com o carro em posse do cliente.");
        }
        return locacao;
    }

    /**
     * Busca contrato da locação.
     *
     * @param locacaoId locação
     * @return contrato da locação
     */
    private Contrato buscarContrato(Long locacaoId) {
        return this.daos.getContratoDAO().buscarPorLocacao(locacaoId)
                .orElseThrow(() -> new RegraNegocioException("Contrato da locação não encontrado."));
    }

    /**
     * Grava uma ocorrência no histórico do cliente.
     *
     * @param clienteId cliente
     * @param locacaoId locação relacionada
     * @param tipo      classe da ocorrência
     * @param descricao descrição do fato
     */
    private void gravarOcorrencia(Long clienteId, Long locacaoId, TipoOcorrencia tipo, String descricao) {
        OcorrenciaCliente ocorrencia = new OcorrenciaCliente();
        ocorrencia.setClienteId(clienteId);
        ocorrencia.setLocacaoId(locacaoId);
        ocorrencia.setTipo(tipo);
        ocorrencia.setDescricao(descricao.length() > 1000 ? descricao.substring(0, 1000) : descricao);
        ocorrencia.setDataHora(this.agora());
        this.daos.getOcorrenciaClienteDAO().inserir(ocorrencia);
    }

    /**
     * Obtém atraso em dias e horas, como "2 dia(s) e 5 hora(s)".
     *
     * @param emCurso locação atrasada
     * @return atraso em dias e horas, como "2 dia(s) e 5 hora(s)"
     */
    private static String descreverAtraso(LocacaoEmCurso emCurso) {
        return emCurso.diasAtraso() + " dia(s) e " + emCurso.getHorasAtraso() % 24 + " hora(s)";
    }

    /**
     * Obtém retirada efetiva, ou a prevista se a efetiva não estiver registrada.
     *
     * @param locacao locação
     * @return retirada efetiva, ou a prevista se a efetiva não estiver registrada
     */
    private static LocalDateTime inicioDaLocacao(Locacao locacao) {
        return locacao.getRetiradaReal() != null ? locacao.getRetiradaReal() : locacao.getRetiradaPrevista();
    }
}
