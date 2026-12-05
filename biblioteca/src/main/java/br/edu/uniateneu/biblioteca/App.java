package br.edu.uniateneu.biblioteca;

import br.edu.uniateneu.biblioteca.view.TelaLoginView;
import br.edu.uniateneu.biblioteca.view.TelaPrincipalView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Classe de entrada da aplicacao JavaFX. */
public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        TelaLoginView telaLogin = new TelaLoginView(usuario -> {
            primaryStage.setScene(new Scene(new TelaPrincipalView(usuario).criarLayout(), 700, 520));
            primaryStage.setTitle("Sistema de Biblioteca - " + usuario.getNome());
            primaryStage.setResizable(true);
            primaryStage.centerOnScreen();
        });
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
