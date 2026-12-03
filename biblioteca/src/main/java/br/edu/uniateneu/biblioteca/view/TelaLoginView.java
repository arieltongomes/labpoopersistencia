package br.edu.uniateneu.biblioteca.view;

import br.edu.uniateneu.biblioteca.controller.LoginController;
import br.edu.uniateneu.biblioteca.controller.LoginController.ResultadoLogin;
import br.edu.uniateneu.biblioteca.model.Usuario;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Interface gráfica JavaFX da tela de login integrada ao {@link LoginController}.
 */
public class TelaLoginView {

    private final LoginController loginController;
    private final Consumer<Usuario> aoAutenticar;

    public TelaLoginView() {
        this(new LoginController(), null);
    }

    public TelaLoginView(LoginController loginController) {
        this(loginController, null);
    }

    public TelaLoginView(LoginController loginController, Consumer<Usuario> aoAutenticar) {
        this.loginController = loginController;
        this.aoAutenticar = aoAutenticar;
    }

    public VBox criarLayout() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        Label lblTitulo = new Label("Acesso ao Sistema de Biblioteca");
        lblTitulo.setFont(Font.font("System", FontWeight.BOLD, 16));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setAlignment(Pos.CENTER);

        Label lblEmail = new Label("E-mail:");
        TextField txtEmail = new TextField();
        txtEmail.setPromptText("Digite seu e-mail");

        Label lblPass = new Label("Senha:");
        PasswordField txtPass = new PasswordField();
        txtPass.setPromptText("Digite sua senha");

        grid.add(lblEmail, 0, 0);
        grid.add(txtEmail, 1, 0);
        grid.add(lblPass, 0, 1);
        grid.add(txtPass, 1, 1);

        Button btnEntrar = new Button("Entrar");
        btnEntrar.setMaxWidth(Double.MAX_VALUE);
        btnEntrar.setDefaultButton(true);

        Label lblDica = new Label("Teste padrão: admin@uniateneu.edu.br / 1234");
        lblDica.setFont(Font.font("System", 11));
        lblDica.setTextFill(Color.GRAY);

        Label lblFeedback = new Label();
        lblFeedback.setWrapText(true);

        btnEntrar.setOnAction(e -> {
            ResultadoLogin resultado = loginController.autenticar(txtEmail.getText(), txtPass.getText());
            lblFeedback.setText(resultado.mensagem());
            lblFeedback.setTextFill(resultado.sucesso() ? Color.GREEN : Color.RED);
            if (resultado.sucesso() && aoAutenticar != null) {
                aoAutenticar.accept(resultado.usuario());
            }
        });

        root.getChildren().addAll(lblTitulo, grid, btnEntrar, lblDica, lblFeedback);
        return root;
    }
}
