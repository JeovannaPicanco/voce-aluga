package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.data.factory.DAOFactory;
import br.cefet.vocealuga.model.dto.admin.Filial;
import br.cefet.vocealuga.model.dto.admin.FilialGrupoCota;
import br.cefet.vocealuga.model.dto.enums.OrigemCarro;
import br.cefet.vocealuga.model.dto.enums.StatusCarro;
import br.cefet.vocealuga.model.dto.enums.StatusManutencao;
import br.cefet.vocealuga.model.dto.enums.StatusSolicitacaoCarro;
import br.cefet.vocealuga.model.dto.enums.TipoTransferencia;
import br.cefet.vocealuga.model.dto.fleet.AtendimentoSolicitacaoCarro;
import br.cefet.vocealuga.model.dto.fleet.Carro;
import br.cefet.vocealuga.model.dto.fleet.CompraCarro;
import br.cefet.vocealuga.model.dto.fleet.GrupoCarro;
import br.cefet.vocealuga.model.dto.fleet.Manutencao;
import br.cefet.vocealuga.model.dto.fleet.ModeloCarro;
import br.cefet.vocealuga.model.dto.fleet.SolicitacaoCarro;
import br.cefet.vocealuga.model.dto.fleet.TransferenciaCarro;
import br.cefet.vocealuga.model.dto.fleet.VendaCarro;
import br.cefet.vocealuga.model.dto.operation.AnaliseCotaGrupo;
import br.cefet.vocealuga.model.dto.operation.AnaliseVendaCarro;
import br.cefet.vocealuga.model.dto.operation.CarroFrota;
import br.cefet.vocealuga.model.shared.Parametros;
import br.cefet.vocealuga.model.shared.RegraNegocioException;
import br.cefet.vocealuga.model.shared.Sessao;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Gestão da frota pelo gerente: consulta, disponibilidade manual, solicitação e
 * transferência de carros entre filiais, compra, venda e controle de cota.
 */
public class FrotaModel extends ModeloBase {

    /** Horizonte usado para procurar compromissos futuros de um carro. */
    private static final long ANOS_HORIZONTE_COMPROMISSOS = 50;
    /** Situações em que o gerente pode alterar a disponibilidade manualmente. */
    private static final EnumSet<StatusCarro> STATUS_MANUAIS = EnumSet.of(StatusCarro.DISPONIVEL, StatusCarro.INDISPONIVEL);

    /**
     * Cria o Model com a fábrica de DAOs, o relógio e a sessão informados.
     *
     * @param daos    fábrica de DAOs
     * @param relogio relógio de referência
     * @param sessao  sessão do usuário autenticado
     */
    public FrotaModel(DAOFactory daos, Clock relogio, Sessao sessao) {
        super(daos, relogio, sessao);
    }

    /**
     * Consulta a frota com modelo, grupo, placa, quilometragem, situação e filiais
     *.
     *
     * @param filialId filial proprietária ou de presença; nula aceita qualquer filial
     * @param grupoId  grupo do carro; nulo aceita qualquer grupo
     * @param status   situação do carro; nula aceita qualquer situação
     * @return carros que atendem aos filtros
     */
    public List<CarroFrota> consultarFrota(Long filialId, Long grupoId, StatusCarro status) {
        Map<Long, ModeloCarro> modelos = porId(this.daos.getModeloCarroDAO().listarTodos(), ModeloCarro::getId);
        Map<Long, GrupoCarro> grupos = porId(this.daos.getGrupoCarroDAO().listarTodos(), GrupoCarro::getId);
        Map<Long, Filial> filiais = porId(this.daos.getFilialDAO().listarTodos(), Filial::getId);
        List<CarroFrota> resultado = new ArrayList<>();
        for (Carro carro : this.daos.getCarroDAO().listarTodos()) {
            ModeloCarro modelo = modelos.get(carro.getModeloCarroId());
            GrupoCarro grupo = modelo == null ? null : grupos.get(modelo.getGrupoCarroId());
            if (filialId != null && !filialId.equals(carro.getFilialProprietariaId())
                    && !filialId.equals(carro.getFilialPresencaId())) {
                continue;
            }
            if (grupoId != null && (grupo == null || !grupoId.equals(grupo.getId()))) {
                continue;
            }
            if (status != null && carro.getStatus() != status) {
                continue;
            }
            resultado.add(new CarroFrota(carro, modelo, grupo, nomeFilial(filiais, carro.getFilialProprietariaId()),
                    nomeFilial(filiais, carro.getFilialPresencaId())));
        }
        return resultado;
    }

