package br.edu.uniateneu.biblioteca.view;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import br.edu.uniateneu.biblioteca.controller.EmprestimoController;
import br.edu.uniateneu.biblioteca.controller.LivroController;
import br.edu.uniateneu.biblioteca.controller.LoginController;
import br.edu.uniateneu.biblioteca.model.Emprestimo;
import br.edu.uniateneu.biblioteca.model.Livro;
import br.edu.uniateneu.biblioteca.model.Usuario;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * View JavaFX para o módulo de Registro de Empréstimos ({@link Emprestimo}),
 * associando {@link Usuario} e {@link Livro}.
 */
public class RegistroEmprestimoView extends VBox {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final NumberFormat FORMATO_MOEDA = NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));

    private final Usuario usuarioLogado;
    private final LoginController loginController;
    private final LivroController livroController;
    private final EmprestimoController emprestimoController;
    private final Runnable onEmprestimoAlterado;

    private final ComboBox<Usuario> comboUsuario = new ComboBox<>();
    private final ComboBox<Livro> comboLivro = new ComboBox<>();
    private final DatePicker dpDataEmprestimo = new DatePicker(LocalDate.now());
    private final DatePicker dpDataPrevista = new DatePicker(LocalDate.now().plusDays(7));
    private final Label lblFeedback = new Label();

    private final TableView<Emprestimo> tabelaEmprestimos = new TableView<>();
    private final Button btnRegistrarDevolucao = new Button("Registrar Devolução");
    private final Label lblContador = new Label();

    public RegistroEmprestimoView(
            Usuario usuarioLogado,
            LoginController loginController,
            LivroController livroController,
            EmprestimoController emprestimoController,
            Runnable onEmprestimoAlterado
    ) {
        super(16);
        this.usuarioLogado = usuarioLogado;
        this.loginController = loginController;
        this.livroController = livroController;
        this.emprestimoController = emprestimoController;
        this.onEmprestimoAlterado = onEmprestimoAlterado;

        getStyleClass().add("module-container");
        montarLayout();
        atualizarDados();
    }

    private void montarLayout() {
        VBox cardFormulario = criarCardFormulario();
        VBox cardTabela = criarCardTabela();
        VBox.setVgrow(cardTabela, Priority.ALWAYS);

        getChildren().addAll(cardFormulario, cardTabela);
    }

    private VBox criarCardFormulario() {
        Label lblTitulo = new Label("Novo Empréstimo");
        lblTitulo.getStyleClass().add("section-title");

        Label lblSubtitulo = new Label("Associe um usuário ativo a um livro disponível do acervo.");
        lblSubtitulo.getStyleClass().add("section-subtitle");

        configurarCombos();

        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(12);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        grid.getColumnConstraints().addAll(col1, col2);

        dpDataEmprestimo.setMaxWidth(Double.MAX_VALUE);
        DatePickerUtils.configurar(dpDataEmprestimo);
        dpDataPrevista.setMaxWidth(Double.MAX_VALUE);
        DatePickerUtils.configurar(dpDataPrevista);

        grid.add(criarCampo("Usuário *", comboUsuario), 0, 0);
        grid.add(criarCampo("Livro Disponível *", comboLivro), 1, 0);
        grid.add(criarCampo("Data do Empréstimo *", dpDataEmprestimo), 0, 1);
        grid.add(criarCampo("Previsão de Devolução *", dpDataPrevista), 1, 1);

        lblFeedback.setWrapText(true);
        lblFeedback.setMaxWidth(Double.MAX_VALUE);
        ocultarFeedback();

        Button btnRegistrar = new Button("Registrar Empréstimo");
        btnRegistrar.getStyleClass().add("btn-primary");
        btnRegistrar.setOnAction(event -> registrarEmprestimo());

        HBox barraAcao = new HBox(10, btnRegistrar);
        barraAcao.setAlignment(Pos.CENTER_RIGHT);

        VBox card = new VBox(14, new VBox(4, lblTitulo, lblSubtitulo), grid, lblFeedback, barraAcao);
        card.getStyleClass().add("section-card");
        return card;
    }

    private void configurarCombos() {
        comboUsuario.setMaxWidth(Double.MAX_VALUE);
        comboUsuario.setPromptText("Selecione o usuário");
        comboUsuario.setCellFactory(lv -> criarCelulaUsuario());
        comboUsuario.setButtonCell(criarCelulaUsuario());

        comboLivro.setMaxWidth(Double.MAX_VALUE);
        comboLivro.setPromptText("Selecione um livro disponível");
        comboLivro.setCellFactory(lv -> criarCelulaLivro(false));
        comboLivro.setButtonCell(criarCelulaLivro(true));
    }

    private ListCell<Usuario> criarCelulaUsuario() {
        return new ListCell<>() {
            @Override
            protected void updateItem(Usuario usuario, boolean empty) {
                super.updateItem(usuario, empty);
                if (empty || usuario == null) {
                    setText(null);
                } else {
                    String perfil = usuario.getPerfil() != null ? usuario.getPerfil().getDescricao() : "Usuário";
                    setText(usuario.getNome() + " (" + perfil + ") — " + usuario.getEmail());
                }
            }
        };
    }

    private ListCell<Livro> criarCelulaLivro(boolean isButtonCell) {
        return new ListCell<>() {
            @Override
            protected void updateItem(Livro livro, boolean empty) {
                super.updateItem(livro, empty);
                if (empty || livro == null) {
                    setText(isButtonCell ? comboLivro.getPromptText() : null);
                } else {
                    setText(livro.getTitulo() + " — " + livro.getAutor() + " (ISBN: " + livro.getIsbn() + ")");
                }
            }
        };
    }

    @SuppressWarnings("unchecked")
    private VBox criarCardTabela() {
        Label lblTitulo = new Label("Empréstimos Registrados");
        lblTitulo.getStyleClass().add("section-title");

        lblContador.getStyleClass().add("summary-pill");

        btnRegistrarDevolucao.getStyleClass().add("btn-secondary");
        btnRegistrarDevolucao.setDisable(true);
        btnRegistrarDevolucao.setOnAction(event -> registrarDevolucaoSelecionada());

        Region espacador = new Region();
        HBox.setHgrow(espacador, Priority.ALWAYS);

        HBox topo = new HBox(12, lblTitulo, lblContador, espacador, btnRegistrarDevolucao);
        topo.setAlignment(Pos.CENTER_LEFT);

        TableColumn<Emprestimo, Long> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getId()));
        colId.setPrefWidth(50);
        colId.setMaxWidth(65);
        colId.setStyle("-fx-alignment: CENTER;");

        TableColumn<Emprestimo, String> colUsuario = new TableColumn<>("Usuário");
        colUsuario.setCellValueFactory(data -> {
            Usuario u = data.getValue().getUsuario();
            if (u == null) {
                return new SimpleStringProperty("-");
            }
            String perfil = u.getPerfil() != null ? " (" + u.getPerfil().getDescricao() + ")" : "";
            return new SimpleStringProperty(u.getNome() + perfil);
        });
        colUsuario.setPrefWidth(210);

        TableColumn<Emprestimo, String> colLivro = new TableColumn<>("Livro");
        colLivro.setCellValueFactory(data -> {
            var item = data.getValue().getItem();
            return new SimpleStringProperty(item != null ? item.getTitulo() : "-");
        });
        colLivro.setPrefWidth(230);

        TableColumn<Emprestimo, LocalDate> colDataEmprestimo = new TableColumn<>("Empréstimo");
        colDataEmprestimo.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getDataEmprestimo()));
        colDataEmprestimo.setPrefWidth(100);
        colDataEmprestimo.setStyle("-fx-alignment: CENTER;");
        colDataEmprestimo.setCellFactory(col -> criarCelulaData("-"));

        TableColumn<Emprestimo, LocalDate> colPrevisao = new TableColumn<>("Previsão");
        colPrevisao.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getDataPrevistaDevolucao()));
        colPrevisao.setPrefWidth(100);
        colPrevisao.setStyle("-fx-alignment: CENTER;");
        colPrevisao.setCellFactory(col -> criarCelulaData("-"));

        TableColumn<Emprestimo, LocalDate> colDevolucao = new TableColumn<>("Devolução");
        colDevolucao.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getDataDevolucaoReal()));
        colDevolucao.setPrefWidth(105);
        colDevolucao.setStyle("-fx-alignment: CENTER;");
        colDevolucao.setCellFactory(col -> criarCelulaData("Em aberto"));

        TableColumn<Emprestimo, BigDecimal> colMulta = new TableColumn<>("Multa");
        colMulta.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getValorMulta()));
        colMulta.setPrefWidth(90);
        colMulta.setStyle("-fx-alignment: CENTER;");
        colMulta.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal valor, boolean empty) {
                super.updateItem(valor, empty);
                if (empty) {
                    setText(null);
                } else {
                    BigDecimal seguro = valor != null ? valor : BigDecimal.ZERO;
                    setText(FORMATO_MOEDA.format(seguro));
                }
            }
        });

        TableColumn<Emprestimo, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(data ->
                new SimpleStringProperty(emprestimoController.obterStatus(data.getValue(), LocalDate.now()))
        );
        colStatus.setPrefWidth(115);
        colStatus.setStyle("-fx-alignment: CENTER;");
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                getStyleClass().removeAll("status-devolvido", "status-emprestado", "status-atrasado");
                if (empty || status == null) {
                    setText(null);
                } else {
                    setText(status);
                    switch (status) {
                        case "Devolvido" -> getStyleClass().add("status-devolvido");
                        case "Atrasado" -> getStyleClass().add("status-atrasado");
                        default -> getStyleClass().add("status-emprestado");
                    }
                }
            }
        });

        tabelaEmprestimos.getColumns().setAll(
                colId, colUsuario, colLivro, colDataEmprestimo, colPrevisao, colDevolucao, colMulta, colStatus
        );
        tabelaEmprestimos.setItems(emprestimoController.getEmprestimos());
        tabelaEmprestimos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabelaEmprestimos.setPlaceholder(new Label("Nenhum empréstimo registrado até o momento."));

        tabelaEmprestimos.getSelectionModel().selectedItemProperty().addListener((obs, antigo, selecionado) ->
                atualizarEstadoBotaoDevolucao(selecionado)
        );

        VBox.setVgrow(tabelaEmprestimos, Priority.ALWAYS);

        VBox card = new VBox(12, topo, tabelaEmprestimos);
        card.getStyleClass().add("section-card");
        return card;
    }

    private TableCell<Emprestimo, LocalDate> criarCelulaData(String textoQuandoNulo) {
        return new TableCell<>() {
            @Override
            protected void updateItem(LocalDate data, boolean empty) {
                super.updateItem(data, empty);
                if (empty) {
                    setText(null);
                } else if (data == null) {
                    setText(textoQuandoNulo);
                } else {
                    setText(FORMATO_DATA.format(data));
                }
            }
        };
    }

    private VBox criarCampo(String rotulo, javafx.scene.Node controle) {
        Label label = new Label(rotulo);
        label.getStyleClass().add("field-label");
        return new VBox(6, label, controle);
    }

    private void registrarEmprestimo() {
        ocultarFeedback();
        try {
            LocalDate dataEmprestimo = DatePickerUtils.obterDataValidada(dpDataEmprestimo, "Data do empréstimo");
            LocalDate dataPrevista = DatePickerUtils.obterDataValidada(dpDataPrevista, "Previsão de devolução");

            Emprestimo emprestimo = emprestimoController.registrarEmprestimo(
                    comboUsuario.getValue(),
                    comboLivro.getValue(),
                    dataEmprestimo,
                    dataPrevista
            );

            atualizarDados();
            DatePickerUtils.definirData(dpDataEmprestimo, LocalDate.now());
            DatePickerUtils.definirData(dpDataPrevista, LocalDate.now().plusDays(7));
            exibirFeedback(
                    "Empréstimo #" + emprestimo.getId() + " registrado: \""
                            + emprestimo.getItem().getTitulo() + "\" para "
                            + emprestimo.getUsuario().getNome() + ".",
                    true
            );

            if (onEmprestimoAlterado != null) {
                onEmprestimoAlterado.run();
            }
        } catch (IllegalArgumentException ex) {
            exibirFeedback(ex.getMessage(), false);
        }
    }

    private void registrarDevolucaoSelecionada() {
        ocultarFeedback();
        Emprestimo selecionado = tabelaEmprestimos.getSelectionModel().getSelectedItem();
        try {
            emprestimoController.registrarDevolucao(selecionado, LocalDate.now());
            atualizarDados();

            String mensagemMulta = selecionado.getValorMulta() != null
                    && selecionado.getValorMulta().compareTo(BigDecimal.ZERO) > 0
                    ? " Multa aplicada: " + FORMATO_MOEDA.format(selecionado.getValorMulta()) + "."
                    : " Devolução sem multa.";
            exibirFeedback(
                    "Devolução do empréstimo #" + selecionado.getId() + " registrada com sucesso." + mensagemMulta,
                    true
            );

            if (onEmprestimoAlterado != null) {
                onEmprestimoAlterado.run();
            }
        } catch (IllegalArgumentException ex) {
            exibirFeedback(ex.getMessage(), false);
        }
    }

    public void atualizarDados() {
        Usuario usuarioSelecionado = comboUsuario.getValue();
        comboUsuario.getItems().setAll(loginController.getUsuariosAtivos());
        if (usuarioSelecionado != null && comboUsuario.getItems().contains(usuarioSelecionado)) {
            comboUsuario.setValue(usuarioSelecionado);
        } else if (usuarioLogado != null && comboUsuario.getItems().contains(usuarioLogado)) {
            comboUsuario.setValue(usuarioLogado);
        } else if (!comboUsuario.getItems().isEmpty()) {
            comboUsuario.setValue(comboUsuario.getItems().get(0));
        }

        Livro livroSelecionado = comboLivro.getValue();
        var livrosDisponiveis = livroController.getLivrosDisponiveis();
        comboLivro.getItems().setAll(livrosDisponiveis);
        if (livroSelecionado != null && livrosDisponiveis.contains(livroSelecionado)) {
            comboLivro.setValue(livroSelecionado);
        } else {
            comboLivro.setValue(null);
        }
        comboLivro.setPromptText(livrosDisponiveis.isEmpty()
                ? "Nenhum livro disponível no momento"
                : "Selecione um livro disponível");

        long emAberto = emprestimoController.getEmprestimos().stream()
                .filter(e -> e.getDataDevolucaoReal() == null)
                .count();
        lblContador.setText(emprestimoController.getEmprestimos().size() + " registro(s) • " + emAberto + " em aberto");

        tabelaEmprestimos.refresh();
        atualizarEstadoBotaoDevolucao(tabelaEmprestimos.getSelectionModel().getSelectedItem());
    }

    private void atualizarEstadoBotaoDevolucao(Emprestimo selecionado) {
        btnRegistrarDevolucao.setDisable(selecionado == null || selecionado.getDataDevolucaoReal() != null);
    }

    private void exibirFeedback(String mensagem, boolean sucesso) {
        lblFeedback.setText(mensagem);
        lblFeedback.getStyleClass().removeAll("feedback-error", "feedback-success");
        lblFeedback.getStyleClass().add(sucesso ? "feedback-success" : "feedback-error");
        lblFeedback.setManaged(true);
        lblFeedback.setVisible(true);
    }

    private void ocultarFeedback() {
        lblFeedback.setText("");
        lblFeedback.setManaged(false);
        lblFeedback.setVisible(false);
    }
}

