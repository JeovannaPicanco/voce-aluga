package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.data.dao.RespostaOperadora;
import br.cefet.vocealuga.model.data.factory.DAOFactory;
import br.cefet.vocealuga.model.dto.customer.CartaoCredito;
import br.cefet.vocealuga.model.dto.customer.OcorrenciaCliente;
import br.cefet.vocealuga.model.dto.enums.StatusAlocacao;
import br.cefet.vocealuga.model.dto.enums.StatusCarro;
import br.cefet.vocealuga.model.dto.enums.StatusContrato;
import br.cefet.vocealuga.model.dto.enums.StatusLocacao;
import br.cefet.vocealuga.model.dto.enums.StatusReserva;
import br.cefet.vocealuga.model.dto.enums.TipoOcorrencia;
import br.cefet.vocealuga.model.dto.fleet.Carro;
import br.cefet.vocealuga.model.dto.fleet.GrupoCarro;
import br.cefet.vocealuga.model.dto.operation.RelatorioRotina;
import br.cefet.vocealuga.model.dto.rental.AlocacaoReserva;
import br.cefet.vocealuga.model.dto.rental.Contrato;
import br.cefet.vocealuga.model.dto.rental.Locacao;
import br.cefet.vocealuga.model.dto.rental.Reserva;
import br.cefet.vocealuga.model.shared.Parametros;
import br.cefet.vocealuga.model.shared.RegraNegocioException;
import br.cefet.vocealuga.model.shared.Sessao;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Desistência ou não comparecimento do cliente na retirada.
 * <p>
 * Passada a tolerância configurada após o horário de retirada, a reserva não
 * garantida por cartão é encerrada e o carro liberado para locação imediata; a
 * reserva garantida mantém o carro até o fim do dia e, terminado o dia sem
 * retirada, gera a cobrança de uma diária e libera o carro.
 */
public class NaoComparecimentoModel extends ModeloBase {

    /** Formato de data e hora usado nas descrições. */
    private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** Cálculos de tarifa usados na cobrança da diária. */
    private final CalculoTarifaModel calculoTarifa;

    /**
     * Cria o Model com a fábrica de DAOs, o relógio, a sessão e os cálculos de tarifa informados.
     *
     * @param daos          fábrica de DAOs
     * @param relogio       relógio de referência
     * @param sessao        sessão do usuário autenticado
     * @param calculoTarifa {@link #calculoTarifa}
     */
    public NaoComparecimentoModel(DAOFactory daos, Clock relogio, Sessao sessao, CalculoTarifaModel calculoTarifa) {
        super(daos, relogio, sessao);
        this.calculoTarifa = calculoTarifa;
    }

    /**
     * Rotina de verificação de não comparecimentos.
     * <p>
     * Examina as reservas alocadas cuja retirada passou há mais que a tolerância
     * configurada e aplica a regra de cada uma. Reservas ainda dentro da tolerância
     * continuam aguardando a retirada.
     *
     * @return relatório com uma linha por reserva tratada
     */
    public RelatorioRotina verificarNaoComparecimentos() {
        RelatorioRotina relatorio = new RelatorioRotina("Verificação de não comparecimento");
        int tolerancia = this.parametros.inteiro(Parametros.TOLERANCIA_NAO_COMPARECIMENTO_MIN);
        List<Reserva> alocadas = this.daos.getReservaDAO().listarPorStatus(StatusReserva.ALOCADA);
        for (Reserva reserva : alocadas) {
            if (this.toleranciaEsgotada(reserva, tolerancia) && !this.retirada(reserva)) {
                relatorio.adicionar(this.tratar(reserva));
            }
        }
        this.notificarObservadores();
        return relatorio;
    }

    /**
     * Registra manualmente o não comparecimento do cliente de uma reserva, com as
     * mesmas regras da rotina.
     *
     * @param reservaId reserva alocada
     * @return descrição do que foi feito
     */
    public String registrarNaoComparecimento(Long reservaId) {
        Reserva reserva = this.daos.getReservaDAO().buscarPorId(exigir(reservaId, "a reserva"))
                .orElseThrow(() -> new RegraNegocioException("Reserva não encontrada."));
        if (reserva.getStatus() != StatusReserva.ALOCADA) {
            throw new RegraNegocioException("Só é possível registrar não comparecimento de reserva alocada (situação: "
                    + reserva.getStatus() + ").");
        }
        int tolerancia = this.parametros.inteiro(Parametros.TOLERANCIA_NAO_COMPARECIMENTO_MIN);
        if (!this.toleranciaEsgotada(reserva, tolerancia)) {
            throw new RegraNegocioException("A reserva continua aguardando a retirada: a tolerância de " + tolerancia
                    + " minutos após " + reserva.getRetiradaPrevista().format(FORMATO_DATA_HORA) + " ainda não terminou.");
        }
        if (this.retirada(reserva)) {
            throw new RegraNegocioException("O carro desta reserva já foi retirado.");
        }
        if (this.aguardaFimDoDia(reserva)) {
            throw new RegraNegocioException("Reserva garantida por cartão: o carro permanece reservado até o fim do dia (RF40).");
        }
        String resultado = this.tratar(reserva);
        this.notificarObservadores();
        return resultado;
    }

