package br.cefet.vocealuga.model.shared;

import br.cefet.vocealuga.model.data.dao.admin.ParametroSistemaDAO;
import br.cefet.vocealuga.model.dto.admin.ParametroSistema;
import java.math.BigDecimal;

/**
 * Acesso tipado aos valores de regra guardados na tabela {@code parametro_sistema}.
 */
public class Parametros {

    /** Taxa cobrada quando o carro é devolvido fora da filial combinada. */
    public static final String TAXA_RETORNO_FORA_PONTO = "TAXA_RETORNO_FORA_PONTO";
    /** Alíquota de imposto aplicada sobre a locação, em fração (0.05 = 5%). */
    public static final String ALIQUOTA_IMPOSTO = "ALIQUOTA_IMPOSTO";
    /** Minutos de tolerância antes de liberar uma reserva não garantida. */
    public static final String TOLERANCIA_NAO_COMPARECIMENTO_MIN = "TOLERANCIA_NAO_COMPARECIMENTO_MIN";
    /** Horas de atraso cobradas por tarifa horária antes de cobrar o dia inteiro. */
    public static final String LIMITE_ATRASO_HORARIO_HORAS = "LIMITE_ATRASO_HORARIO_HORAS";
    /** Dias mínimos de antecedência para reservar locação gratuita. */
    public static final String ANTECEDENCIA_LOCACAO_GRATUITA_DIAS = "ANTECEDENCIA_LOCACAO_GRATUITA_DIAS";
    /** Anos de validade dos pontos ganhos. */
    public static final String VALIDADE_PONTOS_ANOS = "VALIDADE_PONTOS_ANOS";
    /** Valor em reais de cada ponto resgatado. */
    public static final String VALOR_RESGATE_PONTO = "VALOR_RESGATE_PONTO";
    /** Percentual da cota do grupo reservado para locação imediata. */
    public static final String PERCENTUAL_RESERVA_IMEDIATA = "PERCENTUAL_RESERVA_IMEDIATA";
    /** Idade mínima do motorista, que deve ser estritamente superior a este valor. */
    public static final String IDADE_MINIMA_MOTORISTA = "IDADE_MINIMA_MOTORISTA";
    /** Anos mínimos de habilitação do motorista. */
    public static final String TEMPO_MINIMO_HABILITACAO_ANOS = "TEMPO_MINIMO_HABILITACAO_ANOS";
    /** Dias de atraso sem extensão que exigem acionar seguradora e polícia. */
    public static final String DIAS_ATRASO_ACIONAMENTO = "DIAS_ATRASO_ACIONAMENTO";
    /** Intervalo em meses entre revisões. */
    public static final String REVISAO_INTERVALO_MESES = "REVISAO_INTERVALO_MESES";
    /** Intervalo em quilômetros entre revisões. */
    public static final String REVISAO_INTERVALO_KM = "REVISAO_INTERVALO_KM";
    /** Percentual de tolerância para adiar a revisão em falta de carros. */
    public static final String TOLERANCIA_ATRASO_REVISAO_PERCENTUAL = "TOLERANCIA_ATRASO_REVISAO_PERCENTUAL";
    /** Meses de uso a partir dos quais o carro pode ser vendido. */
    public static final String VENDA_IDADE_MESES = "VENDA_IDADE_MESES";
    /** Quilometragem a partir da qual o carro pode ser vendido. */
    public static final String VENDA_KM = "VENDA_KM";
    /** Margem percentual tolerada entre estoque e cota da filial. */
    public static final String MARGEM_COTA_PERCENTUAL = "MARGEM_COTA_PERCENTUAL";
    /** Horas necessárias para preparar um carro vindo de outra filial. */
    public static final String HORAS_PREPARO_TRANSFERENCIA = "HORAS_PREPARO_TRANSFERENCIA";

    /** Acesso à tabela de parâmetros. */
    private final ParametroSistemaDAO dao;

    /**
     * Cria o leitor de parâmetros sobre o acesso à tabela informado.
     *
     * @param dao {@link #dao}
     */
    public Parametros(ParametroSistemaDAO dao) {
        this.dao = dao;
    }

    /**
     * Obtém valor do parâmetro como número decimal.
     *
     * @param chave nome do parâmetro
     * @return valor do parâmetro como número decimal
     */
    public BigDecimal decimal(String chave) {
        return new BigDecimal(this.texto(chave).trim());
    }

    /**
     * Obtém valor do parâmetro como número inteiro.
     *
     * @param chave nome do parâmetro
     * @return valor do parâmetro como número inteiro
     */
    public int inteiro(String chave) {
        return Integer.parseInt(this.texto(chave).trim());
    }

    /**
     * Obtém valor do parâmetro como texto.
     *
     * @param chave nome do parâmetro
     * @return valor do parâmetro como texto
     */
    public String texto(String chave) {
        return this.dao.buscarPorChave(chave)
                .map(ParametroSistema::getValor)
                .orElseThrow(() -> new RegraNegocioException("Parâmetro do sistema não configurado: " + chave));
    }
}
