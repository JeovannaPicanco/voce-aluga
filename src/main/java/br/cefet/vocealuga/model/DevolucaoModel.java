package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.dao.RespostaOperadora;
import br.cefet.vocealuga.model.entity.Carro;
import br.cefet.vocealuga.model.entity.CartaoCredito;
import br.cefet.vocealuga.model.entity.Contrato;
import br.cefet.vocealuga.model.entity.EstacaoServico;
import br.cefet.vocealuga.model.entity.Filial;
import br.cefet.vocealuga.model.entity.GrupoCarro;
import br.cefet.vocealuga.model.entity.Locacao;
import br.cefet.vocealuga.model.entity.Manutencao;
import br.cefet.vocealuga.model.entity.NotaFiscal;
import br.cefet.vocealuga.model.entity.NotaFiscalItem;
import br.cefet.vocealuga.model.entity.OcorrenciaCliente;
import br.cefet.vocealuga.model.entity.Pagamento;
import br.cefet.vocealuga.model.entity.TransferenciaCarro;
import br.cefet.vocealuga.model.entity.VistoriaCarro;
import br.cefet.vocealuga.model.entity.enums.FormaPagamento;
import br.cefet.vocealuga.model.entity.enums.OrigemCarro;
import br.cefet.vocealuga.model.entity.enums.StatusCarro;
import br.cefet.vocealuga.model.entity.enums.StatusLocacao;
import br.cefet.vocealuga.model.entity.enums.StatusManutencao;
import br.cefet.vocealuga.model.entity.enums.StatusNotaFiscal;
import br.cefet.vocealuga.model.entity.enums.StatusPagamento;
import br.cefet.vocealuga.model.entity.enums.TipoItemNotaFiscal;
import br.cefet.vocealuga.model.entity.enums.TipoManutencao;
import br.cefet.vocealuga.model.entity.enums.TipoOcorrencia;
import br.cefet.vocealuga.model.entity.enums.TipoTransferencia;
import br.cefet.vocealuga.model.entity.enums.TipoVistoria;
import br.cefet.vocealuga.model.factory.DAOFactory;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Retorno do carro e cálculo da cobrança final da locação.
 * <p>
 * Implementa o diagrama de atividades 07 (Retorno do Carro) até a emissão da
 * nota fiscal; o pagamento é tratado por {@link PagamentoModel}. Cobre RF05,
 * RF06, RF20, RF21, RF22, RF25, RF32, RF33, RF35, RF36, RF45, RF46 e RF47 e as
 * regras RN12, RN13, RN14, RN28, RN35, RN36 e RN37.
 */
public class DevolucaoModel extends ModeloBase {

    /** Horário de início dos consertos agendados. */
    private static final LocalTime INICIO_EXPEDIENTE_OFICINA = LocalTime.of(8, 0);

    /** Cálculos de tarifa da cobrança. */
    private final CalculoTarifaModel calculoTarifa;

    /**
     * @param daos          fábrica de DAOs
     * @param relogio       relógio de referência
     * @param sessao        sessão do usuário autenticado
     * @param calculoTarifa cálculos de tarifa, multa, taxa e imposto
     */
    public DevolucaoModel(DAOFactory daos, Clock relogio, Sessao sessao, CalculoTarifaModel calculoTarifa) {
        super(daos, relogio, sessao);
        this.calculoTarifa = calculoTarifa;
    }

    /**
     * Lista as locações em andamento cujo carro ainda não foi devolvido.
     *
     * @return locações com cliente, carro e situação de atraso
     */
    public List<LocacaoEmCurso> listarLocacoesEmAndamento() {
        LocalDateTime agora = agora();
        return daos.getLocacaoDAO().listarPorStatus(StatusLocacao.EM_ANDAMENTO).stream()
                .filter(l -> l.getDevolucaoReal() == null)
                .map(l -> LocacaoEmCurso.montar(daos, l, agora))
                .toList();
    }