    /**
     * Altera manualmente a disponibilidade de um carro, apenas entre "disponível" e
     * "indisponível". As demais situações são controladas pelas operações
     * de reserva, locação, manutenção e venda.
     *
     * @param carroId    carro
     * @param novoStatus {@link StatusCarro#DISPONIVEL} ou {@link StatusCarro#INDISPONIVEL}
     */
    public void alterarDisponibilidade(Long carroId, StatusCarro novoStatus) {
        this.exigirGerente("alterar a disponibilidade de carros");
        exigir(novoStatus, "a nova situação");
        if (!STATUS_MANUAIS.contains(novoStatus)) {
            throw new RegraNegocioException("A disponibilidade manual só pode ser \"Disponível\" ou \"Indisponível\".");
        }
        Carro carro = this.buscarCarro(carroId);
        if (!STATUS_MANUAIS.contains(carro.getStatus())) {
            throw new RegraNegocioException("O carro " + carro + " está \"" + carro.getStatus()
                    + "\" e sua situação é controlada pela operação correspondente.");
        }
        if (carro.getStatus() == novoStatus) {
            return;
        }
        StatusCarro anterior = carro.getStatus();
        carro.setStatus(novoStatus);
        this.emTransacao(() -> {
            this.daos.getCarroDAO().atualizar(carro);
            this.auditar("ALTERACAO_DISPONIBILIDADE", "carro", carro.getId(), anterior + " para " + novoStatus);
        });
        this.notificarObservadores();
    }

    /**
     * Registra a solicitação de carros de um grupo pela filial do gerente.
     *
     * @param grupoId       grupo necessário
     * @param quantidade    número de carros
     * @param justificativa motivo da necessidade
     * @return solicitação registrada
     */
    public SolicitacaoCarro solicitarCarros(Long grupoId, Integer quantidade, String justificativa) {
        this.exigirGerente("solicitar carros a outras filiais");
        exigir(grupoId, "o grupo");
        exigir(quantidade, "a quantidade");
        if (quantidade <= 0) {
            throw new RegraNegocioException("A quantidade solicitada deve ser maior que zero.");
        }
        GrupoCarro grupo = this.daos.getGrupoCarroDAO().buscarPorId(grupoId)
                .orElseThrow(() -> new RegraNegocioException("Grupo não encontrado."));
        SolicitacaoCarro solicitacao = new SolicitacaoCarro();
        solicitacao.setFilialSolicitanteId(this.sessao.getFilialId());
        solicitacao.setGrupoCarroId(grupoId);
        solicitacao.setGerenteId(this.sessao.getUsuarioId());
        solicitacao.setQuantidade(quantidade);
        solicitacao.setSolicitadaEm(this.agora());
        solicitacao.setStatus(StatusSolicitacaoCarro.ABERTA);
        solicitacao.setJustificativa(exigirTexto(justificativa, "a justificativa"));
        this.emTransacao(() -> {
            this.daos.getSolicitacaoCarroDAO().inserir(solicitacao);
            this.auditar("SOLICITACAO_CARRO", "solicitacao_carro", solicitacao.getId(),
                    quantidade + " carro(s) do grupo " + grupo.getCodigo());
        });
        this.notificarObservadores();
        return solicitacao;
    }

