package br.edu.uniateneu.biblioteca.view;

import br.edu.uniateneu.biblioteca.controller.LoginController;
import br.edu.uniateneu.biblioteca.model.PerfilUsuario;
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

    private final LoginController loginController;

    public TelaLoginView() {
        Usuario usuarioTeste = new Usuario(
                "Administrador",
                "000.000.000-00",
                "admin@uniateneu.edu.br",
                "1234",
                PerfilUsuario.FUNCIONARIO);
        loginController = new LoginController(usuarioTeste);
    }

    public VBox criarLayout() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(28));
        root.setAlignment(Pos.CENTER);

        Label titulo = new Label("Acesso ao Sistema de Biblioteca");
        titulo.setFont(Font.font("System", FontWeight.BOLD, 18));

        GridPane formulario = new GridPane();
        formulario.setHgap(12);
        formulario.setVgap(12);
        formulario.setAlignment(Pos.CENTER);

        Label emailLabel = new Label("E-mail:");
        TextField emailField = new TextField();
        emailField.setPromptText("Digite seu e-mail");
        emailField.setPrefColumnCount(22);

        Label senhaLabel = new Label("Senha:");
        PasswordField senhaField = new PasswordField();
        senhaField.setPromptText("Digite sua senha");

        formulario.add(emailLabel, 0, 0);
        formulario.add(emailField, 1, 0);
        formulario.add(senhaLabel, 0, 1);
        formulario.add(senhaField, 1, 1);

        Button entrarButton = new Button("Entrar");
        entrarButton.setMaxWidth(Double.MAX_VALUE);
        entrarButton.setDefaultButton(true);

        Label feedback = new Label();
        feedback.setWrapText(true);
        feedback.setAlignment(Pos.CENTER);

        entrarButton.setOnAction(event -> {
            String email = emailField.getText().trim();
            String senha = senhaField.getText();

            if (email.isEmpty() || senha.isEmpty()) {
                mostrarFeedback(feedback, "Por favor, preencha todos os campos.", Color.RED);
                return;
            }

            if (loginController.autenticar(email, senha)) {
                Usuario usuario = loginController.getUsuarioAutenticado();
                mostrarFeedback(feedback,
                        "Bem-vindo(a), " + usuario.getNome() + " ("
                                + usuario.getPerfil().getDescricao() + ")!",
                        Color.GREEN);
            } else {
                mostrarFeedback(feedback, "Credenciais inválidas ou usuário inativo.", Color.RED);
            }
        });

        Label dica = new Label("Acesso de demonstração: admin@uniateneu.edu.br / 1234");
        dica.setTextFill(Color.GRAY);

        root.getChildren().addAll(titulo, formulario, entrarButton, feedback, dica);
        return root;
    }

    private void mostrarFeedback(Label feedback, String mensagem, Color cor) {
        feedback.setText(mensagem);
        feedback.setTextFill(cor);
    }
}
