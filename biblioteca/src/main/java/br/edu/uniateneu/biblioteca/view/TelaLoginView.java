package br.edu.uniateneu.biblioteca.view;

import java.util.function.Consumer;

import br.edu.uniateneu.biblioteca.controller.LoginController;
import br.edu.uniateneu.biblioteca.model.Usuario;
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

public class TelaLoginView {

    private final LoginController controller = new LoginController();

    private final Consumer<Usuario> aoEntrar;

    public TelaLoginView(Consumer<Usuario> aoEntrar) {
        this.aoEntrar = aoEntrar;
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

        TextField txtEmail = new TextField();
        txtEmail.setPromptText("Digite seu e-mail");
        PasswordField txtSenha = new PasswordField();
        txtSenha.setPromptText("Digite sua senha");

        grid.add(new Label("E-mail:"), 0, 0);
        grid.add(txtEmail, 1, 0);
        grid.add(new Label("Senha:"), 0, 1);
        grid.add(txtSenha, 1, 1);

        Button btnEntrar = new Button("Entrar");
        btnEntrar.setMaxWidth(Double.MAX_VALUE);
        btnEntrar.setDefaultButton(true);

        Label lblFeedback = new Label();
        lblFeedback.setWrapText(true);

        btnEntrar.setOnAction(e -> {
            String email = txtEmail.getText();
            String senha = txtSenha.getText();

            if (email.isBlank() || senha.isEmpty()) {
                lblFeedback.setText("Por favor, preencha todos os campos.");
                lblFeedback.setTextFill(Color.RED);
                return;
            }

            Usuario usuario = controller.autenticar(email, senha);
            if (usuario != null) {
                aoEntrar.accept(usuario);
            } else {
                lblFeedback.setText("Credenciais inválidas ou usuário inativo.");
                lblFeedback.setTextFill(Color.RED);
            }
        });

        root.getChildren().addAll(lblTitulo, grid, btnEntrar, lblFeedback);
        return root;
    }
}