    /**
     * Cancela uma solicitação de carros ainda não atendida integralmente.
     *
     * @param solicitacaoId solicitação
     */
    public void cancelarSolicitacao(Long solicitacaoId) {
        this.exigirGerente("cancelar solicitações de carros");
        SolicitacaoCarro solicitacao = this.buscarSolicitacao(solicitacaoId);
        if (!emAberto(solicitacao)) {
            throw new RegraNegocioException("A solicitação já está " + solicitacao.getStatus() + ".");
        }
        solicitacao.setStatus(StatusSolicitacaoCarro.CANCELADA);
        this.emTransacao(() -> {
            this.daos.getSolicitacaoCarroDAO().atualizar(solicitacao);
            this.auditar("CANCELAMENTO_SOLICITACAO_CARRO", "solicitacao_carro", solicitacao.getId(), null);
        });
        this.notificarObservadores();
    }

    /**
     * Lista solicitações de carros, da mais recente para a mais antiga.
     *
     * @param somenteEmAberto {@code true} para listar apenas as abertas ou parcialmente atendidas
     * @return solicitações de carros, da mais recente para a mais antiga
     */
    public List<SolicitacaoCarro> listarSolicitacoes(boolean somenteEmAberto) {
        return this.daos.getSolicitacaoCarroDAO().listarTodos().stream()
                .filter(s -> !somenteEmAberto || emAberto(s))
                .sorted((a, b) -> b.getSolicitadaEm().compareTo(a.getSolicitadaEm()))
                .toList();
    }

    /**
     * Consulta carros de outras filiais que podem ser transferidos para atender a
     * filial solicitante.
     * <p>
     * O carro deve ser do grupo pedido, estar livre desde agora até a retirada
     * esperada e não ter compromisso futuro (locação, reserva alocada ou
     * manutenção). A retirada esperada deve deixar o tempo de preparo de um carro
     * vindo de outra filial.
     *
     * @param filialSolicitanteId filial que precisa do carro
     * @param grupoId             grupo necessário
     * @param retiradaEsperada    momento em que o carro deve estar pronto na filial solicitante
     * @return carros transferíveis; vazia se nenhum atende
     */
    public List<CarroFrota> consultarCarrosTransferiveis(Long filialSolicitanteId, Long grupoId, LocalDateTime retiradaEsperada) {
        exigir(filialSolicitanteId, "a filial solicitante");
        exigir(grupoId, "o grupo");
        exigir(retiradaEsperada, "a retirada esperada");
        int horasPreparo = this.parametros.inteiro(Parametros.HORAS_PREPARO_TRANSFERENCIA);
        if (this.agora().plusHours(horasPreparo).isAfter(retiradaEsperada)) {
            throw new RegraNegocioException("Não há tempo para preparar um carro de outra filial: são necessárias "
                    + horasPreparo + " horas antes da retirada esperada.");
        }
        List<Long> transferiveis = this.daos.getCarroDAO().listarLivres(null, grupoId, this.agora(), retiradaEsperada).stream()
                .filter(c -> !filialSolicitanteId.equals(c.getFilialPresencaId())
                        && !filialSolicitanteId.equals(c.getFilialProprietariaId()))
                .filter(c -> !this.temCompromissoFuturo(c))
                .map(Carro::getId)
                .toList();
        return this.consultarFrota(null, grupoId, null).stream()
                .filter(linha -> transferiveis.contains(linha.getCarro().getId()))
                .toList();
    }

