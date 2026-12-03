package br.edu.uniateneu.biblioteca.view;

import br.edu.uniateneu.biblioteca.controller.BibliotecaController;
import br.edu.uniateneu.biblioteca.controller.BibliotecaController.ResultadoOperacao;
import br.edu.uniateneu.biblioteca.model.Categoria;
import br.edu.uniateneu.biblioteca.model.Emprestimo;
import br.edu.uniateneu.biblioteca.model.Livro;
import br.edu.uniateneu.biblioteca.model.Usuario;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.StringConverter;

/**
 * Tela principal do sistema com consulta de acervo, cadastro de livros e registro de empréstimos.
 */
public class TelaPrincipalView {

    private static final DateTimeFormatter DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Usuario usuarioLogado;
    private final BibliotecaController controller;
    private final Runnable aoSair;

    private final ObservableList<Livro> livrosObservable = FXCollections.observableArrayList();
    private final ObservableList<Livro> disponiveisObservable = FXCollections.observableArrayList();
    private final ObservableList<Emprestimo> emprestimosObservable = FXCollections.observableArrayList();

    public TelaPrincipalView(Usuario usuarioLogado, BibliotecaController controller, Runnable aoSair) {
        this.usuarioLogado = Objects.requireNonNull(usuarioLogado, "Usuário logado não pode ser nulo.");
        this.controller = Objects.requireNonNull(controller, "BibliotecaController não pode ser nulo.");
        this.aoSair = aoSair;
        atualizarListas();
    }

    public BorderPane criarLayout() {
        BorderPane root = new BorderPane();
        root.setTop(criarCabecalho());

        TabPane abas = new TabPane();
        abas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        abas.getTabs().addAll(
                new Tab("Consulta de Acervo", criarAbaAcervo()),
                new Tab("Cadastro de Livros", criarAbaCadastroLivro()),
                new Tab("Registro de Empréstimos", criarAbaEmprestimos())
        );
        root.setCenter(abas);
        return root;
    }

    private HBox criarCabecalho() {
        Label lblSistema = new Label("Sistema de Biblioteca");
        lblSistema.setFont(Font.font("System", FontWeight.BOLD, 16));

        Label lblUsuario = new Label(
                usuarioLogado.getNome() + " (" + usuarioLogado.getPerfil().getDescricao() + ")"
        );

        Button btnSair = new Button("Sair");
        btnSair.setOnAction(e -> {
            if (aoSair != null) {
                aoSair.run();
            }
        });

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);

