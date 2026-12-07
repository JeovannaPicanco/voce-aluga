package br.cefet.vocealuga.model.shared;

/**
 * Falha de acesso à fonte de dados.
 * <p>
 * Encapsula as exceções específicas do mecanismo de persistência para que o
 * restante da aplicação não dependa delas.
 */
public class PersistenciaException extends RuntimeException {

    /**
     * Cria a exceção com a mensagem e a causa informadas.
     *
     * @param mensagem descrição da falha
     * @param causa    exceção original
     */
    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

    /**
     * Cria a exceção com a mensagem informada.
     *
     * @param mensagem descrição da falha
     */
    public PersistenciaException(String mensagem) {
        super(mensagem);
    }
}
