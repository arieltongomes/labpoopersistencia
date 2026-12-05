package br.edu.uniateneu.biblioteca.view;

import br.edu.uniateneu.biblioteca.controller.LivroController;
import br.edu.uniateneu.biblioteca.model.Categoria;
import br.edu.uniateneu.biblioteca.model.Livro;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;

/**
 * Tela para cadastro de {@link Livro} em memória utilizando {@link Categoria}.
 */
public class CadastroLivroView extends VBox {

    private final LivroController livroController;

    private final TextField txtTitulo;
    private final TextField txtAutor;
    private final TextField txtIsbn;
    private final TextField txtPaginas;
    private final DatePicker dpDataAquisicao;
    private final ComboBox<Categoria> cmbCategoria;
    private final Label lblFeedback;

    public CadastroLivroView(LivroController livroController) {
        this.livroController = livroController;

        setSpacing(12);
        setPadding(new Insets(16));

        Label lblTituloTela = new Label("Cadastro de Livros");
        lblTituloTela.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        txtTitulo = new TextField();
        txtTitulo.setPromptText("Ex.: Clean Architecture");

        txtAutor = new TextField();
        txtAutor.setPromptText("Ex.: Robert C. Martin");

        txtIsbn = new TextField();
        txtIsbn.setPromptText("Ex.: 978-0134494166");

        txtPaginas = new TextField();
        txtPaginas.setPromptText("Ex.: 432");

        dpDataAquisicao = new DatePicker(LocalDate.now());
        dpDataAquisicao.setMaxWidth(Double.MAX_VALUE);

        cmbCategoria = new ComboBox<>();
        cmbCategoria.getItems().setAll(Categoria.values());
        cmbCategoria.setPromptText("Selecione a categoria");
        cmbCategoria.setMaxWidth(Double.MAX_VALUE);
        ViewUtils.configurarComboBox(cmbCategoria, Categoria::getDescricao);

        form.addRow(0, new Label("Título:"), txtTitulo);
        form.addRow(1, new Label("Autor:"), txtAutor);
        form.addRow(2, new Label("ISBN:"), txtIsbn);
        form.addRow(3, new Label("Nº de Páginas:"), txtPaginas);
        form.addRow(4, new Label("Data de Aquisição:"), dpDataAquisicao);
        form.addRow(5, new Label("Categoria:"), cmbCategoria);

        GridPane.setHgrow(txtTitulo, Priority.ALWAYS);
        GridPane.setHgrow(txtAutor, Priority.ALWAYS);
        GridPane.setHgrow(txtIsbn, Priority.ALWAYS);
        GridPane.setHgrow(txtPaginas, Priority.ALWAYS);
        GridPane.setHgrow(dpDataAquisicao, Priority.ALWAYS);
        GridPane.setHgrow(cmbCategoria, Priority.ALWAYS);

        Button btnCadastrar = new Button("Cadastrar Livro");
        btnCadastrar.setOnAction(event -> cadastrar());

        Button btnLimpar = new Button("Limpar");
        btnLimpar.setOnAction(event -> limparFormulario());

        HBox botoes = new HBox(10, btnCadastrar, btnLimpar);

        lblFeedback = new Label();
        lblFeedback.setWrapText(true);

        getChildren().addAll(lblTituloTela, form, botoes, lblFeedback);
    }

    private void cadastrar() {
        Integer numeroPaginas;
        String textoPaginas = txtPaginas.getText() == null ? "" : txtPaginas.getText().trim();
        try {
            numeroPaginas = textoPaginas.isEmpty() ? null : Integer.parseInt(textoPaginas);
        } catch (NumberFormatException ex) {
            ViewUtils.exibirErro(lblFeedback, "Informe um número inteiro válido para as páginas.");
            return;
        }

        try {
            Livro salvo = livroController.cadastrarLivro(
                    txtTitulo.getText(),
                    txtAutor.getText(),
                    txtIsbn.getText(),
                    numeroPaginas,
                    dpDataAquisicao.getValue(),
                    cmbCategoria.getValue()
            );
            limparFormulario();
            ViewUtils.exibirSucesso(
                    lblFeedback,
                    "Livro \"" + salvo.getTitulo() + "\" cadastrado na categoria "
                            + salvo.getCategoria().getDescricao() + "."
            );
        } catch (IllegalArgumentException ex) {
            ViewUtils.exibirErro(lblFeedback, ex.getMessage());
        }
    }

    private void limparFormulario() {
        txtTitulo.clear();
        txtAutor.clear();
        txtIsbn.clear();
        txtPaginas.clear();
        dpDataAquisicao.setValue(LocalDate.now());
        cmbCategoria.getSelectionModel().clearSelection();
    }
}