    /**
     * Aplica a regra de não comparecimento a uma reserva com tolerância esgotada.
     *
     * @param reserva reserva alocada
     * @return linha do relatório
     */
    private String tratar(Reserva reserva) {
        if (!Boolean.TRUE.equals(reserva.getGarantidaCartao())) {
            this.encerrar(reserva, "Cliente não compareceu para a retirada prevista em "
                    + reserva.getRetiradaPrevista().format(FORMATO_DATA_HORA) + ". Carro liberado para locação imediata.");
            return "Reserva #" + reserva.getId() + ": não comparecimento; carro liberado para locação imediata.";
        }
        if (this.aguardaFimDoDia(reserva)) {
            return "Reserva #" + reserva.getId() + ": garantida por cartão; carro mantido reservado até o fim do dia.";
        }
        String cobranca = this.cobrarDiaria(reserva);
        this.encerrar(reserva, "Carro não retirado até o fim do dia da retirada prevista em "
                + reserva.getRetiradaPrevista().format(FORMATO_DATA_HORA) + ". " + cobranca);
        return "Reserva #" + reserva.getId() + ": não retirada até o fim do dia; " + cobranca;
    }

    /**
     * Cobra uma diária do grupo reservado em um cartão do cliente. Sem
     * cartão ou com a cobrança negada, registra ocorrência de pagamento.
     *
     * @param reserva reserva garantida não retirada
     * @return descrição do resultado da cobrança
     */
    private String cobrarDiaria(Reserva reserva) {
        GrupoCarro grupo = this.daos.getGrupoCarroDAO().buscarPorId(reserva.getGrupoCarroId())
                .orElseThrow(() -> new RegraNegocioException("Grupo de carro da reserva não encontrado."));
        LocalDateTime inicio = reserva.getRetiradaPrevista();
        BigDecimal valor = this.calculoTarifa.calcularValorBasico(grupo, inicio, inicio.plusDays(1));
        Optional<CartaoCredito> cartao = this.cartaoParaCobranca(reserva);
        RespostaOperadora resposta = cartao
                .map(c -> this.daos.getOperadoraCartaoDAO().cobrar(c, valor, "Não comparecimento - reserva #" + reserva.getId()))
                .orElse(null);
        if (resposta != null && resposta.aprovada()) {
            String descricao = "Cobrada uma diária de R$ " + valor + " no cartão " + cartao.get()
                    + " (código " + resposta.codigoReferencia() + ").";
            this.emTransacao(() -> this.auditar("COBRANCA_NAO_COMPARECIMENTO", "reserva", reserva.getId(), descricao));
            return descricao;
        }
        String falha = resposta == null
                ? "Cobrança de uma diária de R$ " + valor + " não realizada: cliente sem cartão cadastrado."
                : "Cobrança de uma diária de R$ " + valor + " negada pela operadora (" + resposta.mensagem() + ").";
        this.emTransacao(() -> {
            this.registrarOcorrencia(reserva.getClienteId(), null, TipoOcorrencia.PAGAMENTO, falha);
            this.auditar("COBRANCA_NAO_COMPARECIMENTO_FALHOU", "reserva", reserva.getId(), falha);
        });
        return falha;
    }

    /**
     * Escolhe o cartão da cobrança: o garantidor do contrato, se a locação já foi
     * preparada, ou o primeiro cartão do cliente.
     *
     * @param reserva reserva
     * @return cartão a cobrar, se houver
     */
    private Optional<CartaoCredito> cartaoParaCobranca(Reserva reserva) {
        Optional<CartaoCredito> doContrato = this.daos.getLocacaoDAO().buscarPorReserva(reserva.getId())
                .flatMap(locacao -> this.daos.getContratoDAO().buscarPorLocacao(locacao.getId()))
                .flatMap(contrato -> this.daos.getCartaoCreditoDAO().buscarPorId(contrato.getCartaoGarantiaId()));
        if (doContrato.isPresent()) {
            return doContrato;
        }
        return this.daos.getCartaoCreditoDAO().listarPorCliente(reserva.getClienteId()).stream().findFirst();
    }

