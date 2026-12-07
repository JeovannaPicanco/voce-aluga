package br.cefet.vocealuga.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import br.cefet.vocealuga.model.dto.enums.OrigemCarro;
import br.cefet.vocealuga.model.dto.enums.TipoAlocacao;
import br.cefet.vocealuga.model.dto.fleet.Carro;
import br.cefet.vocealuga.model.dto.fleet.GrupoCarro;
import br.cefet.vocealuga.model.dto.fleet.ModeloCarro;
import br.cefet.vocealuga.model.dto.rental.AlocacaoReserva;
import br.cefet.vocealuga.model.dto.rental.Locacao;
import br.cefet.vocealuga.model.dto.rental.Reserva;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Testes de {@link CalculoTarifaModel}: diárias, atraso (RN12), imposto, taxa
 * fora de ponto (RN28) e grupo tarifado em upgrade e downgrade (RN05, RN06).
 */
class CalculoTarifaModelTest {

    /** Ambiente com DAOs simulados. */
    private Cenario cenario;
    /** Model em teste. */
    private CalculoTarifaModel model;
    /** Grupo A: diária de R$ 120,00 e hora de R$ 20,00. */
    private GrupoCarro grupoA;
    /** Grupo C: diária de R$ 190,00 e hora de R$ 32,00. */
    private GrupoCarro grupoC;

    /**
     * Monta o cenário com os grupos A e C antes de cada teste.
     */
    @BeforeEach
    void preparar() {
    /** Ambiente com DAOs simulados. */
        cenario = new Cenario();
    /** Model em teste. */
        model = new CalculoTarifaModel(cenario.daos, cenario.relogio, cenario.sessao);
        grupoA = grupo(1L, 1, "120.00", "20.00");
        grupoC = grupo(3L, 3, "190.00", "32.00");
    }

    /**
     * Cria um grupo e o registra no DAO simulado.
     *
     * @param id      identificador
     * @param ordem   ordem de upgrade
     * @param diaria  tarifa diária
     * @param hora    tarifa horária
     * @return grupo montado
     */
    private GrupoCarro grupo(Long id, int ordem, String diaria, String hora) {
        GrupoCarro grupo = new GrupoCarro();
        grupo.setId(id);
        grupo.setOrdemUpgrade(ordem);
        grupo.setTarifaDiaria(new BigDecimal(diaria));
        grupo.setTarifaHora(new BigDecimal(hora));
        when(cenario.grupoCarroDAO.buscarPorId(id)).thenReturn(Optional.of(grupo));
        return grupo;
    }

    /**
     * Prepara uma locação de reserva do grupo C entregue com carro de outro grupo.
     *
     * @param grupoDoCarro grupo do carro entregue
     * @param tipo         forma da alocação
     * @return locação montada
     */
    private Locacao locacaoDeReserva(GrupoCarro grupoDoCarro, TipoAlocacao tipo) {
        ModeloCarro modelo = new ModeloCarro();
        modelo.setId(10L);
        modelo.setGrupoCarroId(grupoDoCarro.getId());
        Carro carro = new Carro();
        carro.setId(20L);
        carro.setModeloCarroId(10L);
        carro.setOrigem(OrigemCarro.PROPRIO);
        Reserva reserva = new Reserva();
        reserva.setId(30L);
        reserva.setGrupoCarroId(grupoC.getId());
        AlocacaoReserva alocacao = new AlocacaoReserva();
        alocacao.setTipo(tipo);
        when(cenario.modeloCarroDAO.buscarPorId(10L)).thenReturn(Optional.of(modelo));
        when(cenario.carroDAO.buscarPorId(20L)).thenReturn(Optional.of(carro));
        when(cenario.reservaDAO.buscarPorId(30L)).thenReturn(Optional.of(reserva));
        when(cenario.alocacaoReservaDAO.buscarAtivaPorReserva(30L)).thenReturn(Optional.of(alocacao));
        Locacao locacao = new Locacao();
        locacao.setCarroId(20L);
        locacao.setReservaId(30L);
        return locacao;
    }

    /**
     * Fração de dia conta como diária inteira, com mínimo de uma.
     */
    @Test
    @DisplayName("CT-TAR-01: fração de dia conta como diária inteira, com mínimo de uma")
    void diariasArredondamParaCima() {
        LocalDateTime inicio = LocalDateTime.of(2025, 3, 10, 10, 0);

        assertEquals(1, model.calcularDiarias(inicio, inicio.plusHours(2)));
        assertEquals(1, model.calcularDiarias(inicio, inicio.plusHours(24)));
        assertEquals(2, model.calcularDiarias(inicio, inicio.plusHours(24).plusMinutes(1)));
        assertEquals(3, model.calcularDiarias(inicio, inicio.plusDays(3)));
    }

