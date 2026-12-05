package br.edu.uniateneu.biblioteca.view;

import java.util.function.Consumer;

import org.springframework.stereotype.Component;

import br.edu.uniateneu.biblioteca.controller.LoginController;
import br.edu.uniateneu.biblioteca.model.Usuario;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

@Component
public class TelaLoginView {

	private final LoginController loginController;

	public TelaLoginView(LoginController loginController) {
		this.loginController = loginController;
	}

	public void mostrar(Stage stage, Consumer<Usuario> aoAutenticar) {
		stage.setTitle("Sistema de Biblioteca - Login");
		stage.setScene(new Scene(criarLayout(aoAutenticar), 400, 300));
		stage.setResizable(false);
		stage.show();
	}

	private VBox criarLayout(Consumer<Usuario> aoAutenticar) {
		VBox root = new VBox(15);
		root.setPadding(new Insets(20));
		root.setAlignment(Pos.CENTER);

		Label lblTitulo = new Label("Acesso ao Sistema de Biblioteca");
		lblTitulo.setFont(Font.font("System", FontWeight.BOLD, 16));

		TextField txtEmail = new TextField();
		txtEmail.setPromptText("Digite seu e-mail");
		PasswordField txtPass = new PasswordField();
		txtPass.setPromptText("Digite sua senha");

		GridPane grid = new GridPane();
		grid.setHgap(10);
		grid.setVgap(10);
		grid.setAlignment(Pos.CENTER);
		grid.add(new Label("E-mail:"), 0, 0);
		grid.add(txtEmail, 1, 0);
		grid.add(new Label("Senha:"), 0, 1);
		grid.add(txtPass, 1, 1);

		Button btnEntrar = new Button("Entrar");
		btnEntrar.setMaxWidth(Double.MAX_VALUE);
		btnEntrar.setDefaultButton(true);

		Label lblFeedback = new Label();
		lblFeedback.setWrapText(true);

		btnEntrar.setOnAction(e -> {
			String email = txtEmail.getText();
			String senha = txtPass.getText();

			if (!loginController.camposPreenchidos(email, senha)) {
				erro(lblFeedback, LoginController.MSG_CAMPOS_VAZIOS);
				return;
			}

			try {
				loginController.autenticar(email, senha).ifPresentOrElse(
						aoAutenticar,
						() -> {
							erro(lblFeedback, LoginController.MSG_INVALIDO);
							txtPass.clear();
						});
			} catch (RuntimeException ex) {
				erro(lblFeedback, "Erro ao acessar o banco de dados.");
			}
		});

		root.getChildren().addAll(lblTitulo, grid, btnEntrar, lblFeedback);
		return root;
	}

	private void erro(Label lbl, String mensagem) {
		lbl.setText(mensagem);
		lbl.setTextFill(Color.RED);
	}
}
