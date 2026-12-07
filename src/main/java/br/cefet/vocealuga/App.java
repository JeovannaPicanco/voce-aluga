package br.cefet.vocealuga;

import br.cefet.vocealuga.controller.Navegador;
import br.cefet.vocealuga.model.Modelos;
import br.cefet.vocealuga.model.data.factory.DAOFactory;
import java.time.Clock;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Ponto de entrada da aplicação Você Aluga.
 * <p>
 * Cria o Model (o conjunto de {@link Modelos}) e o {@link Navegador}, que abre a
 * primeira visão. Cada visão recebe seu controlador já ligado ao Model.
 */
public class App extends Application {

    @Override
    public void start(Stage palco) {
        Modelos modelos = new Modelos(DAOFactory.getDAOFactory(), Clock.systemDefaultZone());
        Navegador navegador = new Navegador(palco, modelos);
        palco.setTitle("Você Aluga");
        navegador.abrirLogin();
        palco.show();
    }

    /**
     * Inicia a aplicação JavaFX.
     *
     * @param args argumentos de linha de comando, repassados ao JavaFX
     */
    public static void main(String[] args) {
        launch(args);
    }
}
