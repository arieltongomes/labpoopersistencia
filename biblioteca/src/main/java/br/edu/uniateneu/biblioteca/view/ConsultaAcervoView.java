package br.edu.uniateneu.biblioteca.view;

import org.springframework.stereotype.Component;

import br.edu.uniateneu.biblioteca.model.Livro;
import br.edu.uniateneu.biblioteca.repository.LivroRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

@Component
public class ConsultaAcervoView {

	private final LivroRepository livroRepository;

	public ConsultaAcervoView(LivroRepository livroRepository) {
		this.livroRepository = livroRepository;
	}

	public void abrir(Stage dono) {
		Stage stage = new Stage();
		stage.initOwner(dono);
		stage.initModality(Modality.APPLICATION_MODAL);

		ObservableList<Livro> livros = FXCollections.observableArrayList(livroRepository.findAll());
		FilteredList<Livro> filtrados = new FilteredList<>(livros, l -> true);

		TextField filtro = new TextField();
		filtro.setPromptText("Filtrar por titulo, autor ou ISBN");
		HBox.setHgrow(filtro, Priority.ALWAYS);
		filtro.textProperty().addListener((obs, antigo, novo) -> {
			String busca = novo == null ? "" : novo.trim().toLowerCase();
			filtrados.setPredicate(l -> busca.isEmpty()
					|| contem(l.getTitulo(), busca)
					|| contem(l.getAutor(), busca)
					|| contem(l.getIsbn(), busca));
		});

		TableView<Livro> tabela = new TableView<>(filtrados);
		tabela.getColumns().add(coluna("ID", "id", 60));
		tabela.getColumns().add(coluna("Titulo", "titulo", 250));
		tabela.getColumns().add(coluna("Autor", "autor", 180));
		tabela.getColumns().add(coluna("ISBN", "isbn", 140));
		tabela.getColumns().add(coluna("Paginas", "numeroPaginas", 80));
		tabela.getColumns().add(coluna("Disponivel", "disponivel", 90));
		tabela.setPlaceholder(new Label("Nenhum livro encontrado."));
		VBox.setVgrow(tabela, Priority.ALWAYS);

		Button atualizar = new Button("Atualizar");
		atualizar.setOnAction(e -> livros.setAll(livroRepository.findAll()));

		Button fechar = new Button("Fechar");
		fechar.setCancelButton(true);
		fechar.setOnAction(e -> stage.close());

		Label cabecalho = new Label("Consulta de acervo");
		cabecalho.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

		HBox barraFiltro = new HBox(10, new Label("Busca"), filtro, atualizar);
		barraFiltro.setAlignment(Pos.CENTER_LEFT);

		HBox botoes = new HBox(10, fechar);
		botoes.setAlignment(Pos.CENTER_RIGHT);

		VBox raiz = new VBox(10, cabecalho, barraFiltro, tabela, botoes);
		raiz.setPadding(new Insets(15));

		stage.setTitle("Biblioteca - Consulta de acervo");
		stage.setScene(new Scene(raiz, 850, 500));
		stage.showAndWait();
	}

	private boolean contem(String valor, String busca) {
		return valor != null && valor.toLowerCase().contains(busca);
	}

	private TableColumn<Livro, Object> coluna(String titulo, String propriedade, double largura) {
		TableColumn<Livro, Object> coluna = new TableColumn<>(titulo);
		coluna.setCellValueFactory(new PropertyValueFactory<>(propriedade));
		coluna.setPrefWidth(largura);
		return coluna;
	}
}
