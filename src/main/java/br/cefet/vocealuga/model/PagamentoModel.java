package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.dao.RespostaOperadora;
import br.cefet.vocealuga.model.entity.CartaoCredito;
import br.cefet.vocealuga.model.entity.Cliente;
import br.cefet.vocealuga.model.entity.Contrato;
import br.cefet.vocealuga.model.entity.Locacao;
import br.cefet.vocealuga.model.entity.NotaFiscal;
import br.cefet.vocealuga.model.entity.NotaFiscalItem;
import br.cefet.vocealuga.model.entity.OcorrenciaCliente;
import br.cefet.vocealuga.model.entity.Pagamento;
import br.cefet.vocealuga.model.entity.PreAutorizacaoCredito;
import br.cefet.vocealuga.model.entity.enums.FormaPagamento;
import br.cefet.vocealuga.model.entity.enums.StatusLocacao;
import br.cefet.vocealuga.model.entity.enums.StatusNotaFiscal;
import br.cefet.vocealuga.model.entity.enums.StatusPagamento;
import br.cefet.vocealuga.model.entity.enums.StatusPreAutorizacao;
import br.cefet.vocealuga.model.entity.enums.TipoOcorrencia;
import br.cefet.vocealuga.model.factory.DAOFactory;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.util.List;
import java.util.Objects;

/**
 * Pagamento da nota fiscal e encerramento da locação.
 * <p>
 * Implementa a parte final do diagrama 07 (Retorno do Carro): o cliente paga em
 * dinheiro ou com um cartão diferente do garantidor (RN34, RF23); quitada a nota,
 * a locação é encerrada (RF34), a pré-autorização é liberada e os pontos de
 * fidelidade são lançados (RN20). Pagamento recusado vai para o histórico do
 * cliente (RF24). A operadora processa o cartão; o sistema só registra (RI03).
 */
public class PagamentoModel extends ModeloBase {

    /** Programa de fidelidade, para descontar pontos e lançar os ganhos. */
    private final FidelidadeModel fidelidade;

    /**
     * @param daos       fábrica de DAOs
     * @param relogio    relógio de referência
     * @param sessao     sessão do usuário autenticado
     * @param fidelidade programa de fidelidade, que informa o valor pago com pontos e lança os pontos ganhos
     */
    public PagamentoModel(DAOFactory daos, Clock relogio, Sessao sessao, FidelidadeModel fidelidade) {
        super(daos, relogio, sessao);
        this.fidelidade = fidelidade;
    }

    /**
     * Lista as notas das locações já devolvidas e ainda não encerradas.
     *
     * @return situação financeira de cada uma
     */
    public List<SituacaoFinanceira> listarNotasPendentes() {
        return daos.getLocacaoDAO().listarPorStatus(StatusLocacao.EM_ANDAMENTO).stream()
                .filter(l -> l.getDevolucaoReal() != null)
                .filter(l -> daos.getNotaFiscalDAO().buscarPorLocacao(l.getId()).isPresent())
                .map(l -> consultarSituacao(l.getId()))
                .toList();
    }

    /**
     * Calcula a situação financeira da locação: total da nota, menos pagamentos
     * confirmados, menos a parte coberta por pontos (RN20).
     *
     * @param locacaoId locação
     * @return totais e saldo devedor
     */
    public SituacaoFinanceira consultarSituacao(Long locacaoId) {
        exigir(locacaoId, "a locação");
        Locacao locacao = daos.getLocacaoDAO().buscarPorId(locacaoId)
                .orElseThrow(() -> new RegraNegocioException("Locação não encontrada."));
        NotaFiscal nota = buscarNota(locacaoId);
        String cliente = daos.getContratoDAO().buscarPorLocacao(locacaoId)
                .flatMap(c -> daos.getClienteDAO().buscarPorId(c.getClientePrincipalId()))
                .map(Cliente::getNome)
                .orElse("");
        BigDecimal pago = daos.getPagamentoDAO().listarPorNotaFiscal(nota.getId()).stream()
                .filter(p -> p.getStatus() == StatusPagamento.CONFIRMADO)
                .map(Pagamento::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal pontos = fidelidade.valorCobertoPorPontos(locacaoId);
        pontos = (pontos == null ? BigDecimal.ZERO : pontos).setScale(2, RoundingMode.HALF_UP);
        BigDecimal saldo = nota.getValorTotal().subtract(pago).subtract(pontos).max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);
        return new SituacaoFinanceira(nota, locacao, cliente, nota.getValorTotal(), pago, pontos, saldo);
    }

