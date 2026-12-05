package br.edu.uniateneu.biblioteca.view;

import br.edu.uniateneu.biblioteca.controller.BibliotecaController;
import br.edu.uniateneu.biblioteca.model.Categoria;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.util.StringConverter;

public class TelaCadastroLivroView {

    private final BibliotecaController controller;

    public TelaCadastroLivroView(BibliotecaController controller) {
        this.controller = controller;
    }

    public GridPane criarLayout() {
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);

        TextField txtTitulo = new TextField();
        TextField txtAutor = new TextField();
        TextField txtIsbn = new TextField();
        TextField txtPaginas = new TextField();
        ComboBox<Categoria> cbCategoria = new ComboBox<>();
        cbCategoria.getItems().addAll(Categoria.values());
        cbCategoria.setConverter(new StringConverter<>() {
            @Override
            public String toString(Categoria c) {
                return c == null ? "" : c.getDescricao();
            }

            @Override
            public Categoria fromString(String texto) {
                return null;
            }
        });

        grid.addRow(0, new Label("Título:"), txtTitulo);
        grid.addRow(1, new Label("Autor:"), txtAutor);
        grid.addRow(2, new Label("ISBN:"), txtIsbn);
        grid.addRow(3, new Label("Páginas:"), txtPaginas);
        grid.addRow(4, new Label("Categoria:"), cbCategoria);

        Button btnSalvar = new Button("Salvar");
        Label lblFeedback = new Label();
        grid.add(btnSalvar, 1, 5);
        grid.add(lblFeedback, 0, 6, 2, 1);

        btnSalvar.setOnAction(e -> {
            try {
                controller.cadastrarLivro(txtTitulo.getText(), txtAutor.getText(), txtIsbn.getText(),
                        txtPaginas.getText(), cbCategoria.getValue());
                txtTitulo.clear();
                txtAutor.clear();
                txtIsbn.clear();
                txtPaginas.clear();
                cbCategoria.setValue(null);
                lblFeedback.setText("Livro cadastrado com sucesso!");
                lblFeedback.setTextFill(Color.GREEN);
            } catch (IllegalArgumentException ex) {
                lblFeedback.setText(ex.getMessage());
                lblFeedback.setTextFill(Color.RED);
            }
        });

        return grid;
    }
}