    /**
     * @return filiais ativas, que podem receber o carro (RN35)
     */
    public List<Filial> listarFiliais() {
        return daos.getFilialDAO().listarTodos().stream()
                .filter(f -> Boolean.TRUE.equals(f.getAtiva()))
                .toList();
    }

    /**
     * Calcula a cobrança da devolução sem gravar nada, para conferência do agente.
     *
     * @param dados dados do retorno
     * @return itens e total que seriam cobrados
     */
    public ResumoDevolucao simularCobranca(DadosDevolucao dados) {
        Locacao locacao = buscarLocacaoAtiva(dados.locacaoId());
        LocalDateTime retorno = validar(locacao, dados);
        List<ItemCobranca> itens = calcularItens(locacao, dados, retorno);
        return new ResumoDevolucao(locacao.getId(), null, null, itens, somar(itens), List.of());
    }

    /**
     * Registra o retorno do carro (diagrama 07).
     * <p>
     * Grava data, filial e quilometragem do retorno, atualiza o carro, transfere a
     * propriedade quando ele volta a outra filial (RN13), agenda o conserto em caso
     * de dano (RF36), registra a vistoria e emite a nota fiscal com as parcelas
     * da cobrança. A locação continua em andamento até ser paga.
     *
     * @param dados dados do retorno
     * @return itens cobrados, total e avisos
     */
    public ResumoDevolucao registrarDevolucao(DadosDevolucao dados) {
        Locacao locacao = buscarLocacaoAtiva(dados.locacaoId());
        LocalDateTime retorno = validar(locacao, dados);
        if (daos.getNotaFiscalDAO().buscarPorLocacao(locacao.getId()).isPresent()) {
            throw new RegraNegocioException("Já existe nota fiscal emitida para esta locação.");
        }
        Contrato contrato = daos.getContratoDAO().buscarPorLocacao(locacao.getId())
                .orElseThrow(() -> new RegraNegocioException("Contrato da locação não encontrado."));
        Carro carro = daos.getCarroDAO().buscarPorId(locacao.getCarroId())
                .orElseThrow(() -> new RegraNegocioException("Carro da locação não encontrado."));
        List<ItemCobranca> itens = calcularItens(locacao, dados, retorno);
        BigDecimal total = somar(itens);
        List<String> avisos = new ArrayList<>();

        ResumoDevolucao resumo = emTransacao(() -> {
            locacao.setDevolucaoReal(retorno);
            locacao.setFilialDevolucaoRealId(dados.filialRetornoId());
            locacao.setKmRetorno(dados.kmRetorno());
            daos.getLocacaoDAO().atualizar(locacao);

            atualizarCarro(carro, locacao, dados, retorno, avisos);
            registrarVistoria(locacao, dados, retorno);
            NotaFiscal nota = emitirNotaFiscal(locacao, itens, total);
            if (cobraDano(dados)) {
                notificarCartaoSobreDano(contrato, locacao, nota, dados.valorDano(), avisos);
            }
            if (dados.acidente() != null && !dados.acidente().isBlank()) {
                registrarOcorrencia(contrato.getClientePrincipalId(), locacao.getId(), TipoOcorrencia.ACIDENTE,
                        dados.acidente().trim());
            }
            auditar("DEVOLUCAO_CARRO", "locacao", locacao.getId(),
                    "Filial " + dados.filialRetornoId() + ", km " + dados.kmRetorno() + ", total " + total
                            + ", nota " + nota.getNumero());
            return new ResumoDevolucao(locacao.getId(), nota.getId(), nota.getNumero(), itens, total, avisos);
        });
        notificarObservadores();
        return resumo;
    }

