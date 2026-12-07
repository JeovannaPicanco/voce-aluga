package br.cefet.vocealuga.model;

/**
 * Indica que uma operação foi recusada por violar uma regra de negócio.
 * <p>
 * A mensagem é escrita para ser exibida diretamente ao usuário.
 */
public class RegraNegocioException extends RuntimeException {

    /**
     * @param mensagem motivo da recusa, legível pelo usuário
     */
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
