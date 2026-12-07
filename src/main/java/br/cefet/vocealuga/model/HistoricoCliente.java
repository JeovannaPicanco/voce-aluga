package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.entity.Cliente;
import br.cefet.vocealuga.model.entity.ListaNegra;
import br.cefet.vocealuga.model.entity.Locacao;
import br.cefet.vocealuga.model.entity.OcorrenciaCliente;
import br.cefet.vocealuga.model.entity.Reserva;
import java.util.List;

/**
 * Histórico completo de um cliente, consultado antes de aprovar reservas e locações.
 *
 * @param cliente     dados cadastrais
 * @param reservas    reservas feitas pelo cliente
 * @param locacoes    locações em que o cliente foi motorista principal ou autorizado
 * @param ocorrencias acidentes, problemas de pagamento e demais ocorrências
 * @param listaNegra  inclusões do cliente na lista negra, ativas ou removidas
 */
public record HistoricoCliente(Cliente cliente, List<Reserva> reservas, List<Locacao> locacoes,
                               List<OcorrenciaCliente> ocorrencias, List<ListaNegra> listaNegra) {

    /**
     * Verifica se alguma inclusão na lista negra ainda não foi removida.
     *
     * @return {@code true} se alguma inclusão na lista negra ainda não foi removida
     */
    public boolean isRestrito() {
        return this.listaNegra.stream().anyMatch(item -> item.getDataRemocao() == null);
    }
}