    /**
     * Busca a locação e confirma que ela está ativa e ainda sem devolução registrada.
     *
     * @param locacaoId locação
     * @return a locação
     */
    private Locacao buscarLocacaoAtiva(Long locacaoId) {
        exigir(locacaoId, "a locação");
        Locacao locacao = daos.getLocacaoDAO().buscarPorId(locacaoId)
                .orElseThrow(() -> new RegraNegocioException("Locação não encontrada."));
        if (locacao.getStatus() != StatusLocacao.EM_ANDAMENTO) {
            throw new RegraNegocioException("Não existe locação ativa com este número.");
        }
        if (locacao.getDevolucaoReal() != null) {
            throw new RegraNegocioException("A devolução desta locação já foi registrada; falta apenas o pagamento.");
        }
        return locacao;
    }

    /**
     * Valida os dados do retorno (RN14, RN35, RF32, RF35).
     *
     * @param locacao locação ativa
     * @param dados   dados informados
     * @return momento do retorno a considerar
     */
    private LocalDateTime validar(Locacao locacao, DadosDevolucao dados) {
        exigir(dados.filialRetornoId(), "a filial de retorno");
        Filial filial = daos.getFilialDAO().buscarPorId(dados.filialRetornoId())
                .orElseThrow(() -> new RegraNegocioException("Filial de retorno não encontrada."));
        if (!Boolean.TRUE.equals(filial.getAtiva())) {
            throw new RegraNegocioException("A filial de retorno não está ativa.");
        }
        LocalDateTime retorno = dados.dataHoraRetorno() == null ? agora() : dados.dataHoraRetorno().truncatedTo(ChronoUnit.SECONDS);
        LocalDateTime inicio = inicioDaLocacao(locacao);
        if (!retorno.isAfter(inicio)) {
            throw new RegraNegocioException("A data de retorno deve ser posterior à retirada do carro.");
        }
        if (retorno.isAfter(agora())) {
            throw new RegraNegocioException("A data de retorno não pode estar no futuro.");
        }
        exigir(dados.kmRetorno(), "a quilometragem de retorno");
        if (locacao.getKmSaida() != null && dados.kmRetorno() < locacao.getKmSaida()) {
            throw new RegraNegocioException("A quilometragem de retorno (" + dados.kmRetorno()
                    + ") não pode ser menor que a de saída (" + locacao.getKmSaida() + ").");
        }
        exigirTexto(dados.condicoes(), "as condições do carro verificadas na vistoria");
        if (dados.clienteResponsavel() && !dados.danoComReparo()) {
            throw new RegraNegocioException("Indique o dano que exige reparo antes de atribuir a responsabilidade ao cliente.");
        }
        if (cobraDano(dados) && !positivo(dados.valorDano())) {
            throw new RegraNegocioException("Informe o valor estimado do dano.");
        }
        if (!dados.tanqueCheio() && !positivo(dados.valorCombustivel())) {
            throw new RegraNegocioException("Informe o valor do combustível a cobrar, ou marque o tanque como cheio.");
        }
        return retorno;
    }

