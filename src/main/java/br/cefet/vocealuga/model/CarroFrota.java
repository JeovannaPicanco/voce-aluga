package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.entity.Carro;
import br.cefet.vocealuga.model.entity.GrupoCarro;
import br.cefet.vocealuga.model.entity.ModeloCarro;

/**
 * Linha da consulta de frota (RF37, RNF15): o carro com modelo, grupo e filiais.
 *
 * @param carro              carro
 * @param modelo             modelo do carro
 * @param grupo              grupo do modelo
 * @param filialProprietaria nome da filial proprietária; vazio para carro de concorrente
 * @param filialPresenca     nome da filial onde o carro está; vazio em locação ou trânsito
 */
public record CarroFrota(Carro carro, ModeloCarro modelo, GrupoCarro grupo, String filialProprietaria,
                         String filialPresenca) {
}
