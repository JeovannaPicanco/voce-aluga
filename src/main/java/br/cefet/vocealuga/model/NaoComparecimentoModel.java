package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.dao.RespostaOperadora;
import br.cefet.vocealuga.model.entity.AlocacaoReserva;
import br.cefet.vocealuga.model.entity.Carro;
import br.cefet.vocealuga.model.entity.CartaoCredito;
import br.cefet.vocealuga.model.entity.Contrato;
import br.cefet.vocealuga.model.entity.GrupoCarro;
import br.cefet.vocealuga.model.entity.Locacao;
import br.cefet.vocealuga.model.entity.OcorrenciaCliente;
import br.cefet.vocealuga.model.entity.Reserva;
import br.cefet.vocealuga.model.entity.enums.StatusAlocacao;
import br.cefet.vocealuga.model.entity.enums.StatusCarro;
import br.cefet.vocealuga.model.entity.enums.StatusContrato;
import br.cefet.vocealuga.model.entity.enums.StatusLocacao;
import br.cefet.vocealuga.model.entity.enums.StatusReserva;
import br.cefet.vocealuga.model.entity.enums.TipoOcorrencia;
import br.cefet.vocealuga.model.factory.DAOFactory;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Desistência ou não comparecimento do cliente na retirada.
 * <p>
 * Implementa o diagrama de atividades 06 e os requisitos RF19, RF39 e RF40.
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
     * @param daos          fábrica de DAOs
     * @param relogio       relógio de referência
     * @param sessao        sessão do usuário autenticado
     * @param calculoTarifa cálculos de tarifa
     */
    public NaoComparecimentoModel(DAOFactory daos, Clock relogio, Sessao sessao, CalculoTarifaModel calculoTarifa) {
        super(daos, relogio, sessao);
        this.calculoTarifa = calculoTarifa;
    }

    /**
     * Rotina de verificação de não comparecimentos (RF19, RF39, RF40; diagrama 06).
     * <p>
     * Examina as reservas alocadas cuja retirada passou há mais que a tolerância
     * configurada e aplica a regra de cada uma. Reservas ainda dentro da tolerância
     * continuam aguardando a retirada.
     *
     * @return relatório com uma linha por reserva tratada
     */
    public RelatorioRotina verificarNaoComparecimentos() {
        RelatorioRotina relatorio = new RelatorioRotina("Verificação de não comparecimento");
        int tolerancia = parametros.inteiro(Parametros.TOLERANCIA_NAO_COMPARECIMENTO_MIN);
        List<Reserva> alocadas = daos.getReservaDAO().listarPorStatus(StatusReserva.ALOCADA);
        for (Reserva reserva : alocadas) {
            if (toleranciaEsgotada(reserva, tolerancia) && !retirada(reserva)) {
                relatorio.adicionar(tratar(reserva));
            }
        }
        notificarObservadores();
        return relatorio;
    }

    /**
     * Registra manualmente o não comparecimento do cliente de uma reserva, com as
     * mesmas regras da rotina (RF19, RF39, RF40).
     *
     * @param reservaId reserva alocada
     * @return descrição do que foi feito
     */
    public String registrarNaoComparecimento(Long reservaId) {
        Reserva reserva = daos.getReservaDAO().buscarPorId(exigir(reservaId, "a reserva"))
                .orElseThrow(() -> new RegraNegocioException("Reserva não encontrada."));
        if (reserva.getStatus() != StatusReserva.ALOCADA) {
            throw new RegraNegocioException("Só é possível registrar não comparecimento de reserva alocada (situação: "
                    + reserva.getStatus() + ").");
        }
        int tolerancia = parametros.inteiro(Parametros.TOLERANCIA_NAO_COMPARECIMENTO_MIN);
        if (!toleranciaEsgotada(reserva, tolerancia)) {
            throw new RegraNegocioException("A reserva continua aguardando a retirada: a tolerância de " + tolerancia
                    + " minutos após " + reserva.getRetiradaPrevista().format(FORMATO_DATA_HORA) + " ainda não terminou.");
        }
        if (retirada(reserva)) {
            throw new RegraNegocioException("O carro desta reserva já foi retirado.");
        }
        if (aguardaFimDoDia(reserva)) {
            throw new RegraNegocioException("Reserva garantida por cartão: o carro permanece reservado até o fim do dia (RF40).");
        }
        String resultado = tratar(reserva);
        notificarObservadores();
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
            encerrar(reserva, "Cliente não compareceu para a retirada prevista em "
                    + reserva.getRetiradaPrevista().format(FORMATO_DATA_HORA) + ". Carro liberado para locação imediata.");
            return "Reserva #" + reserva.getId() + ": não comparecimento; carro liberado para locação imediata.";
        }
        if (aguardaFimDoDia(reserva)) {
            return "Reserva #" + reserva.getId() + ": garantida por cartão; carro mantido reservado até o fim do dia.";
        }
        String cobranca = cobrarDiaria(reserva);
        encerrar(reserva, "Carro não retirado até o fim do dia da retirada prevista em "
                + reserva.getRetiradaPrevista().format(FORMATO_DATA_HORA) + ". " + cobranca);
        return "Reserva #" + reserva.getId() + ": não retirada até o fim do dia; " + cobranca;
    }

    /**
     * Cobra uma diária do grupo reservado em um cartão do cliente (RF40). Sem
     * cartão ou com a cobrança negada, registra ocorrência de pagamento.
     *
     * @param reserva reserva garantida não retirada
     * @return descrição do resultado da cobrança
     */
    private String cobrarDiaria(Reserva reserva) {
        GrupoCarro grupo = daos.getGrupoCarroDAO().buscarPorId(reserva.getGrupoCarroId())
                .orElseThrow(() -> new RegraNegocioException("Grupo de carro da reserva não encontrado."));
        LocalDateTime inicio = reserva.getRetiradaPrevista();
        BigDecimal valor = calculoTarifa.calcularValorBasico(grupo, inicio, inicio.plusDays(1));
        Optional<CartaoCredito> cartao = cartaoParaCobranca(reserva);
        RespostaOperadora resposta = cartao
                .map(c -> daos.getOperadoraCartaoDAO().cobrar(c, valor, "Não comparecimento - reserva #" + reserva.getId()))
                .orElse(null);
        if (resposta != null && resposta.aprovada()) {
            String descricao = "Cobrada uma diária de R$ " + valor + " no cartão " + cartao.get()
                    + " (código " + resposta.codigoReferencia() + ").";
            emTransacao(() -> auditar("COBRANCA_NAO_COMPARECIMENTO", "reserva", reserva.getId(), descricao));
            return descricao;
        }
        String falha = resposta == null
                ? "Cobrança de uma diária de R$ " + valor + " não realizada: cliente sem cartão cadastrado."
                : "Cobrança de uma diária de R$ " + valor + " negada pela operadora (" + resposta.mensagem() + ").";
        emTransacao(() -> {
            registrarOcorrencia(reserva.getClienteId(), null, TipoOcorrencia.PAGAMENTO, falha);
            auditar("COBRANCA_NAO_COMPARECIMENTO_FALHOU", "reserva", reserva.getId(), falha);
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
        Optional<CartaoCredito> doContrato = daos.getLocacaoDAO().buscarPorReserva(reserva.getId())
                .flatMap(locacao -> daos.getContratoDAO().buscarPorLocacao(locacao.getId()))
                .flatMap(contrato -> daos.getCartaoCreditoDAO().buscarPorId(contrato.getCartaoGarantiaId()));
        if (doContrato.isPresent()) {
            return doContrato;
        }
        return daos.getCartaoCreditoDAO().listarPorCliente(reserva.getClienteId()).stream().findFirst();
    }

    /**
     * Encerra a reserva como não comparecimento: cancela a alocação e a locação
     * programada, se houver, libera o carro e registra a ocorrência no histórico (RF19).
     *
     * @param reserva   reserva
     * @param descricao descrição da ocorrência
     */
    private void encerrar(Reserva reserva, String descricao) {
        emTransacao(() -> {
            reserva.setStatus(StatusReserva.NAO_COMPARECEU);
            daos.getReservaDAO().atualizar(reserva);
            Long carroId = null;
            Optional<AlocacaoReserva> alocacao = daos.getAlocacaoReservaDAO().buscarAtivaPorReserva(reserva.getId());
            if (alocacao.isPresent()) {
                alocacao.get().setStatus(StatusAlocacao.CANCELADA);
                daos.getAlocacaoReservaDAO().atualizar(alocacao.get());
                carroId = alocacao.get().getCarroId();
            }
            Long locacaoId = null;
            Optional<Locacao> locacao = daos.getLocacaoDAO().buscarPorReserva(reserva.getId());
            if (locacao.isPresent() && locacao.get().getStatus() == StatusLocacao.PROGRAMADA) {
                locacaoId = locacao.get().getId();
                carroId = carroId != null ? carroId : locacao.get().getCarroId();
                locacao.get().setStatus(StatusLocacao.CANCELADA);
                daos.getLocacaoDAO().atualizar(locacao.get());
                Optional<Contrato> contrato = daos.getContratoDAO().buscarPorLocacao(locacaoId);
                if (contrato.isPresent()) {
                    contrato.get().setStatus(StatusContrato.CANCELADO);
                    daos.getContratoDAO().atualizar(contrato.get());
                }
            }
            if (carroId != null) {
                liberarCarro(carroId);
            }
            registrarOcorrencia(reserva.getClienteId(), locacaoId, TipoOcorrencia.NAO_COMPARECIMENTO, descricao);
            auditar("NAO_COMPARECIMENTO", "reserva", reserva.getId(), descricao);
        });
    }

    /**
     * Devolve à disponibilidade o carro que estava reservado.
     *
     * @param carroId carro
     */
    private void liberarCarro(Long carroId) {
        Optional<Carro> carro = daos.getCarroDAO().buscarPorId(carroId);
        if (carro.isPresent() && carro.get().getStatus() == StatusCarro.RESERVADO) {
            carro.get().setStatus(StatusCarro.DISPONIVEL);
            daos.getCarroDAO().atualizar(carro.get());
        }
    }

    /**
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
        ocorrencia.setDataHora(agora());
        daos.getOcorrenciaClienteDAO().inserir(ocorrencia);
    }

    /**
     * @param reserva    reserva
     * @param tolerancia minutos de tolerância
     * @return {@code true} se o cliente não apareceu depois da tolerância
     */
    private boolean toleranciaEsgotada(Reserva reserva, int tolerancia) {
        return agora().isAfter(reserva.getRetiradaPrevista().plusMinutes(tolerancia));
    }

    /**
     * @param reserva reserva
     * @return {@code true} se a locação da reserva já está em andamento
     */
    private boolean retirada(Reserva reserva) {
        return daos.getLocacaoDAO().buscarPorReserva(reserva.getId())
                .map(locacao -> locacao.getStatus() == StatusLocacao.EM_ANDAMENTO)
                .orElse(false);
    }

    /**
     * @param reserva reserva
     * @return {@code true} se a reserva é garantida por cartão e o dia da retirada ainda não terminou
     */
    private boolean aguardaFimDoDia(Reserva reserva) {
        return Boolean.TRUE.equals(reserva.getGarantidaCartao())
                && !hoje().isAfter(reserva.getRetiradaPrevista().toLocalDate());
    }
}
