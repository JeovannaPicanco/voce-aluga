package br.cefet.vocealuga.model;

import br.cefet.vocealuga.model.entity.enums.TipoItemNotaFiscal;
import java.math.BigDecimal;

/**
 * Parcela calculada da cobrança de uma locação, antes ou depois de gravada na nota fiscal.
 *
 * @param tipo           classificação da parcela
 * @param descricao      texto exibido ao cliente
 * @param valor          valor da parcela
 * @param elegivelPontos indica se a parcela pode ser paga com pontos; só o custo básico pode (RN21)
 */
public record ItemCobranca(TipoItemNotaFiscal tipo, String descricao, BigDecimal valor, boolean elegivelPontos) {
}
