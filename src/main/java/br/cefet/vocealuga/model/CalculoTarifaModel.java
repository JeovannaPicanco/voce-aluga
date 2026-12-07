package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.data.factory.DAOFactory;
import br.cefet.vocealuga.model.dto.enums.OrigemCarro;
import br.cefet.vocealuga.model.dto.enums.TipoAlocacao;
import br.cefet.vocealuga.model.dto.fleet.Carro;
import br.cefet.vocealuga.model.dto.fleet.GrupoCarro;
import br.cefet.vocealuga.model.dto.rental.AlocacaoReserva;
import br.cefet.vocealuga.model.dto.rental.Locacao;
import br.cefet.vocealuga.model.dto.rental.Reserva;
import br.cefet.vocealuga.model.shared.Parametros;
import br.cefet.vocealuga.model.shared.RegraNegocioException;
import br.cefet.vocealuga.model.shared.Sessao;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Cálculos de valores de locação.
 * <ul>
 *   <li>Diárias: fração de dia conta como dia inteiro, com mínimo de uma diária.</li>
 *   <li>Atraso: até o limite de horas configurado, cobra-se a tarifa horária;
 *       acima dele, cobra-se um dia inteiro por dia iniciado de atraso.</li>
 *   <li>Upgrade mantém a tarifa do grupo reservado; downgrade cobra a
 *       tarifa do grupo inferior entregue.</li>
 *   <li>Imposto: alíquota configurada aplicada sobre a base.</li>
 * </ul>
 */
public class CalculoTarifaModel extends ModeloBase {

    /** Minutos em um dia. */
    private static final long MINUTOS_POR_DIA = 24 * 60;

    /**
     * Cria o Model com a fábrica de DAOs, o relógio e a sessão informados.
     *
     * @param daos    fábrica de DAOs
     * @param relogio relógio de referência
     * @param sessao  sessão do usuário autenticado
     */
    public CalculoTarifaModel(DAOFactory daos, Clock relogio, Sessao sessao) {
        super(daos, relogio, sessao);
    }

    /**
     * Quantidade de diárias de um período.
     *
     * @param inicio início do período
     * @param fim    fim do período
     * @return diárias, arredondando frações de dia para cima, com mínimo de uma
     */
    public int calcularDiarias(LocalDateTime inicio, LocalDateTime fim) {
        long minutos = Duration.between(inicio, fim).toMinutes();
        if (minutos <= 0) {
            return 1;
        }
        return (int) Math.max(1, (minutos + MINUTOS_POR_DIA - 1) / MINUTOS_POR_DIA);
    }

