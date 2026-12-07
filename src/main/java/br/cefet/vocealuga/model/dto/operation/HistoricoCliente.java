package br.cefet.vocealuga.model.dto.operation;

import br.cefet.vocealuga.model.dto.customer.Cliente;
import br.cefet.vocealuga.model.dto.customer.ListaNegra;
import br.cefet.vocealuga.model.dto.customer.OcorrenciaCliente;
import br.cefet.vocealuga.model.dto.rental.Locacao;
import br.cefet.vocealuga.model.dto.rental.Reserva;
import java.util.List;

/**
 * Histórico completo de um cliente, consultado antes de aprovar reservas e locações.
 */
public class HistoricoCliente {

    /** Dados cadastrais. */
    private final Cliente cliente;
    /** Reservas feitas pelo cliente. */
    private final List<Reserva> reservas;
    /** Locações em que o cliente foi motorista principal ou autorizado. */
    private final List<Locacao> locacoes;
    /** Acidentes, problemas de pagamento e demais ocorrências. */
    private final List<OcorrenciaCliente> ocorrencias;
    /** Inclusões do cliente na lista negra, ativas ou removidas. */
    private final List<ListaNegra> listaNegra;

    /**
     * Cria o objeto com os valores informados.
     *
     * @param cliente {@link #cliente}
     * @param reservas {@link #reservas}
     * @param locacoes {@link #locacoes}
     * @param ocorrencias {@link #ocorrencias}
     * @param listaNegra {@link #listaNegra}
     */
    public HistoricoCliente(Cliente cliente,
                            List<Reserva> reservas,
                            List<Locacao> locacoes,
                            List<OcorrenciaCliente> ocorrencias,
                            List<ListaNegra> listaNegra) {
        this.cliente = cliente;
        this.reservas = reservas;
        this.locacoes = locacoes;
        this.ocorrencias = ocorrencias;
        this.listaNegra = listaNegra;
    }

    /**
     * Obtém o valor de {@link #cliente}.
     *
     * @return dados cadastrais
     */
    public Cliente getCliente() {
        return this.cliente;
    }

    /**
     * Obtém o valor de {@link #reservas}.
     *
     * @return reservas feitas pelo cliente
     */
    public List<Reserva> getReservas() {
        return this.reservas;
    }

    /**
     * Obtém o valor de {@link #locacoes}.
     *
     * @return locações em que o cliente foi motorista principal ou autorizado
     */
    public List<Locacao> getLocacoes() {
        return this.locacoes;
    }

    /**
     * Obtém o valor de {@link #ocorrencias}.
     *
     * @return acidentes, problemas de pagamento e demais ocorrências
     */
    public List<OcorrenciaCliente> getOcorrencias() {
        return this.ocorrencias;
    }

    /**
     * Obtém o valor de {@link #listaNegra}.
     *
     * @return inclusões do cliente na lista negra, ativas ou removidas
     */
    public List<ListaNegra> getListaNegra() {
        return this.listaNegra;
    }

    /**
     * Verifica se alguma inclusão na lista negra ainda não foi removida.
     *
     * @return {@code true} se alguma inclusão na lista negra ainda não foi removida
     */
    public boolean isRestrito() {
        return this.listaNegra.stream().anyMatch(item -> item.getDataRemocao() == null);
    }
}
