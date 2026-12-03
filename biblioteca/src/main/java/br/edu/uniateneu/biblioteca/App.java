package br.edu.uniateneu.biblioteca;

import br.edu.uniateneu.biblioteca.controller.BibliotecaController;
import br.edu.uniateneu.biblioteca.controller.LoginController;
import br.edu.uniateneu.biblioteca.model.Usuario;
import br.edu.uniateneu.biblioteca.view.TelaLoginView;
import br.edu.uniateneu.biblioteca.view.TelaPrincipalView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Classe de entrada da aplicação JavaFX.
 */
public class App extends Application {

    private final LoginController loginController = new LoginController();
    private final BibliotecaController bibliotecaController = new BibliotecaController();

    @Override
    public void start(Stage primaryStage) {
        mostrarTelaLogin(primaryStage);
        primaryStage.show();
    }

    private void mostrarTelaLogin(Stage stage) {
        TelaLoginView telaLogin = new TelaLoginView(
                loginController,
                usuario -> mostrarTelaPrincipal(stage, usuario)
        );
        stage.setTitle("Sistema de Biblioteca - Login");
        stage.setScene(new Scene(telaLogin.criarLayout(), 420, 320));
        stage.setResizable(false);
    }

    private void mostrarTelaPrincipal(Stage stage, Usuario usuario) {
        TelaPrincipalView telaPrincipal = new TelaPrincipalView(
                usuario,
                bibliotecaController,
                () -> mostrarTelaLogin(stage)
        );
        stage.setTitle("Sistema de Biblioteca - Acervo");
        stage.setScene(new Scene(telaPrincipal.criarLayout(), 860, 560));
        stage.setResizable(true);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
