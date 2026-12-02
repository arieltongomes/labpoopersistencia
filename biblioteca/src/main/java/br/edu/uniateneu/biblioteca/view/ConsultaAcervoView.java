package br.edu.uniateneu.biblioteca.view;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import br.edu.uniateneu.biblioteca.controller.LivroController;
import br.edu.uniateneu.biblioteca.controller.LivroController.FiltroDisponibilidade;
import br.edu.uniateneu.biblioteca.controller.LivroController.StatusLivro;
import br.edu.uniateneu.biblioteca.model.Categoria;
import br.edu.uniateneu.biblioteca.model.Livro;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ListChangeListener;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * View JavaFX para o módulo de Consulta de Acervo com {@link TableView} de {@link Livro} e filtros dinâmicos.
 */
public class ConsultaAcervoView extends VBox {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final LivroController livroController;
    private final FilteredList<Livro> livrosFiltrados;
    private final TableView<Livro> tabelaLivros = new TableView<>();

    private final TextField campoBusca = new TextField();
    private final ComboBox<Categoria> comboCategoria = new ComboBox<>();
    private final ComboBox<FiltroDisponibilidade> comboDisponibilidade = new ComboBox<>();
    private final Label lblContador = new Label();

    public ConsultaAcervoView(LivroController livroController) {
        super(16);
        this.livroController = livroController;
        this.livrosFiltrados = new FilteredList<>(livroController.getLivros(), livro -> true);

        getStyleClass().add("module-container");
        montarLayout();
        configurarFiltros();
        atualizarDados();
    }

    private void montarLayout() {
        VBox cardFiltros = criarCardFiltros();
        VBox cardTabela = criarCardTabela();
        VBox.setVgrow(cardTabela, Priority.ALWAYS);

        getChildren().addAll(cardFiltros, cardTabela);
    }

    private VBox criarCardFiltros() {
        Label lblTitulo = new Label("Consulta de Acervo");
        lblTitulo.getStyleClass().add("section-title");

        Label lblSubtitulo = new Label("Pesquise livros por título, autor, ISBN, categoria ou disponibilidade.");
        lblSubtitulo.getStyleClass().add("section-subtitle");

        lblContador.getStyleClass().add("summary-pill");

        Region espacador = new Region();
        HBox.setHgrow(espacador, Priority.ALWAYS);

        HBox topo = new HBox(12, new VBox(4, lblTitulo, lblSubtitulo), espacador, lblContador);
        topo.setAlignment(Pos.CENTER_LEFT);

        campoBusca.setPromptText("Buscar por título, autor, ISBN ou categoria...");
        HBox.setHgrow(campoBusca, Priority.ALWAYS);

        comboCategoria.getItems().add(null);
        comboCategoria.getItems().addAll(Categoria.values());
        comboCategoria.setValue(null);
        comboCategoria.setPrefWidth(210);
        comboCategoria.setCellFactory(lv -> criarCelulaCategoria());
        comboCategoria.setButtonCell(criarCelulaCategoria());

        comboDisponibilidade.getItems().setAll(FiltroDisponibilidade.values());
        comboDisponibilidade.setValue(FiltroDisponibilidade.TODOS);
        comboDisponibilidade.setPrefWidth(190);

        Button btnLimpar = new Button("Limpar Filtros");
        btnLimpar.getStyleClass().add("btn-secondary");
        btnLimpar.setOnAction(event -> {
            campoBusca.clear();
            comboCategoria.setValue(null);
            comboDisponibilidade.setValue(FiltroDisponibilidade.TODOS);
        });

        HBox linhaFiltros = new HBox(10, campoBusca, comboCategoria, comboDisponibilidade, btnLimpar);
        linhaFiltros.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(14, topo, linhaFiltros);
        card.getStyleClass().add("section-card");
        return card;
    }