    /**
     * @param locacaoId locação
     * @return valor que ainda falta pagar
     */
    public BigDecimal saldoDevedor(Long locacaoId) {
        return consultarSituacao(locacaoId).saldo();
    }

    /**
     * @param notaFiscalId nota fiscal
     * @return parcelas da nota
     */
    public List<NotaFiscalItem> listarItens(Long notaFiscalId) {
        return daos.getNotaFiscalItemDAO().listarPorNotaFiscal(notaFiscalId);
    }

    /**
     * @param notaFiscalId nota fiscal
     * @return pagamentos registrados para a nota
     */
    public List<Pagamento> listarPagamentos(Long notaFiscalId) {
        return daos.getPagamentoDAO().listarPorNotaFiscal(notaFiscalId);
    }

    /**
     * Lista os cartões do cliente que podem pagar a locação: todos, menos o garantidor (RN34).
     *
     * @param locacaoId locação
     * @return cartões aceitos para o pagamento
     */
    public List<CartaoCredito> listarCartoesParaPagamento(Long locacaoId) {
        Contrato contrato = buscarContrato(locacaoId);
        return daos.getCartaoCreditoDAO().listarPorCliente(contrato.getClientePrincipalId()).stream()
                .filter(c -> !Objects.equals(c.getId(), contrato.getCartaoGarantiaId()))
                .toList();
    }

    /**
     * Registra um pagamento da nota fiscal (RF23, RN34).
     * <p>
     * Em dinheiro, o pagamento é confirmado na hora. Em cartão, o valor é cobrado
     * na operadora (RI03): se aprovado, o pagamento é confirmado; se recusado, o
     * problema é registrado no histórico do cliente, a pendência continua e a
     * recusa é informada (RF24). Quando o saldo zera, a locação é encerrada (RF34).
     *
     * @param locacaoId locação paga
     * @param forma     dinheiro ou cartão de crédito
     * @param cartaoId  cartão usado; obrigatório para cartão e diferente do garantidor
     * @param valor     valor pago, maior que zero e até o saldo devedor
     * @return pagamento confirmado, saldo restante e se a locação foi encerrada
     */
    public ResultadoPagamento registrarPagamento(Long locacaoId, FormaPagamento forma, Long cartaoId, BigDecimal valor) {
        exigir(forma, "a forma de pagamento");
        exigir(valor, "o valor do pagamento");
        SituacaoFinanceira situacao = consultarSituacaoEmAberto(locacaoId);
        BigDecimal valorPago = valor.setScale(2, RoundingMode.HALF_UP);
        if (valorPago.signum() <= 0) {
            throw new RegraNegocioException("O valor do pagamento deve ser maior que zero.");
        }
        if (valorPago.compareTo(situacao.saldo()) > 0) {
            throw new RegraNegocioException("O valor informado é maior que o saldo devedor de " + situacao.saldo() + ".");
        }
        Contrato contrato = buscarContrato(locacaoId);
        CartaoCredito cartao = forma == FormaPagamento.CARTAO_CREDITO ? validarCartao(contrato, cartaoId) : null;
        if (cartao != null) {
            RespostaOperadora resposta = daos.getOperadoraCartaoDAO()
                    .cobrar(cartao, valorPago, "Locação " + locacaoId + " - nota " + situacao.nota().getNumero());
            if (!resposta.aprovada()) {
                String motivo = "Pagamento de " + valorPago + " no cartão " + cartao + " recusado pela operadora: "
                        + resposta.mensagem();
                emTransacao(() -> {
                    gravarOcorrenciaPagamento(contrato.getClientePrincipalId(), locacaoId, motivo);
                    auditar("PAGAMENTO_RECUSADO", "nota_fiscal", situacao.nota().getId(), motivo);
                });
                notificarObservadores();
                throw new RegraNegocioException(motivo + ". O problema foi registrado no histórico do cliente e a pendência continua.");
            }
        }
        Pagamento pagamento = new Pagamento();
        pagamento.setNotaFiscalId(situacao.nota().getId());
        pagamento.setClienteId(contrato.getClientePrincipalId());
        pagamento.setCartaoCreditoId(cartao == null ? null : cartao.getId());
        pagamento.setForma(forma);
        pagamento.setValor(valorPago);
        pagamento.setPagoEm(agora());
        pagamento.setStatus(StatusPagamento.CONFIRMADO);
        BigDecimal restante = situacao.saldo().subtract(valorPago);
        boolean quitou = restante.signum() == 0;
        emTransacao(() -> {
            daos.getPagamentoDAO().inserir(pagamento);
            auditar("PAGAMENTO", "nota_fiscal", situacao.nota().getId(), forma + " " + valorPago);
            if (quitou) {
                encerrar(situacao.locacao(), contrato);
            }
        });
        notificarObservadores();
        return new ResultadoPagamento(pagamento, restante, quitou);
    }