    /**
     * Calcula as parcelas da cobrança final.
     * <p>
     * Devolução antecipada recalcula as diárias pelo período efetivo (RN37);
     * devolução atrasada cobra as diárias previstas e a multa de atraso (RN12).
     * Somam-se a taxa de retorno fora de ponto quando o carro volta a uma filial
     * diferente da retirada (RN28), o dano de responsabilidade
     * do cliente (RN36), o combustível e, por fim, o imposto.
     *
     * @param locacao locação devolvida
     * @param dados   dados do retorno
     * @param retorno momento do retorno
     * @return parcelas da cobrança, com o imposto por último
     */
    private List<ItemCobranca> calcularItens(Locacao locacao, DadosDevolucao dados, LocalDateTime retorno) {
        GrupoCarro grupo = calculoTarifa.obterGrupoTarifado(locacao);
        LocalDateTime inicio = inicioDaLocacao(locacao);
        List<ItemCobranca> itens = new ArrayList<>();
        boolean antecipada = retorno.isBefore(locacao.getDevolucaoPrevista());
        LocalDateTime fimCobrado = antecipada ? retorno : locacao.getDevolucaoPrevista();
        int diarias = calculoTarifa.calcularDiarias(inicio, fimCobrado);
        itens.add(new ItemCobranca(TipoItemNotaFiscal.DIARIA,
                diarias + " diária(s) do grupo " + grupo.getCodigo() + (antecipada ? " (devolução antecipada)" : ""),
                calculoTarifa.calcularValorBasico(grupo, inicio, fimCobrado), true));
        BigDecimal multa = calculoTarifa.calcularMultaAtraso(grupo, locacao.getDevolucaoPrevista(), retorno);
        if (multa.signum() > 0) {
            itens.add(new ItemCobranca(TipoItemNotaFiscal.ATRASO, "Atraso na devolução", multa, false));
        }
        if (!Objects.equals(dados.filialRetornoId(), locacao.getFilialRetiradaId())) {
            itens.add(new ItemCobranca(TipoItemNotaFiscal.RETORNO_FORA_PONTO, "Devolução em filial diferente da retirada",
                    calculoTarifa.taxaRetornoForaDePonto(), false));
        }
        if (!dados.tanqueCheio()) {
            itens.add(new ItemCobranca(TipoItemNotaFiscal.COMBUSTIVEL, "Complemento de combustível",
                    moeda(dados.valorCombustivel()), false));
        }
        BigDecimal tributavel = somar(itens);
        if (cobraDano(dados)) {
            itens.add(new ItemCobranca(TipoItemNotaFiscal.DANO, "Dano ao veículo de responsabilidade do cliente",
                    moeda(dados.valorDano()), false));
        }
        itens.add(new ItemCobranca(TipoItemNotaFiscal.IMPOSTO, "Impostos", calculoTarifa.calcularImposto(tributavel), false));
        return itens;
    }

    /**
     * Atualiza quilometragem, filial, propriedade e situação do carro devolvido.
     * <p>
     * Carro próprio passa a estar na filial de retorno e, se ela não for a
     * proprietária, a propriedade é transferida (RN13). Com dano que exige reparo,
     * o carro fica indisponível e o conserto é agendado (RF36). Carro de
     * concorrente é devolvido à locadora externa e deixa de estar disponível.
     *
     * @param carro   carro da locação
     * @param locacao locação devolvida
     * @param dados   dados do retorno
     * @param retorno momento do retorno
     * @param avisos  lista que recebe os avisos ao agente
     */
    private void atualizarCarro(Carro carro, Locacao locacao, DadosDevolucao dados, LocalDateTime retorno, List<String> avisos) {
        carro.setQuilometragemAtual(dados.kmRetorno());
        if (carro.getOrigem() == OrigemCarro.CONCORRENTE) {
            carro.setFilialPresencaId(null);
            carro.setStatus(StatusCarro.INDISPONIVEL);
            daos.getCarroDAO().atualizar(carro);
            avisos.add("Carro de concorrente: devolver à locadora externa.");
            return;
        }
        carro.setFilialPresencaId(dados.filialRetornoId());
        if (!Objects.equals(carro.getFilialProprietariaId(), dados.filialRetornoId())) {
            transferirPropriedade(carro, dados.filialRetornoId(), retorno);
            avisos.add("Propriedade do carro transferida para a filial de retorno.");
        }
        if (dados.danoComReparo()) {
            carro.setStatus(StatusCarro.INDISPONIVEL);
            agendarConserto(carro, dados.filialRetornoId(), retorno, avisos);
        } else {
            carro.setStatus(StatusCarro.DISPONIVEL);
        }
        daos.getCarroDAO().atualizar(carro);
    }

    /**
     * Registra a transferência de propriedade por devolução em outra filial (RN13, RF05, RF06).
     *
     * @param carro         carro próprio
     * @param filialDestino filial de retorno, nova proprietária
     * @param quando        momento da devolução
     */
    private void transferirPropriedade(Carro carro, Long filialDestino, LocalDateTime quando) {
        TransferenciaCarro transferencia = new TransferenciaCarro();
        transferencia.setCarroId(carro.getId());
        transferencia.setFilialOrigemId(carro.getFilialProprietariaId());
        transferencia.setFilialDestinoId(filialDestino);
        transferencia.setTipo(TipoTransferencia.DEVOLUCAO_OUTRA_FILIAL);
        transferencia.setOcorridaEm(quando);
        daos.getTransferenciaCarroDAO().inserir(transferencia);
        carro.setFilialProprietariaId(filialDestino);
    }