        HBox topo = new HBox(12, lblSistema, espaco, lblUsuario, btnSair);
        topo.setPadding(new Insets(12, 16, 12, 16));
        topo.setAlignment(Pos.CENTER_LEFT);
        topo.setStyle("-fx-background-color: #f3f5f8; -fx-border-color: #d8dee6; -fx-border-width: 0 0 1 0;");
        return topo;
    }

    private VBox criarAbaAcervo() {
        TextField txtFiltro = new TextField();
        txtFiltro.setPromptText("Filtrar por título, autor, ISBN ou categoria...");

        FilteredList<Livro> filtrados = new FilteredList<>(livrosObservable, livro -> true);
        txtFiltro.textProperty().addListener((obs, antigo, novo) -> {
            var correspondencias = controller.filtrarAcervo(novo);
            filtrados.setPredicate(correspondencias::contains);
        });

        TableView<Livro> tabela = new TableView<>(filtrados);
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<Livro, String> colTitulo = new TableColumn<>("Título");
        colTitulo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTitulo()));

        TableColumn<Livro, String> colAutor = new TableColumn<>("Autor");
        colAutor.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAutor()));

        TableColumn<Livro, String> colIsbn = new TableColumn<>("ISBN");
        colIsbn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getIsbn()));

        TableColumn<Livro, String> colCategoria = new TableColumn<>("Categoria");
        colCategoria.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getCategoria() != null ? d.getValue().getCategoria().getDescricao() : "-"
        ));

        TableColumn<Livro, Integer> colPaginas = new TableColumn<>("Páginas");
        colPaginas.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getNumeroPaginas()));

        TableColumn<Livro, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(d -> new SimpleStringProperty(
                Boolean.TRUE.equals(d.getValue().getDisponivel()) ? "Disponível" : "Emprestado"
        ));

        tabela.getColumns().addAll(colTitulo, colAutor, colIsbn, colCategoria, colPaginas, colStatus);
        VBox.setVgrow(tabela, Priority.ALWAYS);

        VBox box = new VBox(10, txtFiltro, tabela);
        box.setPadding(new Insets(16));
        return box;
    }

    private VBox criarAbaCadastroLivro() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField txtTitulo = new TextField();
        txtTitulo.setPromptText("Título do livro");
        txtTitulo.setPrefWidth(320);

        TextField txtAutor = new TextField();
        txtAutor.setPromptText("Nome do autor");

        TextField txtIsbn = new TextField();
        txtIsbn.setPromptText("Ex.: 978-85-000-0000-0");

        TextField txtPaginas = new TextField();
        txtPaginas.setPromptText("Ex.: 250");

        ComboBox<Categoria> cmbCategoria = new ComboBox<>(FXCollections.observableArrayList(Categoria.values()));
        cmbCategoria.setPromptText("Selecione a categoria");
        cmbCategoria.setMaxWidth(Double.MAX_VALUE);
        cmbCategoria.setConverter(new StringConverter<>() {
            @Override
            public String toString(Categoria categoria) {
                return categoria == null ? "" : categoria.getDescricao();
            }

            @Override
            public Categoria fromString(String s) {
                return null;
            }
        });

        grid.add(new Label("Título:"), 0, 0);
        grid.add(txtTitulo, 1, 0);
        grid.add(new Label("Autor:"), 0, 1);
        grid.add(txtAutor, 1, 1);
        grid.add(new Label("ISBN:"), 0, 2);
        grid.add(txtIsbn, 1, 2);
        grid.add(new Label("Páginas:"), 0, 3);
        grid.add(txtPaginas, 1, 3);
        grid.add(new Label("Categoria:"), 0, 4);
        grid.add(cmbCategoria, 1, 4);

        Button btnCadastrar = new Button("Cadastrar Livro");
        Label lblFeedback = new Label();
        lblFeedback.setWrapText(true);

        btnCadastrar.setOnAction(e -> {
            ResultadoOperacao<Livro> res = controller.cadastrarLivro(
                    txtTitulo.getText(),
                    txtAutor.getText(),
                    txtIsbn.getText(),
                    txtPaginas.getText(),
                    cmbCategoria.getValue()
            );
            lblFeedback.setText(res.mensagem());
            lblFeedback.setTextFill(res.sucesso() ? Color.GREEN : Color.RED);
            if (res.sucesso()) {
                txtTitulo.clear();
                txtAutor.clear();
                txtIsbn.clear();
                txtPaginas.clear();
                cmbCategoria.setValue(null);
                atualizarListas();
            }
        });

        VBox box = new VBox(14, grid, btnCadastrar, lblFeedback);
        box.setPadding(new Insets(16));
        return box;
    }

    private VBox criarAbaEmprestimos() {
        ComboBox<Livro> cmbLivro = new ComboBox<>(disponiveisObservable);
        cmbLivro.setPromptText("Selecione um livro disponível");
        cmbLivro.setPrefWidth(340);
        cmbLivro.setConverter(new StringConverter<>() {
            @Override
            public String toString(Livro livro) {
                return livro == null ? "" : livro.getTitulo() + " (" + livro.getIsbn() + ")";
            }

            @Override
            public Livro fromString(String s) {
                return null;
            }
        });

        DatePicker dpDevolucao = new DatePicker(LocalDate.now().plusDays(7));
        Button btnEmprestar = new Button("Registrar Empréstimo");
        Button btnDevolver = new Button("Registrar Devolução");
        Label lblFeedback = new Label();
        lblFeedback.setWrapText(true);

        ListView<Emprestimo> listaEmprestimos = new ListView<>(emprestimosObservable);
        listaEmprestimos.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Emprestimo item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    return;
                }
                String titulo = item.getItem() != null ? item.getItem().getTitulo() : "Item";
                String usuario = item.getUsuario() != null ? item.getUsuario().getNome() : "Usuário";
                String status = item.getDataDevolucaoReal() == null
                        ? "Em andamento"
                        : "Devolvido em " + item.getDataDevolucaoReal().format(DATA_BR);
                setText(titulo + " — " + usuario
                        + " | Empréstimo: " + item.getDataEmprestimo().format(DATA_BR)
                        + " | Prevista: " + item.getDataPrevistaDevolucao().format(DATA_BR)
                        + " | " + status);
            }
        });
        VBox.setVgrow(listaEmprestimos, Priority.ALWAYS);

        btnEmprestar.setOnAction(e -> {
            ResultadoOperacao<Emprestimo> res = controller.registrarEmprestimo(
                    usuarioLogado, cmbLivro.getValue(), dpDevolucao.getValue()
            );
            lblFeedback.setText(res.mensagem());
            lblFeedback.setTextFill(res.sucesso() ? Color.GREEN : Color.RED);
            if (res.sucesso()) {
                cmbLivro.setValue(null);
                atualizarListas();
            }
        });

        btnDevolver.setOnAction(e -> {
            Emprestimo selecionado = listaEmprestimos.getSelectionModel().getSelectedItem();
            ResultadoOperacao<Emprestimo> res = controller.registrarDevolucao(selecionado);
            lblFeedback.setText(res.mensagem());
            lblFeedback.setTextFill(res.sucesso() ? Color.GREEN : Color.RED);
            if (res.sucesso()) {
                atualizarListas();
                listaEmprestimos.refresh();
            }
        });

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Label("Livro disponível:"), 0, 0);
        form.add(cmbLivro, 1, 0);
        form.add(new Label("Devolução prevista:"), 0, 1);
        form.add(dpDevolucao, 1, 1);

        HBox acoes = new HBox(10, btnEmprestar, btnDevolver);
        VBox box = new VBox(12, form, acoes, lblFeedback, new Label("Empréstimos registrados:"), listaEmprestimos);
        box.setPadding(new Insets(16));
        return box;
    }

    private void atualizarListas() {
        livrosObservable.setAll(controller.listarAcervo());
        disponiveisObservable.setAll(controller.listarLivrosDisponiveis());
        emprestimosObservable.setAll(controller.listarEmprestimos());
    }
}