    /**
     * Encerra uma locação cuja nota já está quitada, por exemplo quando os pontos
     * cobriram todo o valor e não há pagamento a registrar (RF34).
     *
     * @param locacaoId locação
     */
    public void encerrarLocacaoQuitada(Long locacaoId) {
        SituacaoFinanceira situacao = consultarSituacaoEmAberto(locacaoId);
        if (!situacao.quitada()) {
            throw new RegraNegocioException("A locação ainda tem saldo devedor de " + situacao.saldo() + ".");
        }
        Contrato contrato = buscarContrato(locacaoId);
        emTransacao(() -> encerrar(situacao.locacao(), contrato));
        notificarObservadores();
    }

    /**
     * Registra um problema de pagamento no histórico do cliente (RF24).
     *
     * @param locacaoId locação com pendência
     * @param descricao descrição do problema
     */
    public void registrarProblemaPagamento(Long locacaoId, String descricao) {
        String texto = exigirTexto(descricao, "a descrição do problema de pagamento");
        exigir(locacaoId, "a locação");
        Contrato contrato = buscarContrato(locacaoId);
        emTransacao(() -> {
            gravarOcorrenciaPagamento(contrato.getClientePrincipalId(), locacaoId, texto);
            auditar("PROBLEMA_PAGAMENTO", "locacao", locacaoId, texto);
        });
        notificarObservadores();
    }

    /**
     * Encerra a locação quitada (RF34): libera a pré-autorização do cartão
     * garantidor e lança os pontos de fidelidade (RN20). O contrato continua assinado.
     *
     * @param locacao  locação quitada
     * @param contrato contrato da locação
     */
    private void encerrar(Locacao locacao, Contrato contrato) {
        locacao.setStatus(StatusLocacao.ENCERRADA);
        daos.getLocacaoDAO().atualizar(locacao);
        StringBuilder detalhe = new StringBuilder("Locação quitada e encerrada");
        for (PreAutorizacaoCredito pre : daos.getPreAutorizacaoCreditoDAO().listarPorContrato(contrato.getId())) {
            if (pre.getStatus() != StatusPreAutorizacao.AUTORIZADA) {
                continue;
            }
            if (daos.getOperadoraCartaoDAO().cancelarPreAutorizacao(pre.getCodigoReferencia())) {
                pre.setStatus(StatusPreAutorizacao.CANCELADA);
                daos.getPreAutorizacaoCreditoDAO().atualizar(pre);
                detalhe.append("; pré-autorização ").append(pre.getCodigoReferencia()).append(" liberada");
            } else {
                detalhe.append("; operadora não confirmou a liberação da pré-autorização ").append(pre.getCodigoReferencia());
            }
        }
        fidelidade.registrarPontosDaLocacao(locacao.getId());
        auditar("ENCERRAMENTO_LOCACAO", "locacao", locacao.getId(), detalhe.toString());
    }