    /**
     * Transfere um carro para outra filial.
     * <p>
     * Somente o gerente da filial proprietária do carro pode transferi-lo: é a sua
     * aprovação ao pedido da filial recebedora.
     * Registra a transferência acertada, cuja origem é a filial proprietária atual,
     * e passa a propriedade e a presença do carro à filial recebedora na retirada.
     * Quando a transferência atende uma solicitação, registra o atendimento e
     * atualiza a solicitação para parcial ou atendida.
     *
     * @param carroId         carro
     * @param filialDestinoId filial recebedora
     * @param solicitacaoId   solicitação atendida; opcional
     * @return transferência registrada
     */
    public TransferenciaCarro transferirCarro(Long carroId, Long filialDestinoId, Long solicitacaoId) {
        this.exigirGerente("transferir carros entre filiais");
        exigir(filialDestinoId, "a filial recebedora");
        Carro carro = this.buscarCarro(carroId);
        if (carro.getOrigem() != OrigemCarro.PROPRIO) {
            throw new RegraNegocioException("Somente carros próprios podem ser transferidos.");
        }
        if (!Objects.equals(this.sessao.getFilialId(), carro.getFilialProprietariaId())) {
            throw new RegraNegocioException("Somente o gerente da filial proprietária do carro " + carro
                    + " pode aprovar e fazer a transferência.");
        }
        if (carro.getStatus() == StatusCarro.LOCADO || carro.getStatus() == StatusCarro.VENDIDO
                || carro.getStatus() == StatusCarro.EM_MANUTENCAO || carro.getStatus() == StatusCarro.EM_TRANSFERENCIA) {
            throw new RegraNegocioException("Transferência impossível: o carro " + carro + " está \"" + carro.getStatus() + "\".");
        }
        Filial destino = this.daos.getFilialDAO().buscarPorId(filialDestinoId)
                .orElseThrow(() -> new RegraNegocioException("Filial recebedora não encontrada."));
        if (filialDestinoId.equals(carro.getFilialProprietariaId())) {
            throw new RegraNegocioException("O carro " + carro + " já pertence à filial " + destino.getNome() + ".");
        }
        if (this.temCompromissoFuturo(carro)) {
            throw new RegraNegocioException("Transferência impossível: o carro " + carro
                    + " tem locação, reserva alocada ou manutenção futura.");
        }
        SolicitacaoCarro solicitacao = solicitacaoId == null ? null : this.validarSolicitacao(solicitacaoId, carro, filialDestinoId);
        Long origemId = carro.getFilialProprietariaId();
        TransferenciaCarro transferencia = new TransferenciaCarro();
        transferencia.setCarroId(carro.getId());
        transferencia.setFilialOrigemId(origemId);
        transferencia.setFilialDestinoId(filialDestinoId);
        transferencia.setTipo(TipoTransferencia.ENTRE_FILIAIS);
        transferencia.setOcorridaEm(this.agora());
        carro.setFilialProprietariaId(filialDestinoId);
        carro.setFilialPresencaId(filialDestinoId);
        this.emTransacao(() -> {
            this.daos.getTransferenciaCarroDAO().inserir(transferencia);
            this.daos.getCarroDAO().atualizar(carro);
            if (solicitacao != null) {
                this.registrarAtendimento(solicitacao, transferencia);
            }
            this.auditar("TRANSFERENCIA_CARRO", "transferencia_carro", transferencia.getId(),
                    "Carro " + carro + " da filial " + origemId + " para " + destino.getNome());
        });
        this.notificarObservadores();
        return transferencia;
    }

