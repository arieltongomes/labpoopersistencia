package br.edu.uniateneu.biblioteca.view;

import br.edu.uniateneu.biblioteca.controller.AuthController;
import br.edu.uniateneu.biblioteca.model.Usuario;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/**
 * Tela de login da biblioteca em JavaFX integrada ao {@link AuthController}.
 */
public class TelaLoginView extends VBox {

    private final AuthController authController;
    private final Consumer<Usuario> onLoginSuccess;

    private final TextField txtEmail;
    private final PasswordField txtSenha;
    private final Button btnEntrar;
    private final Label lblFeedback;

    public TelaLoginView() {
        this(new AuthController(), null);
    }

    public TelaLoginView(AuthController authController, Consumer<Usuario> onLoginSuccess) {
        this.authController = authController;
        this.onLoginSuccess = onLoginSuccess;

        setSpacing(8);
        setPadding(new Insets(20));
        setAlignment(Pos.CENTER_LEFT);

        Label lblTitulo = new Label("Biblioteca - Acesso ao Sistema");
        lblTitulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Label lblEmail = new Label("E-mail:");
        txtEmail = new TextField();
        txtEmail.setPromptText("Digite seu e-mail");

        Label lblSenha = new Label("Senha:");
        txtSenha = new PasswordField();
        txtSenha.setPromptText("Digite sua senha");

        btnEntrar = new Button("Entrar");
        btnEntrar.setDefaultButton(true);
        btnEntrar.setMaxWidth(Double.MAX_VALUE);
        btnEntrar.setOnAction(event -> autenticar());

        lblFeedback = new Label();
        lblFeedback.setWrapText(true);

        getChildren().addAll(
                lblTitulo,
                lblEmail,
                txtEmail,
                lblSenha,
                txtSenha,
                btnEntrar,
                lblFeedback
        );
    }

    private void autenticar() {
        try {
            Usuario usuario = authController.autenticar(txtEmail.getText(), txtSenha.getText());
            ViewUtils.exibirSucesso(
                    lblFeedback,
                    "Login realizado: " + usuario.getNome() + " (" + usuario.getPerfil().getDescricao() + ")"
            );
            if (onLoginSuccess != null) {
                onLoginSuccess.accept(usuario);
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            ViewUtils.exibirErro(lblFeedback, ex.getMessage());
        }
    }
}
