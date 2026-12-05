package br.edu.uniateneu.biblioteca.view;

import br.edu.uniateneu.biblioteca.controller.AuthController;
import br.edu.uniateneu.biblioteca.controller.EmprestimoController;
import br.edu.uniateneu.biblioteca.controller.LivroController;
import br.edu.uniateneu.biblioteca.model.Emprestimo;
import br.edu.uniateneu.biblioteca.model.Livro;
import br.edu.uniateneu.biblioteca.model.Usuario;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Tela para registro de {@link Emprestimo} com atualização de disponibilidade do {@link Livro}.
 */
public class RegistroEmprestimoView extends VBox {

    private static final DateTimeFormatter FORMATADOR_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final EmprestimoController emprestimoController;

    private final ComboBox<Usuario> cmbUsuario;
    private final ComboBox<Livro> cmbLivro;
    private final DatePicker dpDataEmprestimo;
    private final DatePicker dpDataPrevistaDevolucao;
    private final Label lblFeedback;

    public RegistroEmprestimoView(
            AuthController authController,
            LivroController livroController,
            EmprestimoController emprestimoController
    ) {
        this.emprestimoController = emprestimoController;

        setSpacing(12);
        setPadding(new Insets(16));

        Label lblTitulo = new Label("Registro de Empréstimos");
        lblTitulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        cmbUsuario = new ComboBox<>(authController.getUsuarios());
        cmbUsuario.setPromptText("Selecione o usuário");
        cmbUsuario.setMaxWidth(Double.MAX_VALUE);
        ViewUtils.configurarComboBox(
                cmbUsuario,
                u -> u.getNome() + " (" + u.getPerfil().getDescricao() + ")"
        );

        cmbLivro = new ComboBox<>(livroController.criarListaDisponiveis());
        cmbLivro.setPromptText("Selecione um livro disponível");
        cmbLivro.setMaxWidth(Double.MAX_VALUE);
        ViewUtils.configurarComboBox(
                cmbLivro,
                l -> l.getTitulo() + " — " + l.getAutor()
        );

        dpDataEmprestimo = new DatePicker(LocalDate.now());
        dpDataEmprestimo.setMaxWidth(Double.MAX_VALUE);

        dpDataPrevistaDevolucao = new DatePicker(LocalDate.now().plusDays(7));
        dpDataPrevistaDevolucao.setMaxWidth(Double.MAX_VALUE);

        form.addRow(0, new Label("Usuário:"), cmbUsuario);
        form.addRow(1, new Label("Livro Disponível:"), cmbLivro);
        form.addRow(2, new Label("Data do Empréstimo:"), dpDataEmprestimo);
        form.addRow(3, new Label("Previsão de Devolução:"), dpDataPrevistaDevolucao);

        GridPane.setHgrow(cmbUsuario, Priority.ALWAYS);
        GridPane.setHgrow(cmbLivro, Priority.ALWAYS);
        GridPane.setHgrow(dpDataEmprestimo, Priority.ALWAYS);
        GridPane.setHgrow(dpDataPrevistaDevolucao, Priority.ALWAYS);

        Button btnRegistrar = new Button("Registrar Empréstimo");
        btnRegistrar.setOnAction(event -> registrar());

        lblFeedback = new Label();
        lblFeedback.setWrapText(true);

        TableView<Emprestimo> tblEmprestimos = criarTabelaEmprestimos();
        tblEmprestimos.setItems(emprestimoController.getEmprestimos());
        tblEmprestimos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(tblEmprestimos, Priority.ALWAYS);

        getChildren().addAll(lblTitulo, form, btnRegistrar, lblFeedback, tblEmprestimos);
    }

    private TableView<Emprestimo> criarTabelaEmprestimos() {
        TableView<Emprestimo> tabela = new TableView<>();

        TableColumn<Emprestimo, String> colUsuario = new TableColumn<>("Usuário");
        colUsuario.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getUsuario().getNome()));

        TableColumn<Emprestimo, String> colItem = new TableColumn<>("Livro");
        colItem.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getItem().getTitulo()));

        TableColumn<Emprestimo, String> colDataEmp = new TableColumn<>("Data Empréstimo");
        colDataEmp.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getDataEmprestimo().format(FORMATADOR_DATA)
        ));

        TableColumn<Emprestimo, String> colDataPrev = new TableColumn<>("Previsão Devolução");
        colDataPrev.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getDataPrevistaDevolucao().format(FORMATADOR_DATA)
        ));

        tabela.getColumns().addAll(List.of(colUsuario, colItem, colDataEmp, colDataPrev));
        tabela.setPlaceholder(new Label("Nenhum empréstimo registrado nesta sessão."));
        return tabela;
    }

    private void registrar() {
        Usuario usuario = cmbUsuario.getValue();
        Livro livro = cmbLivro.getValue();
        try {
            Emprestimo emprestimo = emprestimoController.registrarEmprestimo(
                    usuario,
                    livro,
                    dpDataEmprestimo.getValue(),
                    dpDataPrevistaDevolucao.getValue()
            );
            cmbLivro.setValue(null);
            cmbLivro.getSelectionModel().clearSelection();
            dpDataEmprestimo.setValue(LocalDate.now());
            dpDataPrevistaDevolucao.setValue(LocalDate.now().plusDays(7));
            ViewUtils.exibirSucesso(
                    lblFeedback,
                    "Empréstimo registrado para " + emprestimo.getUsuario().getNome()
                            + " — livro \"" + emprestimo.getItem().getTitulo() + "\" marcado como emprestado."
            );
        } catch (IllegalArgumentException ex) {
            ViewUtils.exibirErro(lblFeedback, ex.getMessage());
        }
    }
}
