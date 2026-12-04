
package br.edu.uniateneu.biblioteca;

import br.edu.uniateneu.biblioteca.view.TelaLoginView;
import br.edu.uniateneu.biblioteca.view.TelaMenuView;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    private Stage janelaPrincipal;

    @Override
    public void start(Stage primaryStage) {

        janelaPrincipal = primaryStage;

        mostrarLogin();

        janelaPrincipal.setTitle("Sistema de Biblioteca");
        janelaPrincipal.setResizable(false);
        janelaPrincipal.show();
    }

    private void mostrarLogin() {

        TelaLoginView telaLogin = new TelaLoginView(
            () -> mostrarMenu()
        );

        Scene cena = telaLogin.criarTela();

        janelaPrincipal.setScene(cena);
    }

    private void mostrarMenu() {

        TelaMenuView telaMenu = new TelaMenuView(
            () -> mostrarLogin()
        );

        Scene cena = telaMenu.criarTela();

        janelaPrincipal.setScene(cena);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
