package br.cefet.vocealuga.model.data.dao.simulated;

import br.cefet.vocealuga.model.data.dao.RespostaOperadora;
import br.cefet.vocealuga.model.data.dao.finance.OperadoraCartaoDAO;
import br.cefet.vocealuga.model.dto.customer.CartaoCredito;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Locale;
import java.util.UUID;

/**
 * Operadora de cartão simulada, usada no lugar de uma integração real.
 * <p>
 * Aprova todas as operações, exceto quando o token do cartão começa com
 * {@code NEG} ou quando o cartão está vencido. Isso permite demonstrar e testar
 * o caminho de cartão recusado.
 */
public class OperadoraCartaoDAOSimulada implements OperadoraCartaoDAO {

    /** Prefixo de token que faz a operadora simulada recusar a transação. */
    private static final String PREFIXO_NEGADO = "NEG";

    @Override
    public RespostaOperadora solicitarPreAutorizacao(CartaoCredito cartao, BigDecimal valor) {
        return this.avaliar(cartao, "PRE");
    }

    @Override
    public boolean cancelarPreAutorizacao(String codigoReferencia) {
        return codigoReferencia != null;
    }

    @Override
    public boolean capturar(String codigoReferencia, BigDecimal valor) {
        return codigoReferencia != null;
    }

    @Override
    public RespostaOperadora cobrar(CartaoCredito cartao, BigDecimal valor, String descricao) {
        return this.avaliar(cartao, "COB");
    }

    /**
     * Decide a resposta simulada da operadora.
     *
     * @param cartao         cartão usado na operação
     * @param prefixoCodigo  prefixo do código de referência gerado
     * @return aprovação com código, ou recusa
     */
    private RespostaOperadora avaliar(CartaoCredito cartao, String prefixoCodigo) {
        if (cartao.getTokenReferencia() != null
                && cartao.getTokenReferencia().toUpperCase(Locale.ROOT).startsWith(PREFIXO_NEGADO)) {
            return new RespostaOperadora(false, null, "Transação negada pela operadora");
        }
        YearMonth validade = YearMonth.of(cartao.getValidadeAno(), cartao.getValidadeMes());
        if (validade.isBefore(YearMonth.now())) {
            return new RespostaOperadora(false, null, "Cartão vencido");
        }
        String codigo = prefixoCodigo + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        return new RespostaOperadora(true, codigo, "Transação aprovada");
    }
}
