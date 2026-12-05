package br.edu.uniateneu.biblioteca.view;

import java.time.LocalDate;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import br.edu.uniateneu.biblioteca.model.Categoria;
import br.edu.uniateneu.biblioteca.model.Livro;
import br.edu.uniateneu.biblioteca.repository.LivroRepository;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

@Component
public class CadastroLivroView {

	private final LivroRepository livroRepository;

	public CadastroLivroView(LivroRepository livroRepository) {
		this.livroRepository = livroRepository;
	}

	public void abrir(Stage dono, Runnable aoSalvar) {
		Stage stage = new Stage();
		stage.initOwner(dono);
		stage.initModality(Modality.APPLICATION_MODAL);

		TextField titulo = new TextField();
		TextField autor = new TextField();
		TextField isbn = new TextField();
		TextField paginas = new TextField();
		paginas.setTextFormatter(new TextFormatter<>(
				change -> change.getControlNewText().matches("\\d{0,6}") ? change : null));

		ComboBox<Categoria> categoria = new ComboBox<>();
		categoria.getItems().addAll(Categoria.values());
		categoria.setConverter(new StringConverter<>() {
			@Override
			public String toString(Categoria c) {
				return c == null ? "" : c.getDescricao();
			}

			@Override
			public Categoria fromString(String texto) {
				return null;
			}
		});
		categoria.setMaxWidth(Double.MAX_VALUE);

		DatePicker dataAquisicao = new DatePicker(LocalDate.now());
		dataAquisicao.setMaxWidth(Double.MAX_VALUE);

		CheckBox disponivel = new CheckBox("Disponivel para emprestimo");
		disponivel.setSelected(true);

		GridPane form = new GridPane();
		form.setHgap(10);
		form.setVgap(10);
		form.addRow(0, new Label("Titulo *"), titulo);
		form.addRow(1, new Label("Autor *"), autor);
		form.addRow(2, new Label("ISBN *"), isbn);
		form.addRow(3, new Label("Paginas"), paginas);
		form.addRow(4, new Label("Categoria"), categoria);
		form.addRow(5, new Label("Data de aquisicao *"), dataAquisicao);
		form.add(disponivel, 1, 6);
		titulo.setPrefWidth(280);

		Button salvar = new Button("Salvar");
		salvar.setDefaultButton(true);
		Button cancelar = new Button("Cancelar");
		cancelar.setCancelButton(true);
		cancelar.setOnAction(e -> stage.close());

		salvar.setOnAction(e -> {
			String erro = validar(titulo.getText(), autor.getText(), isbn.getText(), dataAquisicao.getValue());
			if (erro != null) {
				alerta(Alert.AlertType.WARNING, erro);
				return;
			}

			Livro livro = new Livro(
					titulo.getText().trim(),
					dataAquisicao.getValue(),
					disponivel.isSelected(),
					autor.getText().trim(),
					isbn.getText().trim(),
					paginas.getText().isBlank() ? null : Integer.valueOf(paginas.getText()));
			livro.setCategoria(categoria.getValue());

			try {
				livroRepository.save(livro);
			} catch (DataIntegrityViolationException ex) {
				alerta(Alert.AlertType.ERROR, "Ja existe um livro cadastrado com esse ISBN.");
				return;
			} catch (Exception ex) {
				alerta(Alert.AlertType.ERROR, "Nao foi possivel salvar o livro: " + ex.getMessage());
				return;
			}

			alerta(Alert.AlertType.INFORMATION, "Livro cadastrado com sucesso!");
			aoSalvar.run();
			stage.close();
		});

		HBox botoes = new HBox(10, cancelar, salvar);
		botoes.setAlignment(Pos.CENTER_RIGHT);

		Label cabecalho = new Label("Cadastrar livro");
		cabecalho.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

		VBox raiz = new VBox(15, cabecalho, form, botoes);
		raiz.setPadding(new Insets(20));

		stage.setTitle("Biblioteca - Novo livro");
		stage.setScene(new Scene(raiz));
		stage.setResizable(false);
		stage.showAndWait();
	}

	private String validar(String titulo, String autor, String isbn, LocalDate dataAquisicao) {
		if (titulo == null || titulo.isBlank()) return "Informe o titulo.";
		if (autor == null || autor.isBlank()) return "Informe o autor.";
		if (isbn == null || isbn.isBlank()) return "Informe o ISBN.";
		if (titulo.trim().length() > 150) return "O titulo pode ter no maximo 150 caracteres.";
		if (autor.trim().length() > 120) return "O autor pode ter no maximo 120 caracteres.";
		if (isbn.trim().length() > 20) return "O ISBN pode ter no maximo 20 caracteres.";
		if (dataAquisicao == null) return "Informe a data de aquisicao.";
		return null;
	}

	private void alerta(Alert.AlertType tipo, String mensagem) {
		Alert alert = new Alert(tipo, mensagem);
		alert.setHeaderText(null);
		alert.showAndWait();
	}
}