    /**
     * Custo básico é diárias vezes a tarifa do grupo.
     */
    @Test
    @DisplayName("CT-TAR-02: custo básico é diárias vezes a tarifa do grupo")
    void valorBasico() {
        LocalDateTime inicio = LocalDateTime.of(2025, 3, 10, 10, 0);

        assertEquals(new BigDecimal("360.00"), model.calcularValorBasico(grupoA, inicio, inicio.plusDays(3)));
    }

    /**
     * Atraso de até 6 horas é cobrado por hora iniciada (RN12).
     */
    @Test
    @DisplayName("CT-TAR-03: atraso de até 6 horas é cobrado por hora iniciada (RN12)")
    void atrasoPorHora() {
        LocalDateTime prevista = LocalDateTime.of(2025, 3, 10, 10, 0);

        assertEquals(new BigDecimal("60.00"), model.calcularMultaAtraso(grupoA, prevista, prevista.plusHours(2).plusMinutes(10)));
        assertEquals(new BigDecimal("120.00"), model.calcularMultaAtraso(grupoA, prevista, prevista.plusHours(6)));
    }

    /**
     * Atraso acima de 6 horas cobra um dia inteiro por dia iniciado (RN12).
     */
    @Test
    @DisplayName("CT-TAR-04: atraso acima de 6 horas cobra um dia inteiro por dia iniciado (RN12)")
    void atrasoPorDia() {
        LocalDateTime prevista = LocalDateTime.of(2025, 3, 10, 10, 0);

        assertEquals(new BigDecimal("120.00"), model.calcularMultaAtraso(grupoA, prevista, prevista.plusHours(7)));
        assertEquals(new BigDecimal("240.00"), model.calcularMultaAtraso(grupoA, prevista, prevista.plusHours(30)));
    }

    /**
     * Devolução no horário não gera multa.
     */
    @Test
    @DisplayName("CT-TAR-05: devolução no horário não gera multa")
    void semAtraso() {
        LocalDateTime prevista = LocalDateTime.of(2025, 3, 10, 10, 0);

        assertEquals(new BigDecimal("0.00"), model.calcularMultaAtraso(grupoA, prevista, prevista.minusHours(1)));
    }

    /**
     * Imposto e taxa de retorno fora de ponto vêm dos parâmetros (RN28).
     */
    @Test
    @DisplayName("CT-TAR-06: imposto e taxa de retorno fora de ponto vêm dos parâmetros (RN28)")
    void impostoETaxa() {
        assertEquals(new BigDecimal("18.00"), model.calcularImposto(new BigDecimal("360.00")));
        assertEquals(new BigDecimal("150.00"), model.taxaRetornoForaDePonto());
        LocalDateTime inicio = LocalDateTime.of(2025, 3, 10, 10, 0);
        assertEquals(new BigDecimal("378.00"), model.estimarValorLocacao(grupoA, inicio, inicio.plusDays(3)));
    }

    /**
     * Upgrade mantém a tarifa do grupo reservado (RN05).
     */
    @Test
    @DisplayName("CT-TAR-07: upgrade mantém a tarifa do grupo reservado (RN05)")
    void upgradeMantemTarifaReservada() {
        GrupoCarro grupoE = grupo(5L, 5, "380.00", "65.00");

        assertEquals(grupoC, model.obterGrupoTarifado(locacaoDeReserva(grupoE, TipoAlocacao.UPGRADE)));
    }

    /**
     * Downgrade cobra a tarifa do grupo inferior entregue (RN06).
     */
    @Test
    @DisplayName("CT-TAR-08: downgrade cobra a tarifa do grupo inferior entregue (RN06)")
    void downgradeCobraGrupoInferior() {
        assertEquals(grupoA, model.obterGrupoTarifado(locacaoDeReserva(grupoA, TipoAlocacao.DOWNGRADE)));
    }

    /**
     * Locação sem reserva usa o grupo do carro entregue.
     */
    @Test
    @DisplayName("CT-TAR-09: locação sem reserva usa o grupo do carro entregue")
    void imediataUsaGrupoDoCarro() {
        Locacao locacao = locacaoDeReserva(grupoA, TipoAlocacao.NORMAL);
        locacao.setReservaId(null);

        assertEquals(grupoA, model.obterGrupoTarifado(locacao));
    }
}
