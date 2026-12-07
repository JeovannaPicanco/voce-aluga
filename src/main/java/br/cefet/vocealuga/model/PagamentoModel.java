package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.data.dao.RespostaOperadora;
import br.cefet.vocealuga.model.data.factory.DAOFactory;
import br.cefet.vocealuga.model.dto.customer.CartaoCredito;
import br.cefet.vocealuga.model.dto.customer.Cliente;
import br.cefet.vocealuga.model.dto.customer.OcorrenciaCliente;
import br.cefet.vocealuga.model.dto.enums.FormaPagamento;
import br.cefet.vocealuga.model.dto.enums.StatusLocacao;
import br.cefet.vocealuga.model.dto.enums.StatusNotaFiscal;
import br.cefet.vocealuga.model.dto.enums.StatusPagamento;
import br.cefet.vocealuga.model.dto.enums.StatusPreAutorizacao;
import br.cefet.vocealuga.model.dto.enums.TipoOcorrencia;
import br.cefet.vocealuga.model.dto.finance.NotaFiscal;
import br.cefet.vocealuga.model.dto.finance.NotaFiscalItem;
import br.cefet.vocealuga.model.dto.finance.Pagamento;
import br.cefet.vocealuga.model.dto.finance.PreAutorizacaoCredito;
import br.cefet.vocealuga.model.dto.operation.ResultadoPagamento;
import br.cefet.vocealuga.model.dto.operation.SituacaoFinanceira;
import br.cefet.vocealuga.model.dto.rental.Contrato;
import br.cefet.vocealuga.model.dto.rental.Locacao;
import br.cefet.vocealuga.model.shared.RegraNegocioException;
import br.cefet.vocealuga.model.shared.Sessao;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.util.List;
import java.util.Objects;

/**
 * Pagamento da nota fiscal e encerramento da locação.
 * <p>
 * Registra o pagamento da locação devolvida: o cliente paga em
 * dinheiro ou com um cartão diferente do garantidor; quitada a nota,
 * a locação é encerrada, a pré-autorização é liberada e os pontos de
 * fidelidade são lançados. Pagamento recusado vai para o histórico do
 * cliente. A operadora processa o cartão; o sistema só registra.
 */
public class PagamentoModel extends ModeloBase {

    /** Programa de fidelidade, para descontar pontos e lançar os ganhos. */
    private final FidelidadeModel fidelidade;

    /**
     * Cria o Model com a fábrica de DAOs, o relógio, a sessão e o Model de fidelidade informados.
     *
     * @param daos       fábrica de DAOs
     * @param relogio    relógio de referência
     * @param sessao     sessão do usuário autenticado
     * @param fidelidade {@link #fidelidade}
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
        return this.daos.getLocacaoDAO().listarPorStatus(StatusLocacao.EM_ANDAMENTO).stream()
                .filter(l -> l.getDevolucaoReal() != null)
                .filter(l -> this.daos.getNotaFiscalDAO().buscarPorLocacao(l.getId()).isPresent())
                .map(l -> this.consultarSituacao(l.getId()))
                .toList();
    }

    /**
     * Calcula a situação financeira da locação: total da nota, menos pagamentos
     * confirmados, menos a parte coberta por pontos.
     *
     * @param locacaoId locação
     * @return totais e saldo devedor
     */
    public SituacaoFinanceira consultarSituacao(Long locacaoId) {
        exigir(locacaoId, "a locação");
        Locacao locacao = this.daos.getLocacaoDAO().buscarPorId(locacaoId)
                .orElseThrow(() -> new RegraNegocioException("Locação não encontrada."));
        NotaFiscal nota = this.buscarNota(locacaoId);
        String cliente = this.daos.getContratoDAO().buscarPorLocacao(locacaoId)
                .flatMap(c -> this.daos.getClienteDAO().buscarPorId(c.getClientePrincipalId()))
                .map(Cliente::getNome)
                .orElse("");
        BigDecimal pago = this.daos.getPagamentoDAO().listarPorNotaFiscal(nota.getId()).stream()
                .filter(p -> p.getStatus() == StatusPagamento.CONFIRMADO)
                .map(Pagamento::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal pontos = this.fidelidade.valorCobertoPorPontos(locacaoId);
        pontos = (pontos == null ? BigDecimal.ZERO : pontos).setScale(2, RoundingMode.HALF_UP);
        BigDecimal saldo = nota.getValorTotal().subtract(pago).subtract(pontos).max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);
        return new SituacaoFinanceira(nota, locacao, cliente, nota.getValorTotal(), pago, pontos, saldo);
    }

