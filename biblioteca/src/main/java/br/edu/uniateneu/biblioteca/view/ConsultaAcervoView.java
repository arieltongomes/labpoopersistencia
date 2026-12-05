package br.edu.uniateneu.biblioteca.view;

import br.edu.uniateneu.biblioteca.controller.LivroController;
import br.edu.uniateneu.biblioteca.model.Livro;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Tela de consulta de acervo com filtro em tempo real e {@link TableView} alimentada por {@code ObservableList<Livro>}.
 */
public class ConsultaAcervoView extends VBox {

    private final TextField txtFiltro;
    private final TableView<Livro> tblAcervo;

    public ConsultaAcervoView(LivroController livroController) {
        setSpacing(10);
        setPadding(new Insets(16));

        Label lblTitulo = new Label("Consulta de Acervo");
        lblTitulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        txtFiltro = new TextField();
        txtFiltro.setPromptText("Filtrar por título, autor, ISBN ou categoria...");

        FilteredList<Livro> livrosFiltrados = new FilteredList<>(livroController.getLivros(), livro -> true);
        txtFiltro.textProperty().addListener((obs, antigo, novo) ->
                livrosFiltrados.setPredicate(livro -> correspondeAoFiltro(livro, novo))
        );

        tblAcervo = criarTabela();
        tblAcervo.setItems(livrosFiltrados);
        tblAcervo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(tblAcervo, Priority.ALWAYS);

        getChildren().addAll(lblTitulo, txtFiltro, tblAcervo);
    }

    private TableView<Livro> criarTabela() {
        TableView<Livro> tabela = new TableView<>();

        TableColumn<Livro, String> colTitulo = new TableColumn<>("Título");
        colTitulo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTitulo()));

        TableColumn<Livro, String> colAutor = new TableColumn<>("Autor");
        colAutor.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getAutor()));

        TableColumn<Livro, String> colIsbn = new TableColumn<>("ISBN");
        colIsbn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getIsbn()));

        TableColumn<Livro, String> colCategoria = new TableColumn<>("Categoria");
        colCategoria.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getCategoria() != null
                        ? cell.getValue().getCategoria().getDescricao()
                        : "-"
        ));

        TableColumn<Livro, Integer> colPaginas = new TableColumn<>("Páginas");
        colPaginas.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getNumeroPaginas()));

        TableColumn<Livro, String> colDisponivel = new TableColumn<>("Disponibilidade");
        colDisponivel.setCellValueFactory(cell -> new SimpleStringProperty(
                Boolean.TRUE.equals(cell.getValue().getDisponivel()) ? "Disponível" : "Emprestado"
        ));

        tabela.getColumns().addAll(List.of(colTitulo, colAutor, colIsbn, colCategoria, colPaginas, colDisponivel));
        tabela.setPlaceholder(new Label("Nenhum livro encontrado."));
        return tabela;
    }

    private boolean correspondeAoFiltro(Livro livro, String termo) {
        if (termo == null || termo.isBlank()) {
            return true;
        }
        String busca = termo.trim().toLowerCase();
        return contem(livro.getTitulo(), busca)
                || contem(livro.getAutor(), busca)
                || contem(livro.getIsbn(), busca)
                || (livro.getCategoria() != null && contem(livro.getCategoria().getDescricao(), busca));
    }

    private boolean contem(String valor, String busca) {
        return valor != null && valor.toLowerCase().contains(busca);
    }
}
