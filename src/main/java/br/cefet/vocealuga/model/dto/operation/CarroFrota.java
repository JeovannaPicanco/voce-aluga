package br.cefet.vocealuga.model.dto.operation;

import br.cefet.vocealuga.model.dto.fleet.Carro;
import br.cefet.vocealuga.model.dto.fleet.GrupoCarro;
import br.cefet.vocealuga.model.dto.fleet.ModeloCarro;

/**
 * Linha da consulta de frota: o carro com modelo, grupo e filiais.
 */
public class CarroFrota {

    /** Carro. */
    private final Carro carro;
    /** Modelo do carro. */
    private final ModeloCarro modelo;
    /** Grupo do modelo. */
    private final GrupoCarro grupo;
    /** Nome da filial proprietária; vazio para carro de concorrente. */
    private final String filialProprietaria;
    /** Nome da filial onde o carro está; vazio em locação ou trânsito. */
    private final String filialPresenca;

    /**
     * Cria o objeto com os valores informados.
     *
     * @param carro {@link #carro}
     * @param modelo {@link #modelo}
     * @param grupo {@link #grupo}
     * @param filialProprietaria {@link #filialProprietaria}
     * @param filialPresenca {@link #filialPresenca}
     */
    public CarroFrota(Carro carro,
                      ModeloCarro modelo,
                      GrupoCarro grupo,
                      String filialProprietaria,
                      String filialPresenca) {
        this.carro = carro;
        this.modelo = modelo;
        this.grupo = grupo;
        this.filialProprietaria = filialProprietaria;
        this.filialPresenca = filialPresenca;
    }

    /**
     * Obtém o valor de {@link #carro}.
     *
     * @return carro
     */
    public Carro getCarro() {
        return this.carro;
    }

    /**
     * Obtém o valor de {@link #modelo}.
     *
     * @return modelo do carro
     */
    public ModeloCarro getModelo() {
        return this.modelo;
    }

    /**
     * Obtém o valor de {@link #grupo}.
     *
     * @return grupo do modelo
     */
    public GrupoCarro getGrupo() {
        return this.grupo;
    }

    /**
     * Obtém o valor de {@link #filialProprietaria}.
     *
     * @return nome da filial proprietária; vazio para carro de concorrente
     */
    public String getFilialProprietaria() {
        return this.filialProprietaria;
    }

    /**
     * Obtém o valor de {@link #filialPresenca}.
     *
     * @return nome da filial onde o carro está; vazio em locação ou trânsito
     */
    public String getFilialPresenca() {
        return this.filialPresenca;
    }
}