    /**
     * Obtém valor que ainda falta pagar.
     *
     * @param locacaoId locação
     * @return valor que ainda falta pagar
     */
    public BigDecimal saldoDevedor(Long locacaoId) {
        return this.consultarSituacao(locacaoId).getSaldo();
    }

    /**
     * Lista parcelas da nota.
     *
     * @param notaFiscalId nota fiscal
     * @return parcelas da nota
     */
    public List<NotaFiscalItem> listarItens(Long notaFiscalId) {
        return this.daos.getNotaFiscalItemDAO().listarPorNotaFiscal(notaFiscalId);
    }

    /**
     * Lista pagamentos registrados para a nota.
     *
     * @param notaFiscalId nota fiscal
     * @return pagamentos registrados para a nota
     */
    public List<Pagamento> listarPagamentos(Long notaFiscalId) {
        return this.daos.getPagamentoDAO().listarPorNotaFiscal(notaFiscalId);
    }

    /**
     * Lista os cartões do cliente que podem pagar a locação: todos, menos o garantidor.
     *
     * @param locacaoId locação
     * @return cartões aceitos para o pagamento
     */
    public List<CartaoCredito> listarCartoesParaPagamento(Long locacaoId) {
        Contrato contrato = this.buscarContrato(locacaoId);
        return this.daos.getCartaoCreditoDAO().listarPorCliente(contrato.getClientePrincipalId()).stream()
                .filter(c -> !Objects.equals(c.getId(), contrato.getCartaoGarantiaId()))
                .toList();
    }

    /**
     * Registra um pagamento da nota fiscal.
     * <p>
     * Em dinheiro, o pagamento é confirmado na hora. Em cartão, o valor é cobrado
     * na operadora: se aprovado, o pagamento é confirmado; se recusado, o
     * problema é registrado no histórico do cliente, a pendência continua e a
     * recusa é informada. Quando o saldo zera, a locação é encerrada.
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
        SituacaoFinanceira situacao = this.consultarSituacaoEmAberto(locacaoId);
        BigDecimal valorPago = valor.setScale(2, RoundingMode.HALF_UP);
        if (valorPago.signum() <= 0) {
            throw new RegraNegocioException("O valor do pagamento deve ser maior que zero.");
        }
        if (valorPago.compareTo(situacao.getSaldo()) > 0) {
            throw new RegraNegocioException("O valor informado é maior que o saldo devedor de " + situacao.getSaldo() + ".");
        }
        Contrato contrato = this.buscarContrato(locacaoId);
        CartaoCredito cartao = forma == FormaPagamento.CARTAO_CREDITO ? this.validarCartao(contrato, cartaoId) : null;
        if (cartao != null) {
            RespostaOperadora resposta = this.daos.getOperadoraCartaoDAO()
                    .cobrar(cartao, valorPago, "Locação " + locacaoId + " - nota " + situacao.getNota().getNumero());
            if (!resposta.aprovada()) {
                String motivo = "Pagamento de " + valorPago + " no cartão " + cartao + " recusado pela operadora: "
                        + resposta.mensagem();
                this.emTransacao(() -> {
                    this.gravarOcorrenciaPagamento(contrato.getClientePrincipalId(), locacaoId, motivo);
                    this.auditar("PAGAMENTO_RECUSADO", "nota_fiscal", situacao.getNota().getId(), motivo);
                });
                this.notificarObservadores();
                throw new RegraNegocioException(motivo + ". O problema foi registrado no histórico do cliente e a pendência continua.");
            }
        }
        Pagamento pagamento = new Pagamento();
        pagamento.setNotaFiscalId(situacao.getNota().getId());
        pagamento.setClienteId(contrato.getClientePrincipalId());
        pagamento.setCartaoCreditoId(cartao == null ? null : cartao.getId());
        pagamento.setForma(forma);
        pagamento.setValor(valorPago);
        pagamento.setPagoEm(this.agora());
        pagamento.setStatus(StatusPagamento.CONFIRMADO);
        BigDecimal restante = situacao.getSaldo().subtract(valorPago);
        boolean quitou = restante.signum() == 0;
        this.emTransacao(() -> {
            this.daos.getPagamentoDAO().inserir(pagamento);
            this.auditar("PAGAMENTO", "nota_fiscal", situacao.getNota().getId(), forma + " " + valorPago);
            if (quitou) {
                this.encerrar(situacao.getLocacao(), contrato);
            }
        });
        this.notificarObservadores();
        return new ResultadoPagamento(pagamento, restante, quitou);
    }

    /**
     * Encerra uma locação cuja nota já está quitada, por exemplo quando os pontos
     * cobriram o valor integral e não há pagamento a registrar.
     *
     * @param locacaoId locação
     */
    public void encerrarLocacaoQuitada(Long locacaoId) {
        SituacaoFinanceira situacao = this.consultarSituacaoEmAberto(locacaoId);
        if (!situacao.quitada()) {
            throw new RegraNegocioException("A locação ainda tem saldo devedor de " + situacao.getSaldo() + ".");
        }
        Contrato contrato = this.buscarContrato(locacaoId);
        this.emTransacao(() -> this.encerrar(situacao.getLocacao(), contrato));
        this.notificarObservadores();
    }

