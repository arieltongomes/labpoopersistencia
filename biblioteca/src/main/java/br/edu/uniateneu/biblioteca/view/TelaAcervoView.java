package br.edu.uniateneu.biblioteca.view;

import java.util.function.Function;

import br.edu.uniateneu.biblioteca.controller.BibliotecaController;
import br.edu.uniateneu.biblioteca.model.Livro;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class TelaAcervoView {

    private final BibliotecaController controller;
    private final TextField txtFiltro = new TextField();
    private final TableView<Livro> tabela = new TableView<>();

    public TelaAcervoView(BibliotecaController controller) {
        this.controller = controller;
    }

    public VBox criarLayout() {
        txtFiltro.setPromptText("Filtrar por título ou autor");
        txtFiltro.textProperty().addListener((obs, antigo, novo) -> atualizar());

        adicionarColuna("Título", Livro::getTitulo);
        adicionarColuna("Autor", Livro::getAutor);
        adicionarColuna("ISBN", Livro::getIsbn);
        adicionarColuna("Categoria", l -> l.getCategoria().getDescricao());
        adicionarColuna("Situação", l -> l.getDisponivel() ? "Disponível" : "Emprestado");
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        VBox root = new VBox(10, txtFiltro, tabela);
        root.setPadding(new Insets(20));
        VBox.setVgrow(tabela, Priority.ALWAYS);
        atualizar();
        return root;
    }

    public void atualizar() {
        tabela.setItems(FXCollections.observableArrayList(controller.filtrar(txtFiltro.getText())));
        tabela.refresh();
    }

    private void adicionarColuna(String nome, Function<Livro, String> valor) {
        TableColumn<Livro, String> coluna = new TableColumn<>(nome);
        coluna.setCellValueFactory(c -> new SimpleStringProperty(valor.apply(c.getValue())));
        coluna.setPrefWidth(130);
        tabela.getColumns().add(coluna);
    }
}
