package br.cefet.vocealuga.model.dto.operation;

import br.cefet.vocealuga.model.data.factory.DAOFactory;
import br.cefet.vocealuga.model.dto.customer.Cliente;
import br.cefet.vocealuga.model.dto.fleet.Carro;
import br.cefet.vocealuga.model.dto.rental.Locacao;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Locação em andamento acompanhada dos dados exibidos nas telas de devolução e de atraso.
 */
public class LocacaoEmCurso {

    /** A locação. */
    private final Locacao locacao;
    /** Nome do motorista principal. */
    private final String cliente;
    /** Identificação do carro. */
    private final String carro;
    /** Horas completas desde a devolução prevista; zero se ainda não venceu. */
    private final long horasAtraso;

    /**
     * Cria o objeto com os valores informados.
     *
     * @param locacao {@link #locacao}
     * @param cliente {@link #cliente}
     * @param carro {@link #carro}
     * @param horasAtraso {@link #horasAtraso}
     */
    public LocacaoEmCurso(Locacao locacao, String cliente, String carro, long horasAtraso) {
        this.locacao = locacao;
        this.cliente = cliente;
        this.carro = carro;
        this.horasAtraso = horasAtraso;
    }

    /**
     * Obtém o valor de {@link #locacao}.
     *
     * @return a locação
     */
    public Locacao getLocacao() {
        return this.locacao;
    }

    /**
     * Obtém o valor de {@link #cliente}.
     *
     * @return nome do motorista principal
     */
    public String getCliente() {
        return this.cliente;
    }

    /**
     * Obtém o valor de {@link #carro}.
     *
     * @return identificação do carro
     */
    public String getCarro() {
        return this.carro;
    }

    /**
     * Obtém o valor de {@link #horasAtraso}.
     *
     * @return horas completas desde a devolução prevista; zero se ainda não venceu
     */
    public long getHorasAtraso() {
        return this.horasAtraso;
    }

    /**
     * Verifica se a devolução prevista já passou.
     *
     * @return {@code true} se a devolução prevista já passou
     */
    public boolean atrasada() {
        return this.horasAtraso > 0;
    }

    /**
     * Obtém dias completos de atraso.
     *
     * @return dias completos de atraso
     */
    public long diasAtraso() {
        return this.horasAtraso / 24;
    }

    /**
     * Reúne os dados de exibição de uma locação.
     *
     * @param daos    fábrica de DAOs
     * @param locacao locação
     * @param agora   momento de referência para o atraso
     * @return locação com cliente, carro e atraso
     */
    public static LocacaoEmCurso montar(DAOFactory daos, Locacao locacao, LocalDateTime agora) {
        String cliente = daos.getContratoDAO().buscarPorLocacao(locacao.getId())
                .flatMap(contrato -> daos.getClienteDAO().buscarPorId(contrato.getClientePrincipalId()))
                .map(Cliente::getNome)
                .orElse("");
        String carro = daos.getCarroDAO().buscarPorId(locacao.getCarroId()).map(Carro::toString).orElse("");
        long horas = agora.isAfter(locacao.getDevolucaoPrevista())
                ? Math.max(1, Duration.between(locacao.getDevolucaoPrevista(), agora).toHours())
                : 0;
        return new LocacaoEmCurso(locacao, cliente, carro, horas);
    }
}
