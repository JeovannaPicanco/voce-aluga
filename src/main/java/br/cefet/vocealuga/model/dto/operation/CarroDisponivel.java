package br.cefet.vocealuga.model.dto.operation;

import br.cefet.vocealuga.model.dto.fleet.Carro;

/**
 * Carro livre para locação imediata, acompanhado do nome do modelo para exibição.
 */
public class CarroDisponivel {

    /** Carro livre no período. */
    private final Carro carro;
    /** Marca e modelo do carro. */
    private final String modelo;

    /**
     * Cria o objeto com os valores informados.
     *
     * @param carro {@link #carro}
     * @param modelo {@link #modelo}
     */
    public CarroDisponivel(Carro carro, String modelo) {
        this.carro = carro;
        this.modelo = modelo;
    }

    /**
     * Obtém o valor de {@link #carro}.
     *
     * @return carro livre no período
     */
    public Carro getCarro() {
        return this.carro;
    }

    /**
     * Obtém o valor de {@link #modelo}.
     *
     * @return marca e modelo do carro
     */
    public String getModelo() {
        return this.modelo;
    }
}
