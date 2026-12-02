package br.edu.uniateneu.biblioteca.view;

import br.edu.uniateneu.biblioteca.controller.BibliotecaController;
import br.edu.uniateneu.biblioteca.model.Categoria;
import br.edu.uniateneu.biblioteca.model.Livro;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalDate;

/**
 * Tela de Cadastro de Livros em JavaFX integrada à entidade Livro e ao enum Categoria.
 */
public class TelaCadastroLivroView {

    private final BibliotecaController controller;
    private final Runnable onLivroCadastrado;

    public TelaCadastroLivroView(BibliotecaController controller, Runnable onLivroCadastrado) {
        this.controller = controller;
        this.onLivroCadastrado = onLivroCadastrado;
    }

    public VBox criarLayout() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.TOP_LEFT);

        Label lblTituloTela = new Label("Cadastro de Livros");
        lblTituloTela.setFont(Font.font("System", FontWeight.BOLD, 16));

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);

        TextField txtTitulo = new TextField();
        txtTitulo.setPromptText("Ex.: Estruturas de Dados em Java");
        txtTitulo.setPrefWidth(320);

        TextField txtAutor = new TextField();
        txtAutor.setPromptText("Ex.: Robert Lafore");
        txtAutor.setPrefWidth(320);

        TextField txtIsbn = new TextField();
        txtIsbn.setPromptText("Ex.: 978-85-7307-999-9");
        txtIsbn.setPrefWidth(220);

        TextField txtPaginas = new TextField();
        txtPaginas.setPromptText("Ex.: 350");
        txtPaginas.setPrefWidth(120);

        ComboBox<Categoria> cmbCategoria = new ComboBox<>(FXCollections.observableArrayList(Categoria.values()));
        cmbCategoria.setPromptText("Selecione o gênero/categoria");
        cmbCategoria.setPrefWidth(250);
        cmbCategoria.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(Categoria item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getDescricao());
            }
        });
        cmbCategoria.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Categoria item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Selecione o gênero/categoria" : item.getDescricao());
            }
        });

        DatePicker dpDataAquisicao = new DatePicker(LocalDate.now());

        grid.add(new Label("Título:*"), 0, 0);
        grid.add(txtTitulo, 1, 0);

        grid.add(new Label("Autor:*"), 0, 1);
        grid.add(txtAutor, 1, 1);

        grid.add(new Label("ISBN:*"), 0, 2);
        grid.add(txtIsbn, 1, 2);

        grid.add(new Label("Gênero / Categoria:*"), 0, 3);
        grid.add(cmbCategoria, 1, 3);

        grid.add(new Label("Nº de Páginas:"), 0, 4);
        grid.add(txtPaginas, 1, 4);

        grid.add(new Label("Data de Aquisição:"), 0, 5);
        grid.add(dpDataAquisicao, 1, 5);

        Button btnCadastrar = new Button("Cadastrar Livro");
        Button btnLimpar = new Button("Limpar");

        HBox botoes = new HBox(10, btnCadastrar, btnLimpar);
        botoes.setAlignment(Pos.CENTER_LEFT);

        Label lblFeedback = new Label();
        lblFeedback.setWrapText(true);

        Runnable limparFormulario = () -> {
            txtTitulo.clear();
            txtAutor.clear();
            txtIsbn.clear();
            txtPaginas.clear();
            cmbCategoria.getSelectionModel().clearSelection();
            dpDataAquisicao.setValue(LocalDate.now());
        };

        btnLimpar.setOnAction(e -> {
            limparFormulario.run();
            lblFeedback.setText("");
        });

        btnCadastrar.setOnAction(e -> {
            try {
                Integer numeroPaginas = null;
                if (!txtPaginas.getText().isBlank()) {
                    try {
                        numeroPaginas = Integer.parseInt(txtPaginas.getText().trim());
                    } catch (NumberFormatException ex) {
                        throw new IllegalArgumentException("O número de páginas deve ser um número inteiro válido.");
                    }
                }

                Livro livroSalvo = controller.cadastrarLivro(
                        txtTitulo.getText(),
                        txtAutor.getText(),
                        txtIsbn.getText(),
                        numeroPaginas,
                        cmbCategoria.getValue(),
                        dpDataAquisicao.getValue()
                );

                lblFeedback.setText("Livro \"" + livroSalvo.getTitulo() + "\" cadastrado com sucesso (ID #" + livroSalvo.getId() + ")!");
                lblFeedback.setTextFill(Color.GREEN);
                limparFormulario.run();

                if (onLivroCadastrado != null) {
                    onLivroCadastrado.run();
                }
            } catch (IllegalArgumentException ex) {
                lblFeedback.setText(ex.getMessage());
                lblFeedback.setTextFill(Color.RED);
            }
        });

        root.getChildren().addAll(lblTituloTela, grid, botoes, lblFeedback);
        return root;
    }
}
