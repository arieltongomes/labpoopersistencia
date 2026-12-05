package br.edu.uniateneu.biblioteca.view;

import org.springframework.stereotype.Component;

import br.edu.uniateneu.biblioteca.model.Usuario;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

@Component
public class TelaMenuView {

	private final CadastroLivroView cadastroLivroView;
	private final EmprestimoView emprestimoView;

	public TelaMenuView(CadastroLivroView cadastroLivroView, EmprestimoView emprestimoView) {
		this.cadastroLivroView = cadastroLivroView;
		this.emprestimoView = emprestimoView;
	}

	public void mostrar(Stage stage, Usuario usuario, Runnable aoConsultarAcervo, Runnable aoSair) {
		Label titulo = new Label("Menu Principal");
		titulo.setFont(Font.font("System", FontWeight.BOLD, 20));

		Label boasVindas = new Label("Bem-vindo(a), " + usuario.getNome() + " (" + usuario.getPerfil().getDescricao() + ")");

		Button btnCadastro = botao("Cadastro de Livros");
		btnCadastro.setOnAction(e -> cadastroLivroView.abrir(stage, () -> {}));

		Button btnAcervo = botao("Consulta de Acervo");
		btnAcervo.setOnAction(e -> aoConsultarAcervo.run());

		Button btnEmprestimos = botao("Registro de Emprestimos");
		btnEmprestimos.setOnAction(e -> emprestimoView.abrir(stage, () -> {}));

		Button btnSair = botao("Sair");
		btnSair.setOnAction(e -> aoSair.run());

		VBox raiz = new VBox(12, titulo, boasVindas, btnCadastro, btnAcervo, btnEmprestimos, btnSair);
		raiz.setPadding(new Insets(25));
		raiz.setAlignment(Pos.CENTER);

		stage.setTitle("Sistema de Biblioteca - Menu");
		stage.setScene(new Scene(raiz, 400, 380));
		stage.setResizable(false);
		stage.show();
	}

	private Button botao(String texto) {
		Button botao = new Button(texto);
		botao.setMaxWidth(Double.MAX_VALUE);
		return botao;
	}
}
