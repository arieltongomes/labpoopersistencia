package br.edu.uniateneu.biblioteca.view;

import java.time.LocalDate;

import br.edu.uniateneu.biblioteca.controller.LivroController;
import br.edu.uniateneu.biblioteca.model.Categoria;
import br.edu.uniateneu.biblioteca.model.Livro;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.StringConverter;

public class TelaCadastroLivroView {
    private final Navegador navegador;
    private final LivroController controller = new LivroController();

    public TelaCadastroLivroView(Navegador navegador) {
        this.navegador = navegador;
    }

    public VBox criarLayout() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        Label lblTitulo = new Label("Cadastro de Livros");
        lblTitulo.setFont(Font.font("System", FontWeight.BOLD, 16));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setAlignment(Pos.CENTER);

        TextField txtTitulo = new TextField();
        txtTitulo.setPromptText("Título do livro");
        TextField txtAutor = new TextField();
        txtAutor.setPromptText("Nome do autor");
        TextField txtIsbn = new TextField();
        txtIsbn.setPromptText("Ex.: 978-85-0000-000-0");
        TextField txtPaginas = new TextField();
        txtPaginas.setPromptText("Ex.: 250");

        ComboBox<Categoria> cbGenero = new ComboBox<>();
        cbGenero.getItems().addAll(Categoria.values());
        cbGenero.setPromptText("Selecione o gênero");
        cbGenero.setMaxWidth(Double.MAX_VALUE);
        cbGenero.setConverter(new StringConverter<>() {
            @Override
            public String toString(Categoria categoria) {
                return categoria == null ? "" : categoria.getDescricao();
            }

            @Override
            public Categoria fromString(String texto) {
                return null;
            }
        });

        DatePicker dpAquisicao = new DatePicker(LocalDate.now());
        dpAquisicao.setMaxWidth(Double.MAX_VALUE);

        grid.addRow(0, new Label("Título:"), txtTitulo);
        grid.addRow(1, new Label("Autor:"), txtAutor);
        grid.addRow(2, new Label("ISBN:"), txtIsbn);
        grid.addRow(3, new Label("Nº de páginas:"), txtPaginas);
        grid.addRow(4, new Label("Gênero:"), cbGenero);
        grid.addRow(5, new Label("Data de aquisição:"), dpAquisicao);

        Label lblFeedback = new Label();
        lblFeedback.setWrapText(true);

        Button btnSalvar = new Button("Salvar");
        btnSalvar.setDefaultButton(true);
        Button btnLimpar = new Button("Limpar");
        Button btnVoltar = new Button("Voltar ao menu");

        Runnable limparCampos = () -> {
            txtTitulo.clear();
            txtAutor.clear();
            txtIsbn.clear();
            txtPaginas.clear();
            cbGenero.getSelectionModel().clearSelection();
            dpAquisicao.setValue(LocalDate.now());
            txtTitulo.requestFocus();
        };

        btnSalvar.setOnAction(e -> {
            try {
                Livro livro = controller.cadastrar(txtTitulo.getText(), txtAutor.getText(),
                        txtIsbn.getText(), txtPaginas.getText(),
                        cbGenero.getValue(), dpAquisicao.getValue());
                lblFeedback.setText("Livro \"" + livro.getTitulo() + "\" cadastrado com sucesso (ID "
                        + livro.getId() + ").");
                lblFeedback.setTextFill(Color.GREEN);
                limparCampos.run();
            } catch (IllegalArgumentException ex) {
                lblFeedback.setText(ex.getMessage());
                lblFeedback.setTextFill(Color.RED);
            }
        });

        btnLimpar.setOnAction(e -> {
            limparCampos.run();
            lblFeedback.setText("");
        });

        btnVoltar.setOnAction(e -> navegador.irParaMenu());

        HBox botoes = new HBox(10, btnSalvar, btnLimpar, btnVoltar);
        botoes.setAlignment(Pos.CENTER);

        root.getChildren().addAll(lblTitulo, grid, botoes, lblFeedback);
        return root;
    }
}
