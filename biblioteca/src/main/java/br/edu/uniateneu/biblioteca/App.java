package br.edu.uniateneu.biblioteca;

import br.edu.uniateneu.biblioteca.controller.EmprestimoController;
import br.edu.uniateneu.biblioteca.controller.LivroController;
import br.edu.uniateneu.biblioteca.controller.LoginController;
import br.edu.uniateneu.biblioteca.model.Usuario;
import br.edu.uniateneu.biblioteca.view.TelaLoginView;
import br.edu.uniateneu.biblioteca.view.TelaPrincipalView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    private static final String CSS_PATH = "/styles/biblioteca.css";

    private LoginController loginController;
    private LivroController livroController;
    private EmprestimoController emprestimoController;
    private Stage primaryStage;

    @Override
    public void init() {
        this.loginController = new LoginController();
        this.livroController = new LivroController();
        this.emprestimoController = new EmprestimoController();
        this.livroController.setVerificadorEmprestimoAtivo(this.emprestimoController::possuiEmprestimoAtivo);
        this.emprestimoController.carregarDadosIniciais(loginController, livroController);
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        mostrarTelaLogin();
        primaryStage.show();
    }

    private void mostrarTelaLogin() {
        TelaLoginView telaLogin = new TelaLoginView(loginController, this::mostrarTelaPrincipal);
        Scene cenaLogin = new Scene(telaLogin, 540, 680);
        aplicarEstilos(cenaLogin);

        primaryStage.setTitle("Biblioteca UniAteneu — Login");
        primaryStage.setMinWidth(480);
        primaryStage.setMinHeight(640);
        primaryStage.setScene(cenaLogin);
        primaryStage.sizeToScene();
        primaryStage.centerOnScreen();
    }

    private void mostrarTelaPrincipal(Usuario usuarioAutenticado) {
        TelaPrincipalView telaPrincipal = new TelaPrincipalView(
                usuarioAutenticado,
                loginController,
                livroController,
                emprestimoController,
                this::mostrarTelaLogin
        );
        Scene cenaPrincipal = new Scene(telaPrincipal, 1120, 720);
        aplicarEstilos(cenaPrincipal);

        String nomeUsuario = usuarioAutenticado != null ? usuarioAutenticado.getNome() : "";
        primaryStage.setTitle("Biblioteca UniAteneu — " + nomeUsuario);
        primaryStage.setMinWidth(920);
        primaryStage.setMinHeight(620);
        primaryStage.setScene(cenaPrincipal);
        primaryStage.sizeToScene();
        primaryStage.centerOnScreen();
    }

    private void aplicarEstilos(Scene scene) {
        var cssUrl = App.class.getResource(CSS_PATH);
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}