    /**
     * Agenda o conserto do carro em uma estação ativa que atende a filial de retorno (RF36).
     *
     * @param carro    carro danificado
     * @param filialId filial de retorno
     * @param retorno  momento da devolução
     * @param avisos   lista que recebe os avisos ao agente
     */
    private void agendarConserto(Carro carro, Long filialId, LocalDateTime retorno, List<String> avisos) {
        List<EstacaoServico> estacoes = daos.getEstacaoServicoDAO().listarAtivasQueAtendemFilial(filialId);
        if (estacoes.isEmpty()) {
            avisos.add("Nenhuma estação de serviço ativa atende a filial de retorno: agende o conserto na tela de manutenção.");
            return;
        }
        Manutencao conserto = new Manutencao();
        conserto.setCarroId(carro.getId());
        conserto.setEstacaoServicoId(estacoes.get(0).getId());
        conserto.setTipo(TipoManutencao.CONSERTO);
        conserto.setStatus(StatusManutencao.AGENDADA);
        conserto.setInicioPrevisto(retorno.toLocalDate().plusDays(1).atTime(INICIO_EXPEDIENTE_OFICINA));
        conserto.setFimPrevisto(conserto.getInicioPrevisto().plusDays(1));
        daos.getManutencaoDAO().inserir(conserto);
        avisos.add("Conserto agendado em " + estacoes.get(0).getNome() + "; carro indisponível até o reparo.");
    }

    /**
     * Registra a vistoria de devolução feita pelo funcionário da sessão (RF35).
     *
     * @param locacao locação devolvida
     * @param dados   dados do retorno
     * @param retorno momento da devolução
     */
    private void registrarVistoria(Locacao locacao, DadosDevolucao dados, LocalDateTime retorno) {
        StringBuilder condicoes = new StringBuilder(dados.condicoes().trim());
        condicoes.append("\nCombustível: ").append(dados.tanqueCheio() ? "tanque cheio" : "abaixo do cheio");
        if (dados.danoComReparo()) {
            condicoes.append("\nDano com necessidade de reparo")
                    .append(dados.clienteResponsavel() ? " (responsabilidade do cliente)" : "");
        }
        VistoriaCarro vistoria = new VistoriaCarro();
        vistoria.setLocacaoId(locacao.getId());
        vistoria.setCarroId(locacao.getCarroId());
        vistoria.setFuncionarioId(sessao.getUsuarioId());
        vistoria.setTipo(TipoVistoria.DEVOLUCAO);
        vistoria.setRealizadaEm(retorno);
        vistoria.setCondicoes(condicoes.toString());
        vistoria.setAprovada(!dados.danoComReparo());
        daos.getVistoriaCarroDAO().inserir(vistoria);
    }

    /**
     * Emite a nota fiscal da locação com uma linha por parcela (RF33).
     *
     * @param locacao locação devolvida
     * @param itens   parcelas calculadas
     * @param total   soma das parcelas
     * @return nota emitida, com número
     */
    private NotaFiscal emitirNotaFiscal(Locacao locacao, List<ItemCobranca> itens, BigDecimal total) {
        NotaFiscal nota = new NotaFiscal();
        nota.setLocacaoId(locacao.getId());
        nota.setEmitidaEm(agora());
        nota.setValorTotal(total);
        nota.setStatus(StatusNotaFiscal.EMITIDA);
        nota.setId(daos.getNotaFiscalDAO().inserir(nota));
        nota.setNumero(String.format("NF-%d%06d", hoje().getYear(), nota.getId()));
        daos.getNotaFiscalDAO().atualizar(nota);
        for (ItemCobranca item : itens) {
            NotaFiscalItem linha = new NotaFiscalItem();
            linha.setNotaFiscalId(nota.getId());
            linha.setTipo(item.tipo());
            linha.setDescricao(item.descricao());
            linha.setValor(item.valor());
            linha.setElegivelPontos(item.elegivelPontos());
            daos.getNotaFiscalItemDAO().inserir(linha);
        }
        return nota;
    }