    /**
     * Compra um carro e o acrescenta à frota da filial.
     * <p>
     * Somente modelos da lista autorizada podem ser comprados. O carro entra como
     * próprio, disponível e com quilometragem zero, com o registro de entrada por
     * compra e o registro comercial da aquisição.
     *
     * @param filialId  filial compradora
     * @param modeloId  modelo do carro
     * @param placa     placa
     * @param chassi    chassi
     * @param valor     preço de aquisição
     * @param data      data da compra; nula usa a data atual
     * @return carro incluído na frota
     */
    public Carro comprarCarro(Long filialId, Long modeloId, String placa, String chassi, BigDecimal valor, LocalDate data) {
        this.exigirGerente("comprar carros");
        exigir(filialId, "a filial");
        exigir(modeloId, "o modelo");
        exigir(valor, "o valor da compra");
        String placaInformada = exigirTexto(placa, "a placa").toUpperCase();
        String chassiInformado = exigirTexto(chassi, "o chassi").toUpperCase();
        LocalDate dataCompra = data == null ? this.hoje() : data;
        ModeloCarro modelo = this.daos.getModeloCarroDAO().buscarPorId(modeloId)
                .orElseThrow(() -> new RegraNegocioException("Modelo não encontrado."));
        if (!Boolean.TRUE.equals(modelo.getCompraAutorizada())) {
            throw new RegraNegocioException("Compra recusada: o modelo " + modelo.getNome()
                    + " não está na lista de carros autorizados (RN31).");
        }
        Filial filial = this.daos.getFilialDAO().buscarPorId(filialId)
                .orElseThrow(() -> new RegraNegocioException("Filial não encontrada."));
        if (valor.signum() < 0) {
            throw new RegraNegocioException("O valor da compra não pode ser negativo.");
        }
        if (dataCompra.isAfter(this.hoje())) {
            throw new RegraNegocioException("A data da compra não pode estar no futuro.");
        }
        if (this.daos.getCarroDAO().buscarPorPlaca(placaInformada).isPresent()) {
            throw new RegraNegocioException("Já existe carro com a placa " + placaInformada + ".");
        }
        if (this.daos.getCarroDAO().buscarPorChassi(chassiInformado).isPresent()) {
            throw new RegraNegocioException("Já existe carro com o chassi " + chassiInformado + ".");
        }
        Carro carro = new Carro();
        carro.setModeloCarroId(modeloId);
        carro.setPlaca(placaInformada);
        carro.setChassi(chassiInformado);
        carro.setOrigem(OrigemCarro.PROPRIO);
        carro.setFilialProprietariaId(filialId);
        carro.setFilialPresencaId(filialId);
        carro.setQuilometragemAtual(0);
        carro.setStatus(StatusCarro.DISPONIVEL);
        TransferenciaCarro entrada = new TransferenciaCarro();
        entrada.setFilialDestinoId(filialId);
        entrada.setTipo(TipoTransferencia.COMPRA);
        entrada.setOcorridaEm(this.agora());
        CompraCarro compra = new CompraCarro();
        compra.setCompradoEm(dataCompra);
        compra.setValor(valor.setScale(2, RoundingMode.HALF_UP));
        this.emTransacao(() -> {
            this.daos.getCarroDAO().inserir(carro);
            entrada.setCarroId(carro.getId());
            this.daos.getTransferenciaCarroDAO().inserir(entrada);
            compra.setCarroId(carro.getId());
            compra.setTransferenciaCarroId(entrada.getId());
            this.daos.getCompraCarroDAO().inserir(compra);
            this.auditar("COMPRA_CARRO", "compra_carro", compra.getId(),
                    modelo.getNome() + " placa " + placaInformada + " para a filial " + filial.getNome());
        });
        this.notificarObservadores();
        return carro;
    }

    /**
     * Analisa se um carro atende ao critério de venda: idade mínima desde a compra
     * ou quilometragem mínima.
     *
     * @param carroId carro
     * @return resultado da análise
     */
    public AnaliseVendaCarro analisarVenda(Long carroId) {
        return this.analisar(this.buscarCarro(carroId));
    }

    /**
     * Lista análises dos carros próprios não vendidos que atendem ao critério de venda.
     *
     * @return análises dos carros próprios não vendidos que atendem ao critério de venda
     */
    public List<AnaliseVendaCarro> listarElegiveisVenda() {
        return this.daos.getCarroDAO().listarTodos().stream()
                .filter(c -> c.getOrigem() == OrigemCarro.PROPRIO && c.getStatus() != StatusCarro.VENDIDO)
                .map(this::analisar)
                .filter(AnaliseVendaCarro::isElegivel)
                .toList();
    }

