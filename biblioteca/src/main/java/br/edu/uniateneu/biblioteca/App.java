package br.edu.uniateneu.biblioteca;

import br.edu.uniateneu.biblioteca.controller.BibliotecaController;
import br.edu.uniateneu.biblioteca.view.TelaLoginView;
import br.edu.uniateneu.biblioteca.view.TelaPrincipalView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Classe de entrada da aplicação JavaFX.
 */
public class App extends Application {

    private final BibliotecaController controller = new BibliotecaController();
    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        exibirTelaLogin();
        primaryStage.show();
    }

    private void exibirTelaLogin() {
        TelaLoginView telaLogin = new TelaLoginView(controller, usuario -> exibirTelaPrincipal());
        Scene scene = new Scene(telaLogin.criarLayout(), 420, 320);

        primaryStage.setTitle("Sistema de Biblioteca - Login");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.centerOnScreen();
    }

    private void exibirTelaPrincipal() {
        TelaPrincipalView telaPrincipal = new TelaPrincipalView(controller, this::exibirTelaLogin);
        Scene scene = new Scene(telaPrincipal.criarLayout(), 960, 620);

        primaryStage.setTitle("Sistema de Biblioteca - Painel Principal");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