    /**
     * Consulta a situação de uma locação que ainda aguarda pagamento.
     *
     * @param locacaoId locação
     * @return situação financeira
     */
    private SituacaoFinanceira consultarSituacaoEmAberto(Long locacaoId) {
        SituacaoFinanceira situacao = consultarSituacao(locacaoId);
        if (situacao.locacao().getStatus() != StatusLocacao.EM_ANDAMENTO || situacao.locacao().getDevolucaoReal() == null) {
            throw new RegraNegocioException("A locação não está aguardando pagamento.");
        }
        if (situacao.nota().getStatus() != StatusNotaFiscal.EMITIDA) {
            throw new RegraNegocioException("A nota fiscal da locação não está emitida.");
        }
        return situacao;
    }

    /**
     * Confirma que o cartão é do cliente e não é o garantidor da locação (RN34).
     *
     * @param contrato contrato da locação
     * @param cartaoId cartão escolhido
     * @return o cartão
     */
    private CartaoCredito validarCartao(Contrato contrato, Long cartaoId) {
        exigir(cartaoId, "o cartão de crédito");
        CartaoCredito cartao = daos.getCartaoCreditoDAO().buscarPorId(cartaoId)
                .orElseThrow(() -> new RegraNegocioException("Cartão não encontrado."));
        if (!Objects.equals(cartao.getClienteId(), contrato.getClientePrincipalId())) {
            throw new RegraNegocioException("O cartão informado não pertence ao cliente da locação.");
        }
        if (Objects.equals(cartao.getId(), contrato.getCartaoGarantiaId())) {
            throw new RegraNegocioException("O pagamento deve ser feito em dinheiro ou com um cartão diferente do cartão garantidor.");
        }
        return cartao;
    }

    /**
     * Grava uma ocorrência de pagamento no histórico do cliente.
     *
     * @param clienteId cliente
     * @param locacaoId locação relacionada
     * @param descricao descrição do problema
     */
    private void gravarOcorrenciaPagamento(Long clienteId, Long locacaoId, String descricao) {
        OcorrenciaCliente ocorrencia = new OcorrenciaCliente();
        ocorrencia.setClienteId(clienteId);
        ocorrencia.setLocacaoId(locacaoId);
        ocorrencia.setTipo(TipoOcorrencia.PAGAMENTO);
        ocorrencia.setDescricao(descricao.length() > 1000 ? descricao.substring(0, 1000) : descricao);
        ocorrencia.setDataHora(agora());
        daos.getOcorrenciaClienteDAO().inserir(ocorrencia);
    }

    /**
     * @param locacaoId locação
     * @return nota fiscal da locação
     */
    private NotaFiscal buscarNota(Long locacaoId) {
        return daos.getNotaFiscalDAO().buscarPorLocacao(locacaoId)
                .orElseThrow(() -> new RegraNegocioException("A locação ainda não tem nota fiscal: registre a devolução primeiro."));
    }

    /**
     * @param locacaoId locação
     * @return contrato da locação
     */
    private Contrato buscarContrato(Long locacaoId) {
        return daos.getContratoDAO().buscarPorLocacao(locacaoId)
                .orElseThrow(() -> new RegraNegocioException("Contrato da locação não encontrado."));
    }
}
