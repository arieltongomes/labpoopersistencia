package br.edu.uniateneu.biblioteca.view;

import java.time.format.DateTimeFormatter;
import java.util.function.Function;

import br.edu.uniateneu.biblioteca.controller.AcervoController;
import br.edu.uniateneu.biblioteca.model.Livro;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class TelaConsultaAcervoView {
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Navegador navegador;
    private final AcervoController controller = new AcervoController();

    public TelaConsultaAcervoView(Navegador navegador) {
        this.navegador = navegador;
    }

    public VBox criarLayout() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(20));

        Label lblTitulo = new Label("Consulta de Acervo");
        lblTitulo.setFont(Font.font("System", FontWeight.BOLD, 16));

        TextField txtFiltro = new TextField();
        txtFiltro.setPromptText("Filtrar por título, autor, ISBN ou gênero...");
        HBox.setHgrow(txtFiltro, Priority.ALWAYS);
        HBox barraFiltro = new HBox(10, new Label("Filtro:"), txtFiltro);
        barraFiltro.setAlignment(Pos.CENTER_LEFT);

        FilteredList<Livro> livrosFiltrados = new FilteredList<>(controller.getLivros(), l -> true);
        txtFiltro.textProperty().addListener((obs, antigo, novo) ->
                livrosFiltrados.setPredicate(controller.criarFiltro(novo)));
        SortedList<Livro> livrosOrdenados = new SortedList<>(livrosFiltrados);

        TableView<Livro> tabela = new TableView<>();
        livrosOrdenados.comparatorProperty().bind(tabela.comparatorProperty());
        tabela.setItems(livrosOrdenados);
        tabela.setPlaceholder(new Label("Nenhum livro encontrado."));
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(tabela, Priority.ALWAYS);

        TableColumn<Livro, Long> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colId.setMaxWidth(60);

        TableColumn<Livro, Integer> colPaginas = new TableColumn<>("Páginas");
        colPaginas.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getNumeroPaginas()));
        colPaginas.setMaxWidth(80);

        tabela.getColumns().add(colId);
        tabela.getColumns().add(colunaTexto("Título", Livro::getTitulo));
        tabela.getColumns().add(colunaTexto("Autor", Livro::getAutor));
        tabela.getColumns().add(colunaTexto("Gênero",
                l -> l.getCategoria() == null ? "" : l.getCategoria().getDescricao()));
        tabela.getColumns().add(colunaTexto("ISBN", Livro::getIsbn));
        tabela.getColumns().add(colPaginas);
        tabela.getColumns().add(colunaTexto("Aquisição",
                l -> l.getDataAquisicao() == null ? "" : l.getDataAquisicao().format(FORMATO_DATA)));
        tabela.getColumns().add(colunaTexto("Situação",
                l -> Boolean.TRUE.equals(l.getDisponivel()) ? "Disponível" : "Emprestado"));

        Label lblTotal = new Label();
        lblTotal.textProperty().bind(Bindings.size(livrosFiltrados).asString("%d livro(s) encontrado(s)"));

        Button btnVoltar = new Button("Voltar ao menu");
        btnVoltar.setOnAction(e -> navegador.irParaMenu());

        HBox rodape = new HBox(lblTotal);
        HBox.setHgrow(lblTotal, Priority.ALWAYS);
        lblTotal.setMaxWidth(Double.MAX_VALUE);
        rodape.getChildren().add(btnVoltar);
        rodape.setAlignment(Pos.CENTER_LEFT);

        root.getChildren().addAll(lblTitulo, barraFiltro, tabela, rodape);
        return root;
    }

    private TableColumn<Livro, String> colunaTexto(String titulo, Function<Livro, String> valor) {
        TableColumn<Livro, String> coluna = new TableColumn<>(titulo);
        coluna.setCellValueFactory(c -> new SimpleStringProperty(valor.apply(c.getValue())));
        return coluna;
    }
}
