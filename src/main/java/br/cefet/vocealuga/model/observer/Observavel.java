package br.cefet.vocealuga.model.observer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Objeto cujo estado pode ser acompanhado por {@link Observador}es.
 * <p>
 * Os Models estendem esta classe e chamam {@link #notificarObservadores()} após
 * cada alteração, sem saber quantas nem quais visões estão exibindo seu estado.
 */
public abstract class Observavel {

    /** Observadores registrados. */
    private final List<Observador> observadores = new CopyOnWriteArrayList<>();

    /**
     * Registra um observador. Registrar o mesmo observador duas vezes não tem efeito.
     *
     * @param observador interessado nas mudanças
     */
    public void adicionarObservador(Observador observador) {
        if (!observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    /**
     * Cancela o registro de um observador.
     *
     * @param observador observador a remover
     */
    public void removerObservador(Observador observador) {
        observadores.remove(observador);
    }

    /**
     * Avisa todos os observadores registrados de que o estado mudou.
     */
    protected void notificarObservadores() {
        for (Observador observador : observadores) {
            observador.atualizar(this);
        }
    }
}
