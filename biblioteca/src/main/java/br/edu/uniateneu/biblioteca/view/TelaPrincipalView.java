package br.edu.uniateneu.biblioteca.view;

import org.springframework.stereotype.Component;

import br.edu.uniateneu.biblioteca.model.Livro;
import br.edu.uniateneu.biblioteca.model.Usuario;
import br.edu.uniateneu.biblioteca.repository.LivroRepository;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

@Component
public class TelaPrincipalView {

	private final LivroRepository livroRepository;
	private final CadastroLivroView cadastroLivroView;
	private final ConsultaAcervoView consultaAcervoView;
	private final EmprestimoView emprestimoView;
	private final TableView<Livro> tabela = new TableView<>();

	public TelaPrincipalView(LivroRepository livroRepository, CadastroLivroView cadastroLivroView,
			ConsultaAcervoView consultaAcervoView, EmprestimoView emprestimoView) {
		this.livroRepository = livroRepository;
		this.cadastroLivroView = cadastroLivroView;
		this.consultaAcervoView = consultaAcervoView;
		this.emprestimoView = emprestimoView;
	}

	public void mostrar(Stage stage, Usuario usuario, Runnable aoVoltar) {
		Label titulo = new Label("Consulta de Acervo");
		titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

		tabela.getColumns().clear();
		tabela.getColumns().add(coluna("ID", "id", 60));
		tabela.getColumns().add(coluna("Titulo", "titulo", 250));
		tabela.getColumns().add(coluna("Autor", "autor", 180));
		tabela.getColumns().add(coluna("ISBN", "isbn", 140));
		tabela.getColumns().add(coluna("Paginas", "numeroPaginas", 80));
		tabela.getColumns().add(coluna("Disponivel", "disponivel", 90));
		tabela.setPlaceholder(new Label("Nenhum livro cadastrado."));

		Button atualizar = new Button("Atualizar");
		atualizar.setOnAction(e -> carregarLivros());

		Button voltar = new Button("Voltar ao menu");
		voltar.setOnAction(e -> aoVoltar.run());

		Label logado = new Label("Logado como: " + usuario.getNome() + " (" + usuario.getPerfil().getDescricao() + ")");
		Region espaco = new Region();
		HBox.setHgrow(espaco, Priority.ALWAYS);

		Button novoLivro = new Button("Novo livro");
		novoLivro.setOnAction(e -> cadastroLivroView.abrir(stage, this::carregarLivros));

		Button consultar = new Button("Consultar acervo");
		consultar.setOnAction(e -> consultaAcervoView.abrir(stage));

		Button emprestimo = new Button("Novo emprestimo");
		emprestimo.setOnAction(e -> emprestimoView.abrir(stage, this::carregarLivros));

		BorderPane raiz = new BorderPane();
		raiz.setPadding(new Insets(15));
		raiz.setTop(titulo);
		raiz.setCenter(tabela);
		
		raiz.setBottom(new HBox(10, atualizar, espaco, logado, voltar));

		raiz.setBottom(new HBox(10, novoLivro, consultar, emprestimo, atualizar));

		BorderPane.setMargin(tabela, new Insets(10, 0, 10, 0));

		carregarLivros();

		stage.setTitle("Biblioteca - Consulta de Acervo");
		stage.setScene(new Scene(raiz, 850, 500));
		stage.setResizable(true);
		stage.show();
	}

	private void carregarLivros() {
		tabela.setItems(FXCollections.observableArrayList(livroRepository.findAll()));
	}

	private TableColumn<Livro, Object> coluna(String titulo, String propriedade, double largura) {
		TableColumn<Livro, Object> coluna = new TableColumn<>(titulo);
		coluna.setCellValueFactory(new PropertyValueFactory<>(propriedade));
		coluna.setPrefWidth(largura);
		return coluna;
	}
}
