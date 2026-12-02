package br.edu.uniateneu.biblioteca.view;

import br.edu.uniateneu.biblioteca.controller.BibliotecaController;
import br.edu.uniateneu.biblioteca.model.Emprestimo;
import br.edu.uniateneu.biblioteca.model.Livro;
import br.edu.uniateneu.biblioteca.model.Usuario;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Tela de Registro e Controle de Empréstimos integrada às entidades Usuario, Livro e Emprestimo.
 */
public class TelaEmprestimoView {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final BibliotecaController controller;
    private final Runnable onEmprestimoAlterado;

    private ListView<Livro> listLivrosDisponiveis;
    private TableView<Emprestimo> tabelaEmprestimos;
    private ComboBox<Usuario> cmbUsuarios;

    public TelaEmprestimoView(BibliotecaController controller, Runnable onEmprestimoAlterado) {
        this.controller = controller;
        this.onEmprestimoAlterado = onEmprestimoAlterado;
    }

    public VBox criarLayout() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(20));

        Label lblTituloTela = new Label("Registro de Empréstimos");
        lblTituloTela.setFont(Font.font("System", FontWeight.BOLD, 16));

        // Formulário superior: Usuário + Datas + Lista de livros disponíveis
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);

        cmbUsuarios = new ComboBox<>(controller.getUsuariosAtivos());
        cmbUsuarios.setPrefWidth(280);
        cmbUsuarios.setPromptText("Selecione o usuário");
        cmbUsuarios.setCellFactory(lv -> criarCelulaUsuario());
        cmbUsuarios.setButtonCell(criarCelulaUsuario());
        if (controller.getUsuarioLogado() != null) {
            cmbUsuarios.setValue(controller.getUsuarioLogado());
        } else if (!cmbUsuarios.getItems().isEmpty()) {
            cmbUsuarios.getSelectionModel().selectFirst();
        }

        DatePicker dpDataEmprestimo = new DatePicker(LocalDate.now());
        DatePicker dpDataPrevista = new DatePicker(LocalDate.now().plusDays(7));

        dpDataEmprestimo.valueProperty().addListener((obs, antigo, novo) -> {
            if (novo != null && (dpDataPrevista.getValue() == null || dpDataPrevista.getValue().isBefore(novo))) {
                dpDataPrevista.setValue(novo.plusDays(7));
            }
        });

        grid.add(new Label("Usuário:*"), 0, 0);
        grid.add(cmbUsuarios, 1, 0);

        grid.add(new Label("Data Empréstimo:*"), 0, 1);
        grid.add(dpDataEmprestimo, 1, 1);

        grid.add(new Label("Devolução Prevista:*"), 0, 2);
        grid.add(dpDataPrevista, 1, 2);

        listLivrosDisponiveis = new ListView<>(controller.getLivrosDisponiveis());
        listLivrosDisponiveis.setPrefHeight(130);
        listLivrosDisponiveis.setPlaceholder(new Label("Nenhum livro disponível no momento."));
        listLivrosDisponiveis.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Livro livro, boolean empty) {
                super.updateItem(livro, empty);
                if (empty || livro == null) {
                    setText(null);
                } else {
                    String cat = livro.getCategoria() != null ? " [" + livro.getCategoria().getDescricao() + "]" : "";
                    setText(livro.getTitulo() + " — " + livro.getAutor() + cat);
                }
            }
        });

        VBox boxLivros = new VBox(5, new Label("Livros Disponíveis:*"), listLivrosDisponiveis);
        HBox.setHgrow(boxLivros, Priority.ALWAYS);

        HBox areaSuperior = new HBox(20, grid, boxLivros);
        areaSuperior.setAlignment(Pos.TOP_LEFT);

        Button btnRegistrar = new Button("Registrar Empréstimo");
        Button btnDevolver = new Button("Registrar Devolução Selecionada");
        Label lblFeedback = new Label();
        lblFeedback.setWrapText(true);

        HBox barraAcoes = new HBox(10, btnRegistrar, btnDevolver);
        barraAcoes.setAlignment(Pos.CENTER_LEFT);

        // Tabela de Empréstimos Registrados
        Label lblListaEmprestimos = new Label("Empréstimos Registrados");
        lblListaEmprestimos.setFont(Font.font("System", FontWeight.BOLD, 13));

        tabelaEmprestimos = new TableView<>(controller.getEmprestimos());
        tabelaEmprestimos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabelaEmprestimos.setPlaceholder(new Label("Nenhum empréstimo registrado ainda."));
        VBox.setVgrow(tabelaEmprestimos, Priority.ALWAYS);

        TableColumn<Emprestimo, String> colUsuario = new TableColumn<>("Usuário");
        colUsuario.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getUsuario() != null ? data.getValue().getUsuario().getNome() : "-"));

        TableColumn<Emprestimo, String> colLivro = new TableColumn<>("Livro");
        colLivro.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getItem() != null ? data.getValue().getItem().getTitulo() : "-"));

        TableColumn<Emprestimo, String> colDataEmp = new TableColumn<>("Empréstimo");
        colDataEmp.setCellValueFactory(data -> new SimpleStringProperty(formatarData(data.getValue().getDataEmprestimo())));
        colDataEmp.setMaxWidth(110);

        TableColumn<Emprestimo, String> colDataPrev = new TableColumn<>("Previsão");
        colDataPrev.setCellValueFactory(data -> new SimpleStringProperty(formatarData(data.getValue().getDataPrevistaDevolucao())));
        colDataPrev.setMaxWidth(110);

        TableColumn<Emprestimo, String> colStatus = new TableColumn<>("Situação");
        colStatus.setCellValueFactory(data -> {
            LocalDate devolucao = data.getValue().getDataDevolucaoReal();
            if (devolucao != null) {
                return new SimpleStringProperty("Devolvido em " + formatarData(devolucao));
            }
            return new SimpleStringProperty("Em aberto");
        });

        tabelaEmprestimos.getColumns().addAll(colUsuario, colLivro, colDataEmp, colDataPrev, colStatus);

        btnRegistrar.setOnAction(e -> {
            try {
                Emprestimo novo = controller.registrarEmprestimo(
                        cmbUsuarios.getValue(),
                        listLivrosDisponiveis.getSelectionModel().getSelectedItem(),
                        dpDataEmprestimo.getValue(),
                        dpDataPrevista.getValue()
                );

                lblFeedback.setText("Empréstimo #" + novo.getId() + " registrado para "
                        + novo.getUsuario().getNome() + " (" + novo.getItem().getTitulo() + ").");
                lblFeedback.setTextFill(Color.GREEN);

                atualizarDados();
                if (onEmprestimoAlterado != null) {
                    onEmprestimoAlterado.run();
                }
            } catch (IllegalArgumentException ex) {
                lblFeedback.setText(ex.getMessage());
                lblFeedback.setTextFill(Color.RED);
            }
        });

        btnDevolver.setOnAction(e -> {
            try {
                Emprestimo selecionado = tabelaEmprestimos.getSelectionModel().getSelectedItem();
                controller.registrarDevolucao(selecionado);

                lblFeedback.setText("Devolução registrada com sucesso para \"" + selecionado.getItem().getTitulo() + "\".");
                lblFeedback.setTextFill(Color.GREEN);

                atualizarDados();
                if (onEmprestimoAlterado != null) {
                    onEmprestimoAlterado.run();
                }
            } catch (IllegalArgumentException ex) {
                lblFeedback.setText(ex.getMessage());
                lblFeedback.setTextFill(Color.RED);
            }
        });

        root.getChildren().addAll(
                lblTituloTela,
                areaSuperior,
                barraAcoes,
                lblFeedback,
                new Separator(),
                lblListaEmprestimos,
                tabelaEmprestimos
        );
        return root;
    }

    public void atualizarDados() {
        if (listLivrosDisponiveis != null) {
            listLivrosDisponiveis.setItems(controller.getLivrosDisponiveis());
        }
        if (tabelaEmprestimos != null) {
            tabelaEmprestimos.refresh();
        }
    }

    private ListCell<Usuario> criarCelulaUsuario() {
        return new ListCell<>() {
            @Override
            protected void updateItem(Usuario u, boolean empty) {
                super.updateItem(u, empty);
                if (empty || u == null) {
                    setText(null);
                } else {
                    setText(u.getNome() + " (" + u.getPerfil().getDescricao() + ")");
                }
            }
        };
    }

    private String formatarData(LocalDate data) {
        return data != null ? data.format(FORMATO_DATA) : "-";
    }
}
