package br.edu.uniateneu.biblioteca;

import br.edu.uniateneu.biblioteca.controller.AuthController;
import br.edu.uniateneu.biblioteca.controller.EmprestimoController;
import br.edu.uniateneu.biblioteca.controller.LivroController;
import br.edu.uniateneu.biblioteca.model.Usuario;
import br.edu.uniateneu.biblioteca.view.TelaLoginView;
import br.edu.uniateneu.biblioteca.view.TelaPrincipalView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Ponto de entrada JavaFX independente da inicialização Spring Boot em {@link BibliotecaApplication}.
 */
public class App extends Application {

    private AuthController authController;
    private LivroController livroController;
    private EmprestimoController emprestimoController;

    @Override
    public void start(Stage stage) {
        this.authController = new AuthController();
        this.livroController = new LivroController();
        this.emprestimoController = new EmprestimoController(livroController);

        exibirTelaLogin(stage);
        stage.show();
    }

    private void exibirTelaLogin(Stage stage) {
        TelaLoginView telaLogin = new TelaLoginView(
                authController,
                usuario -> exibirTelaPrincipal(stage, usuario)
        );
        stage.setTitle("Biblioteca - Login");
        stage.setScene(new Scene(telaLogin, 400, 300));
        stage.centerOnScreen();
    }

    private void exibirTelaPrincipal(Stage stage, Usuario usuarioLogado) {
        TelaPrincipalView telaPrincipal = new TelaPrincipalView(
                usuarioLogado,
                authController,
                livroController,
                emprestimoController,
                () -> exibirTelaLogin(stage)
        );
        stage.setTitle("Biblioteca - Sistema de Gestão");
        stage.setScene(new Scene(telaPrincipal, 860, 580));
        stage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