    /**
     * Lança no cartão garantidor a cobrança do dano de responsabilidade do cliente (RN36, RF46).
     * <p>
     * Aprovada, a cobrança é registrada como pagamento da nota. Recusada, o item
     * permanece em aberto e o problema vai para o histórico do cliente (RF24).
     *
     * @param contrato contrato com o cartão garantidor
     * @param locacao  locação devolvida
     * @param nota     nota fiscal emitida
     * @param valor    valor do dano
     * @param avisos   lista que recebe os avisos ao agente
     */
    private void notificarCartaoSobreDano(Contrato contrato, Locacao locacao, NotaFiscal nota, BigDecimal valor,
                                          List<String> avisos) {
        CartaoCredito cartao = daos.getCartaoCreditoDAO().buscarPorId(contrato.getCartaoGarantiaId())
                .orElseThrow(() -> new RegraNegocioException("Cartão garantidor do contrato não encontrado."));
        BigDecimal cobrado = moeda(valor);
        RespostaOperadora resposta = daos.getOperadoraCartaoDAO()
                .cobrar(cartao, cobrado, "Dano ao veículo - locação " + locacao.getId());
        if (resposta.aprovada()) {
            Pagamento pagamento = new Pagamento();
            pagamento.setNotaFiscalId(nota.getId());
            pagamento.setClienteId(contrato.getClientePrincipalId());
            pagamento.setCartaoCreditoId(cartao.getId());
            pagamento.setForma(FormaPagamento.CARTAO_CREDITO);
            pagamento.setValor(cobrado);
            pagamento.setPagoEm(agora());
            pagamento.setStatus(StatusPagamento.CONFIRMADO);
            daos.getPagamentoDAO().inserir(pagamento);
            avisos.add("Dano cobrado no cartão garantidor (" + cartao + ").");
        } else {
            registrarOcorrencia(contrato.getClientePrincipalId(), locacao.getId(), TipoOcorrencia.PAGAMENTO,
                    "Cobrança do dano no cartão garantidor recusada: " + resposta.mensagem());
            avisos.add("A operadora recusou a cobrança do dano no cartão garantidor; o valor permanece em aberto.");
        }
    }

    /**
     * Grava uma ocorrência no histórico do cliente.
     *
     * @param clienteId cliente
     * @param locacaoId locação relacionada
     * @param tipo      classe da ocorrência
     * @param descricao descrição do fato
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
     * @param locacao locação
     * @return retirada efetiva, ou a prevista se a efetiva não estiver registrada
     */
    private static LocalDateTime inicioDaLocacao(Locacao locacao) {
        return locacao.getRetiradaReal() != null ? locacao.getRetiradaReal() : locacao.getRetiradaPrevista();
    }

    /**
     * @param dados dados do retorno
     * @return {@code true} se há dano com reparo pelo qual o cliente responde
     */
    private static boolean cobraDano(DadosDevolucao dados) {
        return dados.danoComReparo() && dados.clienteResponsavel();
    }

    /**
     * @param valor valor informado
     * @return {@code true} se o valor existe e é maior que zero
     */
    private static boolean positivo(BigDecimal valor) {
        return valor != null && valor.signum() > 0;
    }

    /**
     * @param valor valor monetário
     * @return valor com duas casas decimais
     */
    private static BigDecimal moeda(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * @param itens parcelas
     * @return soma dos valores das parcelas
     */
    private static BigDecimal somar(List<ItemCobranca> itens) {
        return itens.stream().map(ItemCobranca::valor).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
    }
}