    /**
     * Vende um carro e o remove da frota ativa.
     * <p>
     * O carro deve atender ao critério de venda e não pode estar locado, reservado
     * ou com locação, reserva ou manutenção futura.
     *
     * @param carroId carro
     * @param valor   valor obtido
     * @param data    data da venda; nula usa a data atual
     * @return registro da venda
     */
    public VendaCarro venderCarro(Long carroId, BigDecimal valor, LocalDate data) {
        this.exigirGerente("vender carros");
        exigir(valor, "o valor da venda");
        Carro carro = this.buscarCarro(carroId);
        AnaliseVendaCarro analise = this.analisar(carro);
        if (!analise.isElegivel()) {
            throw new RegraNegocioException(analise.getMotivo());
        }
        if (carro.getStatus() == StatusCarro.LOCADO || carro.getStatus() == StatusCarro.RESERVADO
                || carro.getStatus() == StatusCarro.EM_TRANSFERENCIA) {
            throw new RegraNegocioException("Venda impossível: o carro " + carro + " está \"" + carro.getStatus() + "\".");
        }
        if (this.temCompromissoFuturo(carro)) {
            throw new RegraNegocioException("Venda impossível: o carro " + carro
                    + " tem locação, reserva alocada ou manutenção futura.");
        }
        if (valor.signum() < 0) {
            throw new RegraNegocioException("O valor da venda não pode ser negativo.");
        }
        LocalDate dataVenda = data == null ? this.hoje() : data;
        if (dataVenda.isAfter(this.hoje())) {
            throw new RegraNegocioException("A data da venda não pode estar no futuro.");
        }
        VendaCarro venda = new VendaCarro();
        venda.setCarroId(carro.getId());
        venda.setFilialId(carro.getFilialProprietariaId());
        venda.setVendidoEm(dataVenda);
        venda.setQuilometragem(carro.getQuilometragemAtual() == null ? 0 : carro.getQuilometragemAtual());
        venda.setValor(valor.setScale(2, RoundingMode.HALF_UP));
        carro.setStatus(StatusCarro.VENDIDO);
        carro.setFilialPresencaId(null);
        this.emTransacao(() -> {
            this.daos.getVendaCarroDAO().inserir(venda);
            this.daos.getCarroDAO().atualizar(carro);
            this.auditar("VENDA_CARRO", "venda_carro", venda.getId(), "Carro " + carro + " por " + venda.getValor());
        });
        this.notificarObservadores();
        return venda;
    }

    /**
     * Compara o estoque de cada grupo da filial com a cota definida. O estoque conta os carros próprios não vendidos de propriedade
     * da filial.
     *
     * @param filialId filial analisada
     * @return uma linha por grupo com cota ou estoque na filial
     */
    public List<AnaliseCotaGrupo> analisarCotas(Long filialId) {
        exigir(filialId, "a filial");
        BigDecimal margem = BigDecimal.valueOf(this.parametros.inteiro(Parametros.MARGEM_COTA_PERCENTUAL))
                .divide(BigDecimal.valueOf(100));
        Map<Long, Integer> cotas = this.daos.getFilialGrupoCotaDAO().listarPorFilialId(filialId).stream()
                .collect(Collectors.toMap(FilialGrupoCota::getGrupoCarroId, FilialGrupoCota::getCota));
        Map<Long, ModeloCarro> modelos = porId(this.daos.getModeloCarroDAO().listarTodos(), ModeloCarro::getId);
        Map<Long, Long> estoques = this.daos.getCarroDAO().listarTodos().stream()
                .filter(c -> c.getOrigem() == OrigemCarro.PROPRIO && c.getStatus() != StatusCarro.VENDIDO
                        && filialId.equals(c.getFilialProprietariaId()) && modelos.containsKey(c.getModeloCarroId()))
                .collect(Collectors.groupingBy(c -> modelos.get(c.getModeloCarroId()).getGrupoCarroId(), Collectors.counting()));
        List<AnaliseCotaGrupo> linhas = new ArrayList<>();
        for (GrupoCarro grupo : this.daos.getGrupoCarroDAO().listarPorOrdemUpgrade()) {
            int cota = cotas.getOrDefault(grupo.getId(), 0);
            int estoque = estoques.getOrDefault(grupo.getId(), 0L).intValue();
            if (cota == 0 && estoque == 0) {
                continue;
            }
            BigDecimal cotaDecimal = BigDecimal.valueOf(cota);
            BigDecimal limiteSuperior = cotaDecimal.multiply(BigDecimal.ONE.add(margem));
            BigDecimal limiteInferior = cotaDecimal.multiply(BigDecimal.ONE.subtract(margem));
            BigDecimal estoqueDecimal = BigDecimal.valueOf(estoque);
            if (estoqueDecimal.compareTo(limiteSuperior) > 0) {
                int reduzir = estoque - limiteSuperior.setScale(0, RoundingMode.FLOOR).intValue();
                linhas.add(new AnaliseCotaGrupo(grupo, cota, estoque, -reduzir,
                        "Reduzir " + reduzir + " carro(s) por transferência ou venda"));
            } else if (estoqueDecimal.compareTo(limiteInferior) < 0) {
                int aumentar = limiteInferior.setScale(0, RoundingMode.CEILING).intValue() - estoque;
                linhas.add(new AnaliseCotaGrupo(grupo, cota, estoque, aumentar,
                        "Aumentar " + aumentar + " carro(s) por transferência ou compra"));
            } else {
                linhas.add(new AnaliseCotaGrupo(grupo, cota, estoque, 0, "Dentro da margem; manter estoque"));
            }
        }
        return linhas;
    }