    /**
     * Custo básico (diárias) de um período em um grupo.
     *
     * @param grupo  grupo cuja tarifa será aplicada
     * @param inicio início do período
     * @param fim    fim do período
     * @return diárias multiplicadas pela tarifa diária do grupo
     */
    public BigDecimal calcularValorBasico(GrupoCarro grupo, LocalDateTime inicio, LocalDateTime fim) {
        return grupo.getTarifaDiaria()
                .multiply(BigDecimal.valueOf(this.calcularDiarias(inicio, fim)))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Multa por atraso na devolução.
     *
     * @param grupo              grupo cuja tarifa será aplicada
     * @param devolucaoPrevista  horário combinado de devolução
     * @param devolucaoReal      horário em que o carro foi devolvido
     * @return valor do atraso; zero se não houve atraso
     */
    public BigDecimal calcularMultaAtraso(GrupoCarro grupo, LocalDateTime devolucaoPrevista, LocalDateTime devolucaoReal) {
        long minutosAtraso = Duration.between(devolucaoPrevista, devolucaoReal).toMinutes();
        if (minutosAtraso <= 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        long horasAtraso = (minutosAtraso + 59) / 60;
        int limiteHoras = this.parametros.inteiro(Parametros.LIMITE_ATRASO_HORARIO_HORAS);
        if (horasAtraso <= limiteHoras) {
            return grupo.getTarifaHora().multiply(BigDecimal.valueOf(horasAtraso)).setScale(2, RoundingMode.HALF_UP);
        }
        long diasAtraso = (minutosAtraso + MINUTOS_POR_DIA - 1) / MINUTOS_POR_DIA;
        return grupo.getTarifaDiaria().multiply(BigDecimal.valueOf(diasAtraso)).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Imposto sobre um valor.
     *
     * @param base valor tributável
     * @return valor do imposto pela alíquota configurada
     */
    public BigDecimal calcularImposto(BigDecimal base) {
        return base.multiply(this.parametros.decimal(Parametros.ALIQUOTA_IMPOSTO)).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Estimativa do valor de uma locação, usada no contrato e na pré-autorização.
     *
     * @param grupo  grupo tarifado
     * @param inicio início previsto
     * @param fim    fim previsto
     * @return custo básico acrescido de imposto
     */
    public BigDecimal estimarValorLocacao(GrupoCarro grupo, LocalDateTime inicio, LocalDateTime fim) {
        BigDecimal basico = this.calcularValorBasico(grupo, inicio, fim);
        return basico.add(this.calcularImposto(basico));
    }

    /**
     * Taxa de devolução em filial diferente da filial de retirada.
     *
     * @return valor configurado da taxa
     */
    public BigDecimal taxaRetornoForaDePonto() {
        return this.parametros.decimal(Parametros.TAXA_RETORNO_FORA_PONTO).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Define qual grupo dá a tarifa de uma locação.
     * <p>
     * Sem reserva, vale o grupo do carro entregue. Com reserva, vale o mais barato
     * entre o grupo reservado e o do carro: assim o upgrade mantém a tarifa reservada
     * e o downgrade cobra a tarifa do grupo inferior. Carro de concorrente é cobrado
     * pelo grupo reservado.
     *
     * @param locacao locação a tarifar
     * @return grupo cuja tarifa deve ser aplicada
     */
    public GrupoCarro obterGrupoTarifado(Locacao locacao) {
        Carro carro = this.daos.getCarroDAO().buscarPorId(locacao.getCarroId())
                .orElseThrow(() -> new RegraNegocioException("Carro da locação não encontrado."));
        GrupoCarro grupoDoCarro = this.grupoDoCarro(carro);
        if (locacao.getReservaId() == null) {
            return grupoDoCarro;
        }
        Reserva reserva = this.daos.getReservaDAO().buscarPorId(locacao.getReservaId())
                .orElseThrow(() -> new RegraNegocioException("Reserva da locação não encontrada."));
        GrupoCarro grupoReservado = this.buscarGrupo(reserva.getGrupoCarroId());
        if (carro.getOrigem() == OrigemCarro.CONCORRENTE) {
            return grupoReservado;
        }
        Optional<AlocacaoReserva> alocacao = this.daos.getAlocacaoReservaDAO().buscarAtivaPorReserva(reserva.getId());
        if (alocacao.isPresent() && alocacao.get().getTipo() == TipoAlocacao.DOWNGRADE) {
            return grupoDoCarro;
        }
        return grupoDoCarro.getOrdemUpgrade() < grupoReservado.getOrdemUpgrade() ? grupoDoCarro : grupoReservado;
    }

    /**
     * Obtém grupo ao qual o modelo do carro pertence.
     *
     * @param carro carro cadastrado
     * @return grupo ao qual o modelo do carro pertence
     */
    public GrupoCarro grupoDoCarro(Carro carro) {
        Long grupoId = this.daos.getModeloCarroDAO().buscarPorId(carro.getModeloCarroId())
                .orElseThrow(() -> new RegraNegocioException("Modelo do carro não encontrado."))
                .getGrupoCarroId();
        return this.buscarGrupo(grupoId);
    }

    /**
     * Busca o grupo cadastrado.
     *
     * @param grupoId identificador do grupo
     * @return o grupo cadastrado
     */
    private GrupoCarro buscarGrupo(Long grupoId) {
        return this.daos.getGrupoCarroDAO().buscarPorId(grupoId)
                .orElseThrow(() -> new RegraNegocioException("Grupo de carro não encontrado."));
    }
}