    /**
     * Registra um problema de pagamento no histórico do cliente.
     *
     * @param locacaoId locação com pendência
     * @param descricao descrição do problema
     */
    public void registrarProblemaPagamento(Long locacaoId, String descricao) {
        String texto = exigirTexto(descricao, "a descrição do problema de pagamento");
        exigir(locacaoId, "a locação");
        Contrato contrato = this.buscarContrato(locacaoId);
        this.emTransacao(() -> {
            this.gravarOcorrenciaPagamento(contrato.getClientePrincipalId(), locacaoId, texto);
            this.auditar("PROBLEMA_PAGAMENTO", "locacao", locacaoId, texto);
        });
        this.notificarObservadores();
    }

    /**
     * Encerra a locação quitada: libera a pré-autorização do cartão
     * garantidor e lança os pontos de fidelidade. O contrato continua assinado.
     *
     * @param locacao  locação quitada
     * @param contrato contrato da locação
     */
    private void encerrar(Locacao locacao, Contrato contrato) {
        locacao.setStatus(StatusLocacao.ENCERRADA);
        this.daos.getLocacaoDAO().atualizar(locacao);
        StringBuilder detalhe = new StringBuilder("Locação quitada e encerrada");
        for (PreAutorizacaoCredito pre : this.daos.getPreAutorizacaoCreditoDAO().listarPorContrato(contrato.getId())) {
            if (pre.getStatus() != StatusPreAutorizacao.AUTORIZADA) {
                continue;
            }
            if (this.daos.getOperadoraCartaoDAO().cancelarPreAutorizacao(pre.getCodigoReferencia())) {
                pre.setStatus(StatusPreAutorizacao.CANCELADA);
                this.daos.getPreAutorizacaoCreditoDAO().atualizar(pre);
                detalhe.append("; pré-autorização ").append(pre.getCodigoReferencia()).append(" liberada");
            } else {
                detalhe.append("; operadora não confirmou a liberação da pré-autorização ").append(pre.getCodigoReferencia());
            }
        }
        this.fidelidade.registrarPontosDaLocacao(locacao.getId());
        this.auditar("ENCERRAMENTO_LOCACAO", "locacao", locacao.getId(), detalhe.toString());
    }

    /**
     * Consulta a situação de uma locação que ainda aguarda pagamento.
     *
     * @param locacaoId locação
     * @return situação financeira
     */
    private SituacaoFinanceira consultarSituacaoEmAberto(Long locacaoId) {
        SituacaoFinanceira situacao = this.consultarSituacao(locacaoId);
        if (situacao.getLocacao().getStatus() != StatusLocacao.EM_ANDAMENTO || situacao.getLocacao().getDevolucaoReal() == null) {
            throw new RegraNegocioException("A locação não está aguardando pagamento.");
        }
        if (situacao.getNota().getStatus() != StatusNotaFiscal.EMITIDA) {
            throw new RegraNegocioException("A nota fiscal da locação não está emitida.");
        }
        return situacao;
    }

    /**
     * Confirma que o cartão é do cliente e não é o garantidor da locação.
     *
     * @param contrato contrato da locação
     * @param cartaoId cartão escolhido
     * @return o cartão
     */
    private CartaoCredito validarCartao(Contrato contrato, Long cartaoId) {
        exigir(cartaoId, "o cartão de crédito");
        CartaoCredito cartao = this.daos.getCartaoCreditoDAO().buscarPorId(cartaoId)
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
        ocorrencia.setDataHora(this.agora());
        this.daos.getOcorrenciaClienteDAO().inserir(ocorrencia);
    }

    /**
     * Busca nota fiscal da locação.
     *
     * @param locacaoId locação
     * @return nota fiscal da locação
     */
    private NotaFiscal buscarNota(Long locacaoId) {
        return this.daos.getNotaFiscalDAO().buscarPorLocacao(locacaoId)
                .orElseThrow(() -> new RegraNegocioException("A locação ainda não tem nota fiscal: registre a devolução primeiro."));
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
}