    /**
     * Lista filiais cadastradas.
     *
     * @return filiais cadastradas
     */
    public List<Filial> listarFiliais() {
        return this.daos.getFilialDAO().listarTodos();
    }

    /**
     * Lista grupos de carro, pela ordem de upgrade.
     *
     * @return grupos de carro, pela ordem de upgrade
     */
    public List<GrupoCarro> listarGrupos() {
        return this.daos.getGrupoCarroDAO().listarPorOrdemUpgrade();
    }

    /**
     * Lista modelos da lista autorizada para compra.
     *
     * @return modelos da lista autorizada para compra
     */
    public List<ModeloCarro> listarModelosAutorizados() {
        return this.daos.getModeloCarroDAO().listarTodos().stream()
                .filter(m -> Boolean.TRUE.equals(m.getCompraAutorizada()))
                .toList();
    }

    /**
     * Aplica o critério de venda a um carro.
     *
     * @param carro carro
     * @return resultado da análise
     */
    private AnaliseVendaCarro analisar(Carro carro) {
        if (carro.getOrigem() != OrigemCarro.PROPRIO) {
            return new AnaliseVendaCarro(carro, null, null, false, "Somente carros próprios podem ser vendidos.");
        }
        if (carro.getStatus() == StatusCarro.VENDIDO) {
            return new AnaliseVendaCarro(carro, null, null, false, "O carro " + carro + " já foi vendido.");
        }
        int idadeMinima = this.parametros.inteiro(Parametros.VENDA_IDADE_MESES);
        int kmMinimo = this.parametros.inteiro(Parametros.VENDA_KM);
        LocalDate compradoEm = this.daos.getCompraCarroDAO().buscarPorCarro(carro.getId())
                .map(CompraCarro::getCompradoEm).orElse(null);
        Long meses = compradoEm == null ? null : ChronoUnit.MONTHS.between(compradoEm, this.hoje());
        int km = carro.getQuilometragemAtual() == null ? 0 : carro.getQuilometragemAtual();
        boolean porIdade = meses != null && meses >= idadeMinima;
        boolean porKm = km >= kmMinimo;
        String uso = (meses == null ? "idade desconhecida" : meses + " mês(es) de uso") + " e " + km + " km";
        if (porIdade || porKm) {
            return new AnaliseVendaCarro(carro, compradoEm, meses, true,
                    "O carro " + carro + " atende ao critério de venda: " + uso + ".");
        }
        return new AnaliseVendaCarro(carro, compradoEm, meses, false, "O carro " + carro
                + " não atende ao critério de venda (" + idadeMinima + " meses ou " + kmMinimo + " km): " + uso + ".");
    }

    /**
     * Verifica se o carro tem, de agora em diante, locação programada ou em
     * andamento, reserva alocada ou manutenção agendada ou em andamento.
     *
     * @param carro carro
     * @return {@code true} se existe compromisso futuro
     */
    private boolean temCompromissoFuturo(Carro carro) {
        LocalDateTime inicio = this.agora();
        LocalDateTime fim = inicio.plusYears(ANOS_HORIZONTE_COMPROMISSOS);
        if (this.daos.getCarroDAO().existeLocacaoOuAlocacaoDoCarroNoPeriodo(carro.getId(), inicio, fim)) {
            return true;
        }
        return this.daos.getManutencaoDAO().listarPorCarro(carro.getId()).stream()
                .map(Manutencao::getStatus)
                .anyMatch(s -> s == StatusManutencao.AGENDADA || s == StatusManutencao.EM_ANDAMENTO);
    }

