package br.cefet.vocealuga.model.entity.enums;

/**
 * Classe de uma ocorrência registrada no histórico do cliente.
 */
public enum TipoOcorrencia {

    /** Acidente. */
    ACIDENTE("Acidente"),

    /** Problema de pagamento. */
    PAGAMENTO("Problema de pagamento"),

    /** Outra. */
    OUTRA("Outra"),

    /** Não comparecimento. */
    NAO_COMPARECIMENTO("Não comparecimento"),

    /** Notificação de atraso. */
    NOTIFICACAO_ATRASO("Notificação de atraso"),

    /** Acionamento de seguradora e polícia. */
    ACIONAMENTO_SEGURADORA_POLICIA("Acionamento de seguradora e polícia");

    /** Texto exibido nas telas. */
    private final String descricao;

    /**
     * Cria a constante com a descrição informada.
     *
     * @param descricao {@link #descricao}
     */
    TipoOcorrencia(String descricao) {
        this.descricao = descricao;
    }

    /**
     * Retorna o texto usado para exibir o valor nas telas.
     *
     * @return descrição legível do valor
     */
    public String getDescricao() {
        return this.descricao;
    }

    @Override
    public String toString() {
        return this.descricao;
    }
}
