package br.edu.uniateneu.biblioteca.view;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import br.edu.uniateneu.biblioteca.controller.EmprestimoController;
import br.edu.uniateneu.biblioteca.model.Emprestimo;
import br.edu.uniateneu.biblioteca.model.Livro;
import br.edu.uniateneu.biblioteca.model.Usuario;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.StringConverter;

public class TelaEmprestimoView {
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Navegador navegador;
    private final EmprestimoController controller = new EmprestimoController();

    public TelaEmprestimoView(Navegador navegador) {
        this.navegador = navegador;
    }

    public VBox criarLayout() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(20));

        Label lblTitulo = new Label("Registro de Empréstimos");
        lblTitulo.setFont(Font.font("System", FontWeight.BOLD, 16));

        Label lblFeedback = new Label();
        lblFeedback.setWrapText(true);

        ComboBox<Usuario> cbUsuario = new ComboBox<>(controller.getUsuariosAtivos());
        cbUsuario.setPromptText("Selecione o usuário");
        cbUsuario.setMaxWidth(Double.MAX_VALUE);
        cbUsuario.setConverter(new StringConverter<>() {
            @Override
            public String toString(Usuario u) {
                return u == null ? "" : u.getNome() + " (" + u.getPerfil().getDescricao() + ")";
            }

            @Override
            public Usuario fromString(String texto) {
                return null;
            }
        });

        ListView<Livro> lvLivros = new ListView<>(controller.getLivrosDisponiveis());
        lvLivros.setPlaceholder(new Label("Nenhum livro disponível."));
        lvLivros.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Livro livro, boolean vazio) {
                super.updateItem(livro, vazio);
                setText(vazio || livro == null ? null : livro.getTitulo() + " — " + livro.getAutor());
            }
        });
        VBox.setVgrow(lvLivros, Priority.ALWAYS);

        DatePicker dpDevolucao = new DatePicker(LocalDate.now().plusDays(EmprestimoController.PRAZO_PADRAO_DIAS));
        dpDevolucao.setMaxWidth(Double.MAX_VALUE);

        Button btnRegistrar = new Button("Registrar empréstimo");
        btnRegistrar.setMaxWidth(Double.MAX_VALUE);

        VBox colunaNovo = new VBox(8,
                negrito("Novo empréstimo"),
                new Label("Usuário:"), cbUsuario,
                new Label("Livros disponíveis:"), lvLivros,
                new Label("Devolução prevista:"), dpDevolucao,
                btnRegistrar);
        colunaNovo.setPrefWidth(360);

        ListView<Emprestimo> lvEmprestimos = new ListView<>(controller.getEmprestimos());
        lvEmprestimos.setPlaceholder(new Label("Nenhum empréstimo registrado."));
        lvEmprestimos.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Emprestimo emp, boolean vazio) {
                super.updateItem(emp, vazio);
                if (vazio || emp == null) {
                    setText(null);
                    setTextFill(Color.BLACK);
                    return;
                }
                setText(descrever(emp));
                if (emp.getDataDevolucaoReal() != null) {
                    setTextFill(Color.GRAY);
                } else if (controller.estaAtrasado(emp)) {
                    setTextFill(Color.RED);
                } else {
                    setTextFill(Color.BLACK);
                }
            }
        });
        VBox.setVgrow(lvEmprestimos, Priority.ALWAYS);

        Button btnDevolver = new Button("Registrar devolução do selecionado");
        btnDevolver.setMaxWidth(Double.MAX_VALUE);

        VBox colunaLista = new VBox(8, negrito("Empréstimos registrados"), lvEmprestimos, btnDevolver);
        HBox.setHgrow(colunaLista, Priority.ALWAYS);

        HBox colunas = new HBox(20, colunaNovo, colunaLista);
        VBox.setVgrow(colunas, Priority.ALWAYS);

        btnRegistrar.setOnAction(e -> {
            try {
                Emprestimo emp = controller.registrar(cbUsuario.getValue(),
                        lvLivros.getSelectionModel().getSelectedItem(), dpDevolucao.getValue());
                lblFeedback.setText("Empréstimo #" + emp.getId() + " registrado: \""
                        + emp.getItem().getTitulo() + "\" para " + emp.getUsuario().getNome() + ".");
                lblFeedback.setTextFill(Color.GREEN);
                lvLivros.getSelectionModel().clearSelection();
                dpDevolucao.setValue(LocalDate.now().plusDays(EmprestimoController.PRAZO_PADRAO_DIAS));
            } catch (IllegalArgumentException ex) {
                lblFeedback.setText(ex.getMessage());
                lblFeedback.setTextFill(Color.RED);
            }
        });

        btnDevolver.setOnAction(e -> {
            try {
                Emprestimo emp = controller.devolver(lvEmprestimos.getSelectionModel().getSelectedItem());
                String multa = emp.getValorMulta().signum() > 0
                        ? " Multa por atraso: R$ " + String.format("%.2f", emp.getValorMulta())
                        : " Sem multa.";
                lvEmprestimos.refresh();
                lblFeedback.setText("Devolução do empréstimo #" + emp.getId() + " registrada." + multa);
                lblFeedback.setTextFill(Color.GREEN);
            } catch (IllegalArgumentException ex) {
                lblFeedback.setText(ex.getMessage());
                lblFeedback.setTextFill(Color.RED);
            }
        });

        Button btnVoltar = new Button("Voltar ao menu");
        btnVoltar.setOnAction(e -> navegador.irParaMenu());
        HBox rodape = new HBox(btnVoltar);
        rodape.setAlignment(Pos.CENTER_RIGHT);

        root.getChildren().addAll(lblTitulo, colunas, lblFeedback, rodape);
        return root;
    }

    private String descrever(Emprestimo emp) {
        String base = "#" + emp.getId() + "  " + emp.getItem().getTitulo()
                + "  →  " + emp.getUsuario().getNome()
                + "\n     " + emp.getDataEmprestimo().format(FORMATO_DATA)
                + " até " + emp.getDataPrevistaDevolucao().format(FORMATO_DATA);
        if (emp.getDataDevolucaoReal() != null) {
            String multa = emp.getValorMulta().signum() > 0
                    ? " | multa R$ " + String.format("%.2f", emp.getValorMulta())
                    : "";
            return base + " | devolvido em " + emp.getDataDevolucaoReal().format(FORMATO_DATA) + multa;
        }
        return base + (controller.estaAtrasado(emp) ? " | ATRASADO" : " | em aberto");
    }

    private Label negrito(String texto) {
        Label label = new Label(texto);
        label.setFont(Font.font("System", FontWeight.BOLD, 13));
        return label;
    }
}
