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
 * @param valorEstimado      valor estimado da locação
 */
public record EntregaPendente(Long reservaId, Long locacaoId, Long clienteId, String cliente, Long carroId,
                              String carro, LocalDateTime retiradaPrevista, LocalDateTime devolucaoPrevista,
                              BigDecimal valorEstimado) {

    /**
     * Obtém identificação curta exibida na lista, como "Reserva #3" ou "Locação #7".
     *
     * @return identificação curta exibida na lista, como "Reserva #3" ou "Locação #7"
     */
    public String origem() {
        if (this.reservaId != null) {
            return this.locacaoId == null ? "Reserva #" + this.reservaId : "Reserva #" + this.reservaId + " / Locação #" + this.locacaoId;
        }
        return "Locação imediata #" + this.locacaoId;
    }
}
