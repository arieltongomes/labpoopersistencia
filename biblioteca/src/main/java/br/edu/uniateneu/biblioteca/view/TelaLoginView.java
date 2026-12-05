package br.edu.uniateneu.biblioteca.view;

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
    private final Navegador navegador;
    private final LoginController controller = new LoginController();

    public TelaLoginView(Navegador navegador) {
        this.navegador = navegador;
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

        Label lblFeedback = new Label();
        lblFeedback.setWrapText(true);

        btnEntrar.setOnAction(e -> {
            String emailDigitado = txtEmail.getText();
            String senhaDigitada = txtPass.getText();

            if (emailDigitado.isBlank() || senhaDigitada.isEmpty()) {
                lblFeedback.setText("Por favor, preencha todos os campos.");
                lblFeedback.setTextFill(Color.RED);
                return;
            }

            Usuario usuario = controller.autenticar(emailDigitado, senhaDigitada);
            if (usuario != null) {
                navegador.irParaMenu(usuario);
            } else {
                lblFeedback.setText("Credenciais inválidas ou usuário inativo.");
                lblFeedback.setTextFill(Color.RED);
            }
        });

        root.getChildren().addAll(lblTitulo, grid, btnEntrar, lblFeedback);
        return root;
    }
}
