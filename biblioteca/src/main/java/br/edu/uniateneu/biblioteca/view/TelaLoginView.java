package br.edu.uniateneu.biblioteca.view;

import br.edu.uniateneu.biblioteca.controller.BibliotecaController;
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

import java.util.Optional;
import java.util.function.Consumer;

/**
 * Tela de Login em JavaFX integrada à entidade Usuario do pacote model.
 */
public class TelaLoginView {

    private final BibliotecaController controller;
    private final Consumer<Usuario> onLoginSucesso;

    public TelaLoginView() {
        this(new BibliotecaController(), null);
    }

    public TelaLoginView(BibliotecaController controller, Consumer<Usuario> onLoginSucesso) {
        this.controller = controller;
        this.onLoginSucesso = onLoginSucesso;
    }

    public VBox criarLayout() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(25));
        root.setAlignment(Pos.CENTER);

        // Título da Tela
        Label lblTitulo = new Label("Acesso ao Sistema de Biblioteca");
        lblTitulo.setFont(Font.font("System", FontWeight.BOLD, 16));

        Label lblSubtitulo = new Label("Informe suas credenciais para continuar");
        lblSubtitulo.setTextFill(Color.DIMGRAY);

        // Formulário em Grid
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setAlignment(Pos.CENTER);

        Label lblEmail = new Label("E-mail:");
        TextField txtEmail = new TextField();
        txtEmail.setPromptText("Digite seu e-mail");
        txtEmail.setPrefWidth(220);

        Label lblPass = new Label("Senha:");
        PasswordField txtPass = new PasswordField();
        txtPass.setPromptText("Digite sua senha");
        txtPass.setPrefWidth(220);

        grid.add(lblEmail, 0, 0);
        grid.add(txtEmail, 1, 0);
        grid.add(lblPass, 0, 1);
        grid.add(txtPass, 1, 1);

        // Botão e Mensagem de Feedback
        Button btnEntrar = new Button("Entrar");
        btnEntrar.setMaxWidth(Double.MAX_VALUE);
        btnEntrar.setDefaultButton(true);

        Label lblFeedback = new Label();
        lblFeedback.setWrapText(true);

        Label lblDica = new Label("Teste: admin@uniateneu.edu.br / 1234");
        lblDica.setFont(Font.font("System", 11));
        lblDica.setTextFill(Color.GRAY);

        // Evento de Clique do Botão (Conexão View -> Controller -> Model)
        btnEntrar.setOnAction(e -> {
            String emailDigitado = txtEmail.getText();
            String senhaDigitada = txtPass.getText();

            if (emailDigitado.isBlank() || senhaDigitada.isBlank()) {
                lblFeedback.setText("Por favor, preencha todos os campos.");
                lblFeedback.setTextFill(Color.RED);
                return;
            }

            Optional<Usuario> autenticado = controller.autenticar(emailDigitado, senhaDigitada);
            if (autenticado.isPresent()) {
                Usuario usuario = autenticado.get();
                lblFeedback.setText("Bem-vindo(a), " + usuario.getNome() + " (" + usuario.getPerfil().getDescricao() + ")!");
                lblFeedback.setTextFill(Color.GREEN);

                if (onLoginSucesso != null) {
                    onLoginSucesso.accept(usuario);
                }
            } else {
                lblFeedback.setText("Credenciais inválidas ou usuário inativo.");
                lblFeedback.setTextFill(Color.RED);
            }
        });

        root.getChildren().addAll(lblTitulo, lblSubtitulo, grid, btnEntrar, lblFeedback, lblDica);
        return root;
    }
}