    /**
     * Encerra a reserva como não comparecimento: cancela a alocação e a locação
     * programada, se houver, libera o carro e registra a ocorrência no histórico.
     *
     * @param reserva   reserva
     * @param descricao descrição da ocorrência
     */
    private void encerrar(Reserva reserva, String descricao) {
        this.emTransacao(() -> {
            reserva.setStatus(StatusReserva.NAO_COMPARECEU);
            this.daos.getReservaDAO().atualizar(reserva);
            Long carroId = null;
            Optional<AlocacaoReserva> alocacao = this.daos.getAlocacaoReservaDAO().buscarAtivaPorReserva(reserva.getId());
            if (alocacao.isPresent()) {
                alocacao.get().setStatus(StatusAlocacao.CANCELADA);
                this.daos.getAlocacaoReservaDAO().atualizar(alocacao.get());
                carroId = alocacao.get().getCarroId();
            }
            Long locacaoId = null;
            Optional<Locacao> locacao = this.daos.getLocacaoDAO().buscarPorReserva(reserva.getId());
            if (locacao.isPresent() && locacao.get().getStatus() == StatusLocacao.PROGRAMADA) {
                locacaoId = locacao.get().getId();
                carroId = carroId != null ? carroId : locacao.get().getCarroId();
                locacao.get().setStatus(StatusLocacao.CANCELADA);
                this.daos.getLocacaoDAO().atualizar(locacao.get());
                Optional<Contrato> contrato = this.daos.getContratoDAO().buscarPorLocacao(locacaoId);
                if (contrato.isPresent()) {
                    contrato.get().setStatus(StatusContrato.CANCELADO);
                    this.daos.getContratoDAO().atualizar(contrato.get());
                }
            }
            if (carroId != null) {
                this.liberarCarro(carroId);
            }
            this.registrarOcorrencia(reserva.getClienteId(), locacaoId, TipoOcorrencia.NAO_COMPARECIMENTO, descricao);
            this.auditar("NAO_COMPARECIMENTO", "reserva", reserva.getId(), descricao);
        });
    }

    /**
     * Devolve à disponibilidade o carro que estava reservado.
     *
     * @param carroId carro
     */
    private void liberarCarro(Long carroId) {
        Optional<Carro> carro = this.daos.getCarroDAO().buscarPorId(carroId);
        if (carro.isPresent() && carro.get().getStatus() == StatusCarro.RESERVADO) {
            carro.get().setStatus(StatusCarro.DISPONIVEL);
            this.daos.getCarroDAO().atualizar(carro.get());
        }
    }

    /**
     * Registra uma ocorrência do cliente.
     *
     * @param clienteId cliente
     * @param locacaoId locação relacionada, ou nulo
     * @param tipo      tipo da ocorrência
     * @param descricao descrição
     */
    private void registrarOcorrencia(Long clienteId, Long locacaoId, TipoOcorrencia tipo, String descricao) {
        OcorrenciaCliente ocorrencia = new OcorrenciaCliente();
        ocorrencia.setClienteId(clienteId);
        ocorrencia.setLocacaoId(locacaoId);
        ocorrencia.setTipo(tipo);
        ocorrencia.setDescricao(descricao.length() > 1000 ? descricao.substring(0, 1000) : descricao);
        ocorrencia.setDataHora(this.agora());
        this.daos.getOcorrenciaClienteDAO().inserir(ocorrencia);
    }

    /**
     * Verifica se o cliente não apareceu depois da tolerância.
     *
     * @param reserva    reserva
     * @param tolerancia minutos de tolerância
     * @return {@code true} se o cliente não apareceu depois da tolerância
     */
    private boolean toleranciaEsgotada(Reserva reserva, int tolerancia) {
        return this.agora().isAfter(reserva.getRetiradaPrevista().plusMinutes(tolerancia));
    }

    /**
     * Verifica se a locação da reserva já está em andamento.
     *
     * @param reserva reserva
     * @return {@code true} se a locação da reserva já está em andamento
     */
    private boolean retirada(Reserva reserva) {
        return this.daos.getLocacaoDAO().buscarPorReserva(reserva.getId())
                .map(locacao -> locacao.getStatus() == StatusLocacao.EM_ANDAMENTO)
                .orElse(false);
    }

    /**
     * Verifica se a reserva é garantida por cartão e o dia da retirada ainda não terminou.
     *
     * @param reserva reserva
     * @return {@code true} se a reserva é garantida por cartão e o dia da retirada ainda não terminou
     */
    private boolean aguardaFimDoDia(Reserva reserva) {
        return Boolean.TRUE.equals(reserva.getGarantidaCartao())
                && !this.hoje().isAfter(reserva.getRetiradaPrevista().toLocalDate());
    }
}
