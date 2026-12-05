package br.edu.uniateneu.biblioteca;

import br.edu.uniateneu.biblioteca.view.Navegador;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage primaryStage) {
        Navegador navegador = new Navegador(primaryStage);
        navegador.irParaLogin();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