    private ListCell<Categoria> criarCelulaCategoria() {
        return new ListCell<>() {
            @Override
            protected void updateItem(Categoria item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                } else if (item == null) {
                    setText("Todas as categorias");
                } else {
                    setText(item.getDescricao());
                }
            }
        };
    }

    @SuppressWarnings("unchecked")
    private VBox criarCardTabela() {
        TableColumn<Livro, Long> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getId()));
        colId.setPrefWidth(55);
        colId.setMaxWidth(70);
        colId.setStyle("-fx-alignment: CENTER;");

        TableColumn<Livro, String> colTitulo = new TableColumn<>("Título");
        colTitulo.setCellValueFactory(data -> new SimpleStringProperty(valorSeguro(data.getValue().getTitulo())));
        colTitulo.setPrefWidth(250);

        TableColumn<Livro, String> colAutor = new TableColumn<>("Autor");
        colAutor.setCellValueFactory(data -> new SimpleStringProperty(valorSeguro(data.getValue().getAutor())));
        colAutor.setPrefWidth(180);

        TableColumn<Livro, String> colIsbn = new TableColumn<>("ISBN");
        colIsbn.setCellValueFactory(data -> new SimpleStringProperty(valorSeguro(data.getValue().getIsbn())));
        colIsbn.setPrefWidth(145);

        TableColumn<Livro, String> colCategoria = new TableColumn<>("Categoria");
        colCategoria.setCellValueFactory(data -> {
            Categoria cat = data.getValue().getCategoria();
            return new SimpleStringProperty(cat != null ? cat.getDescricao() : "-");
        });
        colCategoria.setPrefWidth(140);

        TableColumn<Livro, Integer> colPaginas = new TableColumn<>("Páginas");
        colPaginas.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getNumeroPaginas()));
        colPaginas.setPrefWidth(80);
        colPaginas.setStyle("-fx-alignment: CENTER;");
        colPaginas.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : (item != null ? item.toString() : "-"));
            }
        });

        TableColumn<Livro, LocalDate> colDataAquisicao = new TableColumn<>("Aquisição");
        colDataAquisicao.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getDataAquisicao()));
        colDataAquisicao.setPrefWidth(105);
        colDataAquisicao.setStyle("-fx-alignment: CENTER;");
        colDataAquisicao.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : FORMATO_DATA.format(item));
            }
        });

        TableColumn<Livro, StatusLivro> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(data -> new SimpleObjectProperty<>(livroController.obterStatus(data.getValue())));
        colStatus.setPrefWidth(115);
        colStatus.setStyle("-fx-alignment: CENTER;");
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(StatusLivro status, boolean empty) {
                super.updateItem(status, empty);
                getStyleClass().removeAll("status-disponivel", "status-emprestado", "status-indisponivel");
                if (empty || status == null) {
                    setText(null);
                } else {
                    setText(status.getDescricao());
                    switch (status) {
                        case DISPONIVEL -> getStyleClass().add("status-disponivel");
                        case EMPRESTADO -> getStyleClass().add("status-emprestado");
                        case INDISPONIVEL -> getStyleClass().add("status-indisponivel");
                    }
                }
            }
        });

        tabelaLivros.getColumns().setAll(
                colId, colTitulo, colAutor, colIsbn, colCategoria, colPaginas, colDataAquisicao, colStatus
        );
        tabelaLivros.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabelaLivros.setPlaceholder(new Label("Nenhum livro encontrado para os filtros informados."));

        SortedList<Livro> livrosOrdenados = new SortedList<>(livrosFiltrados);
        livrosOrdenados.comparatorProperty().bind(tabelaLivros.comparatorProperty());
        tabelaLivros.setItems(livrosOrdenados);

        VBox.setVgrow(tabelaLivros, Priority.ALWAYS);

        VBox card = new VBox(10, tabelaLivros);
        card.getStyleClass().add("section-card");
        return card;
    }

    private void configurarFiltros() {
        campoBusca.textProperty().addListener((obs, antigo, novo) -> aplicarFiltro());
        comboCategoria.valueProperty().addListener((obs, antigo, novo) -> aplicarFiltro());
        comboDisponibilidade.valueProperty().addListener((obs, antigo, novo) -> aplicarFiltro());
        livroController.getLivros().addListener((ListChangeListener<Livro>) change -> atualizarContador());
    }

    private void aplicarFiltro() {
        String termo = campoBusca.getText();
        Categoria categoria = comboCategoria.getValue();
        FiltroDisponibilidade disponibilidade = comboDisponibilidade.getValue();

        livrosFiltrados.setPredicate(livro ->
                livroController.correspondeAoFiltro(livro, termo, categoria, disponibilidade)
        );
        atualizarContador();
    }

    private void atualizarContador() {
        int exibidos = livrosFiltrados.size();
        int total = livroController.getLivros().size();
        lblContador.setText("Exibindo " + exibidos + " de " + total + " livro(s)");
    }

    public void atualizarDados() {
        aplicarFiltro();
        tabelaLivros.refresh();
    }

    private static String valorSeguro(String texto) {
        return texto != null ? texto : "";
    }
}

