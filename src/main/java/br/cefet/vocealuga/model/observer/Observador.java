package br.cefet.vocealuga.model.observer;

/**
 * Objeto interessado em ser avisado quando o estado de um {@link Observavel} muda.
 * <p>
 * Papel do Observer no padrão GoF: as visões e controladores se registram no
 * Model e, ao serem notificados, consultam o Model novamente para se atualizar.
 */
public interface Observador {

    /**
     * Chamado pelo objeto observado depois que seu estado foi alterado.
     *
     * @param origem objeto que mudou
     */
    void atualizar(Observavel origem);
}
