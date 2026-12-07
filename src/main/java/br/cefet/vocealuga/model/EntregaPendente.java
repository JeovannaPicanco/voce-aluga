package br.cefet.vocealuga.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Reserva alocada ou locação programada que aguarda a entrega do carro na filial.
 *
 * @param reservaId          reserva de origem, se houver
 * @param locacaoId          locação programada, se já existir
 * @param clienteId          cliente principal
 * @param cliente            nome do cliente principal
 * @param carroId            carro alocado, se houver
 * @param carro              descrição do carro alocado, ou aviso de ausência
 * @param retiradaPrevista   horário combinado de retirada
 * @param devolucaoPrevista  horário previsto de devolução
 * @param valorEstimado      valor estimado da locação (RN25)
 */
public record EntregaPendente(Long reservaId, Long locacaoId, Long clienteId, String cliente, Long carroId,
                              String carro, LocalDateTime retiradaPrevista, LocalDateTime devolucaoPrevista,
                              BigDecimal valorEstimado) {

    /**
     * @return identificação curta exibida na lista, como "Reserva #3" ou "Locação #7"
     */
    public String origem() {
        if (reservaId != null) {
            return locacaoId == null ? "Reserva #" + reservaId : "Reserva #" + reservaId + " / Locação #" + locacaoId;
        }
        return "Locação imediata #" + locacaoId;
    }
}