    /**
     * Confere se a solicitação pode ser atendida pela transferência do carro.
     *
     * @param solicitacaoId   solicitação
     * @param carro           carro a transferir
     * @param filialDestinoId filial recebedora
     * @return a solicitação validada
     */
    private SolicitacaoCarro validarSolicitacao(Long solicitacaoId, Carro carro, Long filialDestinoId) {
        SolicitacaoCarro solicitacao = this.buscarSolicitacao(solicitacaoId);
        if (!emAberto(solicitacao)) {
            throw new RegraNegocioException("A solicitação já está " + solicitacao.getStatus() + ".");
        }
        if (!filialDestinoId.equals(solicitacao.getFilialSolicitanteId())) {
            throw new RegraNegocioException("A filial recebedora deve ser a filial que fez a solicitação.");
        }
        Long grupoCarro = this.daos.getModeloCarroDAO().buscarPorId(carro.getModeloCarroId())
                .map(ModeloCarro::getGrupoCarroId).orElse(null);
        if (!Objects.equals(grupoCarro, solicitacao.getGrupoCarroId())) {
            throw new RegraNegocioException("O carro " + carro + " não é do grupo solicitado.");
        }
        return solicitacao;
    }

    /**
     * Associa a transferência à solicitação e atualiza o andamento conforme a
     * quantidade já atendida.
     *
     * @param solicitacao   solicitação atendida
     * @param transferencia transferência que a atendeu
     */
    private void registrarAtendimento(SolicitacaoCarro solicitacao, TransferenciaCarro transferencia) {
        int atendidos = this.daos.getAtendimentoSolicitacaoCarroDAO().listarPorSolicitacaoCarroId(solicitacao.getId()).size() + 1;
        AtendimentoSolicitacaoCarro atendimento = new AtendimentoSolicitacaoCarro();
        atendimento.setSolicitacaoCarroId(solicitacao.getId());
        atendimento.setTransferenciaCarroId(transferencia.getId());
        this.daos.getAtendimentoSolicitacaoCarroDAO().inserir(atendimento);
        solicitacao.setStatus(atendidos >= solicitacao.getQuantidade()
                ? StatusSolicitacaoCarro.ATENDIDA : StatusSolicitacaoCarro.PARCIAL);
        this.daos.getSolicitacaoCarroDAO().atualizar(solicitacao);
    }

    /**
     * Verifica se ainda aceita atendimento.
     *
     * @param solicitacao solicitação
     * @return {@code true} se ainda aceita atendimento
     */
    private static boolean emAberto(SolicitacaoCarro solicitacao) {
        return solicitacao.getStatus() == StatusSolicitacaoCarro.ABERTA || solicitacao.getStatus() == StatusSolicitacaoCarro.PARCIAL;
    }

    /**
     * Busca a solicitação.
     *
     * @param id solicitação
     * @return a solicitação
     */
    private SolicitacaoCarro buscarSolicitacao(Long id) {
        exigir(id, "a solicitação");
        return this.daos.getSolicitacaoCarroDAO().buscarPorId(id)
                .orElseThrow(() -> new RegraNegocioException("Solicitação não encontrada."));
    }

    /**
     * Busca o carro.
     *
     * @param id carro
     * @return o carro
     */
    private Carro buscarCarro(Long id) {
        exigir(id, "o carro");
        return this.daos.getCarroDAO().buscarPorId(id)
                .orElseThrow(() -> new RegraNegocioException("Carro não encontrado."));
    }

    /**
     * Obtém nome da filial, ou vazio.
     *
     * @param filiais filiais por identificador
     * @param id      filial procurada; pode ser nula
     * @return nome da filial, ou vazio
     */
    private static String nomeFilial(Map<Long, Filial> filiais, Long id) {
        return Optional.ofNullable(id).map(filiais::get).map(Filial::getNome).orElse("");
    }

    /**
     * Obtém registros indexados pela chave.
     *
     * @param itens         registros
     * @param identificador função que obtém a chave de cada registro
     * @param <T>           tipo dos registros
     * @return registros indexados pela chave
     */
    private static <T> Map<Long, T> porId(List<T> itens, Function<T, Long> identificador) {
        return itens.stream().collect(Collectors.toMap(identificador, Function.identity(), (a, b) -> a));
    }
}
