package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.entity.Carro;

/**
 * Carro livre para locação imediata, acompanhado do nome do modelo para exibição.
 *
 * @param carro  carro livre no período
 * @param modelo marca e modelo do carro
 */
public record CarroDisponivel(Carro carro, String modelo) {
}
