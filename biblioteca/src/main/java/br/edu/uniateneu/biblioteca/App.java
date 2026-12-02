package br.edu.uniateneu.biblioteca;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import br.edu.uniateneu.biblioteca.view.TelaLoginView;

/**
 * Classe de entrada da aplicação JavaFX.
 */
public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        TelaLoginView telaLogin = new TelaLoginView();
        Scene scene = new Scene(telaLogin.criarLayout(), 400, 300);

        primaryStage.setTitle("Sistema de Biblioteca - Login");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}