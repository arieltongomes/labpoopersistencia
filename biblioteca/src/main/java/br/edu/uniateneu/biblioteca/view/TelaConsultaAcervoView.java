package br.edu.uniateneu.biblioteca.view;

import br.edu.uniateneu.biblioteca.controller.BibliotecaController;
import br.edu.uniateneu.biblioteca.model.Categoria;
import br.edu.uniateneu.biblioteca.model.Livro;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;
import java.util.List;

/**
 * Tela de Consulta de Acervo com TableView e filtro dinâmico sobre ObservableList<Livro>.
 */
public class TelaConsultaAcervoView {

    private final BibliotecaController controller;
    private TableView<Livro> tabelaLivros;
    private Label lblResumo;
    private FilteredList<Livro> livrosFiltrados;

    public TelaConsultaAcervoView(BibliotecaController controller) {
        this.controller = controller;
    }

    public VBox criarLayout() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(20));

        Label lblTituloTela = new Label("Consulta de Acervo");
        lblTituloTela.setFont(Font.font("System", FontWeight.BOLD, 16));

        // Barra de Filtros
        TextField txtFiltro = new TextField();
        txtFiltro.setPromptText("Filtrar por título, autor ou ISBN...");
        HBox.setHgrow(txtFiltro, Priority.ALWAYS);

        List<Categoria> opcoesCategoria = new ArrayList<>();
        opcoesCategoria.add(null); // Representa "Todas as categorias"
        opcoesCategoria.addAll(List.of(Categoria.values()));

        ComboBox<Categoria> cmbFiltroCategoria = new ComboBox<>(FXCollections.observableArrayList(opcoesCategoria));
        cmbFiltroCategoria.setPrefWidth(210);
        cmbFiltroCategoria.setValue(null);
        cmbFiltroCategoria.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(Categoria item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                } else {
                    setText(item == null ? "Todas as categorias" : item.getDescricao());
                }
            }
        });
        cmbFiltroCategoria.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Categoria item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Todas as categorias" : item.getDescricao());
            }
        });

        HBox barraFiltros = new HBox(10, new Label("Buscar:"), txtFiltro, new Label("Categoria:"), cmbFiltroCategoria);
        barraFiltros.setAlignment(Pos.CENTER_LEFT);

        // Tabela de Livros
        livrosFiltrados = new FilteredList<>(controller.getLivros(), p -> true);

        tabelaLivros = new TableView<>(livrosFiltrados);
        tabelaLivros.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabelaLivros.setPlaceholder(new Label("Nenhum livro encontrado com os critérios informados."));
        VBox.setVgrow(tabelaLivros, Priority.ALWAYS);

        TableColumn<Livro, Long> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getId()));
        colId.setMaxWidth(60);

        TableColumn<Livro, String> colTitulo = new TableColumn<>("Título");
        colTitulo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTitulo()));

        TableColumn<Livro, String> colAutor = new TableColumn<>("Autor");
        colAutor.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAutor()));

        TableColumn<Livro, String> colIsbn = new TableColumn<>("ISBN");
        colIsbn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getIsbn()));

        TableColumn<Livro, String> colCategoria = new TableColumn<>("Gênero / Categoria");
        colCategoria.setCellValueFactory(data -> {
            Categoria cat = data.getValue().getCategoria();
            return new SimpleStringProperty(cat != null ? cat.getDescricao() : "-");
        });

        TableColumn<Livro, String> colPaginas = new TableColumn<>("Páginas");
        colPaginas.setCellValueFactory(data -> {
            Integer paginas = data.getValue().getNumeroPaginas();
            return new SimpleStringProperty(paginas != null ? String.valueOf(paginas) : "-");
        });
        colPaginas.setMaxWidth(80);

        TableColumn<Livro, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(data -> {
            boolean disponivel = Boolean.TRUE.equals(data.getValue().getDisponivel());
            return new SimpleStringProperty(disponivel ? "Disponível" : "Emprestado");
        });
        colStatus.setMaxWidth(110);

        tabelaLivros.getColumns().addAll(colId, colTitulo, colAutor, colIsbn, colCategoria, colPaginas, colStatus);

        lblResumo = new Label();
        lblResumo.setTextFill(Color.DIMGRAY);

        Runnable aplicarFiltro = () -> {
            String termo = txtFiltro.getText() == null ? "" : txtFiltro.getText().trim().toLowerCase();
            Categoria categoriaSelecionada = cmbFiltroCategoria.getValue();

            livrosFiltrados.setPredicate(livro -> {
                boolean combinaCategoria = (categoriaSelecionada == null)
                        || categoriaSelecionada.equals(livro.getCategoria());

                if (!combinaCategoria) {
                    return false;
                }

                if (termo.isEmpty()) {
                    return true;
                }

                boolean combinaTitulo = livro.getTitulo() != null && livro.getTitulo().toLowerCase().contains(termo);
                boolean combinaAutor = livro.getAutor() != null && livro.getAutor().toLowerCase().contains(termo);
                boolean combinaIsbn = livro.getIsbn() != null && livro.getIsbn().toLowerCase().contains(termo);
                return combinaTitulo || combinaAutor || combinaIsbn;
            });

            atualizarResumo();
        };

        txtFiltro.textProperty().addListener((obs, antigo, novo) -> aplicarFiltro.run());
        cmbFiltroCategoria.valueProperty().addListener((obs, antigo, novo) -> aplicarFiltro.run());

        atualizarResumo();

        root.getChildren().addAll(lblTituloTela, barraFiltros, tabelaLivros, lblResumo);
        return root;
    }

    public void atualizarTabela() {
        if (tabelaLivros != null) {
            tabelaLivros.refresh();
        }
        atualizarResumo();
    }

    private void atualizarResumo() {
        if (lblResumo == null || livrosFiltrados == null) {
            return;
        }
        long disponiveis = livrosFiltrados.stream()
                .filter(l -> Boolean.TRUE.equals(l.getDisponivel()))
                .count();
        lblResumo.setText("Exibindo " + livrosFiltrados.size() + " livro(s) — " + disponiveis + " disponível(is).");
    }
}
