package br.edu.uniateneu.biblioteca.view;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Component;

import br.edu.uniateneu.biblioteca.model.Emprestimo;
import br.edu.uniateneu.biblioteca.model.Livro;
import br.edu.uniateneu.biblioteca.model.Usuario;
import br.edu.uniateneu.biblioteca.repository.EmprestimoRepository;
import br.edu.uniateneu.biblioteca.repository.LivroRepository;
import br.edu.uniateneu.biblioteca.repository.UsuarioRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

@Component
public class EmprestimoView {

	private final EmprestimoRepository emprestimoRepository;
	private final LivroRepository livroRepository;
	private final UsuarioRepository usuarioRepository;

	public EmprestimoView(EmprestimoRepository emprestimoRepository, LivroRepository livroRepository,
			UsuarioRepository usuarioRepository) {
		this.emprestimoRepository = emprestimoRepository;
		this.livroRepository = livroRepository;
		this.usuarioRepository = usuarioRepository;
	}

	public void abrir(Stage dono, Runnable aoSalvar) {
		Stage stage = new Stage();
		stage.initOwner(dono);
		stage.initModality(Modality.APPLICATION_MODAL);

		ComboBox<Usuario> usuario = new ComboBox<>();
		usuario.getItems().addAll(usuarioRepository.findByAtivoTrue());
		usuario.setConverter(new StringConverter<>() {
			@Override
			public String toString(Usuario u) {
				return u == null ? "" : u.getNome() + " (" + u.getEmail() + ")";
			}

			@Override
			public Usuario fromString(String texto) {
				return null;
			}
		});
		usuario.setMaxWidth(Double.MAX_VALUE);

		DatePicker dataEmprestimo = new DatePicker(LocalDate.now());
		dataEmprestimo.setMaxWidth(Double.MAX_VALUE);
		DatePicker dataPrevista = new DatePicker(LocalDate.now().plusDays(7));
		dataPrevista.setMaxWidth(Double.MAX_VALUE);

		ObservableList<Livro> disponiveis = FXCollections.observableArrayList(carregarDisponiveis());
		ListView<Livro> livros = new ListView<>(disponiveis);
		livros.setPlaceholder(new Label("Nenhum livro disponivel."));
		livros.setCellFactory(lv -> new ListCell<>() {
			@Override
			protected void updateItem(Livro livro, boolean vazio) {
				super.updateItem(livro, vazio);
				setText(vazio || livro == null ? null : livro.getTitulo() + " - " + livro.getAutor());
			}
		});
		livros.setPrefHeight(220);
		VBox.setVgrow(livros, Priority.ALWAYS);

		GridPane form = new GridPane();
		form.setHgap(10);
		form.setVgap(10);
		form.addRow(0, new Label("Usuario *"), usuario);
		form.addRow(1, new Label("Data do emprestimo *"), dataEmprestimo);
		form.addRow(2, new Label("Devolucao prevista *"), dataPrevista);
		usuario.setPrefWidth(320);

		Button registrar = new Button("Registrar emprestimo");
		registrar.setDefaultButton(true);
		Button cancelar = new Button("Cancelar");
		cancelar.setCancelButton(true);
		cancelar.setOnAction(e -> stage.close());

		registrar.setOnAction(e -> {
			Livro livro = livros.getSelectionModel().getSelectedItem();
			String erro = validar(usuario.getValue(), livro, dataEmprestimo.getValue(), dataPrevista.getValue());
			if (erro != null) {
				alerta(Alert.AlertType.WARNING, erro);
				return;
			}

			try {
				Emprestimo emprestimo = new Emprestimo(dataEmprestimo.getValue(), dataPrevista.getValue(),
						usuario.getValue(), livro);
				livro.setDisponivel(false);
				livroRepository.save(livro);
				emprestimoRepository.save(emprestimo);
			} catch (Exception ex) {
				alerta(Alert.AlertType.ERROR, "Nao foi possivel registrar o emprestimo: " + ex.getMessage());
				return;
			}

			alerta(Alert.AlertType.INFORMATION, "Emprestimo registrado com sucesso!");
			aoSalvar.run();
			stage.close();
		});

		HBox botoes = new HBox(10, cancelar, registrar);
		botoes.setAlignment(Pos.CENTER_RIGHT);

		Label cabecalho = new Label("Registrar emprestimo");
		cabecalho.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

		VBox raiz = new VBox(15, cabecalho, form, new Label("Livro disponivel *"), livros, botoes);
		raiz.setPadding(new Insets(20));

		stage.setTitle("Biblioteca - Novo emprestimo");
		stage.setScene(new Scene(raiz, 520, 560));
		stage.showAndWait();
	}

	private List<Livro> carregarDisponiveis() {
		return livroRepository.findAll().stream()
				.filter(l -> Boolean.TRUE.equals(l.getDisponivel()))
				.toList();
	}

	private String validar(Usuario usuario, Livro livro, LocalDate emprestimo, LocalDate prevista) {
		if (usuario == null) return "Selecione o usuario.";
		if (livro == null) return "Selecione um livro.";
		if (emprestimo == null) return "Informe a data do emprestimo.";
		if (prevista == null) return "Informe a data prevista de devolucao.";
		if (prevista.isBefore(emprestimo)) return "A devolucao prevista nao pode ser anterior ao emprestimo.";
		return null;
	}

	private void alerta(Alert.AlertType tipo, String mensagem) {
		Alert alert = new Alert(tipo, mensagem);
		alert.setHeaderText(null);
		alert.showAndWait();
	}
}
