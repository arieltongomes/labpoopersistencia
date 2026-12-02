package br.edu.uniateneu.biblioteca.view;

import java.time.LocalDate;

import br.edu.uniateneu.biblioteca.controller.LivroController;
import br.edu.uniateneu.biblioteca.model.Categoria;
import br.edu.uniateneu.biblioteca.model.Livro;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 * View JavaFX para o módulo de Cadastro de Livros ({@link Livro}).
 */
public class CadastroLivroView extends ScrollPane {

    private final LivroController livroController;
    private final Runnable onLivroCadastrado;

    private final TextField campoTitulo = new TextField();
    private final TextField campoAutor = new TextField();
    private final TextField campoIsbn = new TextField();
    private final ComboBox<Categoria> comboCategoria = new ComboBox<>();
    private final TextField campoPaginas = new TextField();
    private final DatePicker dpDataAquisicao = new DatePicker(LocalDate.now());
    private final CheckBox checkDisponivel = new CheckBox("Livro disponível para empréstimo");
    private final Label lblFeedback = new Label();
    private final Label lblResumoAcervo = new Label();

    public CadastroLivroView(LivroController livroController, Runnable onLivroCadastrado) {
        this.livroController = livroController;
        this.onLivroCadastrado = onLivroCadastrado;

        getStyleClass().add("module-scroll");
        setFitToWidth(true);
        montarLayout();
        atualizarResumo();
    }

    private void montarLayout() {
        VBox container = new VBox(16);
        container.getStyleClass().add("module-container");
        container.setAlignment(Pos.TOP_CENTER);

        VBox card = new VBox(18);
        card.getStyleClass().add("section-card");
        card.setMaxWidth(820);

        Label lblTituloSecao = new Label("Cadastro de Novo Livro");
        lblTituloSecao.getStyleClass().add("section-title");

        Label lblSubtitulo = new Label("Preencha os dados bibliográficos para incluir um novo exemplar no acervo.");
        lblSubtitulo.getStyleClass().add("section-subtitle");

        lblResumoAcervo.getStyleClass().add("summary-pill");

        Region espacador = new Region();
        HBox.setHgrow(espacador, Priority.ALWAYS);

        HBox topoCard = new HBox(12, new VBox(4, lblTituloSecao, lblSubtitulo), espacador, lblResumoAcervo);
        topoCard.setAlignment(Pos.CENTER_LEFT);

        configurarCampos();

        GridPane formulario = new GridPane();
        formulario.setHgap(16);
        formulario.setVgap(14);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        formulario.getColumnConstraints().addAll(col1, col2);

        formulario.add(criarCampo("Título *", campoTitulo), 0, 0, 2, 1);
        formulario.add(criarCampo("Autor *", campoAutor), 0, 1);
        formulario.add(criarCampo("ISBN *", campoIsbn), 1, 1);
        formulario.add(criarCampo("Categoria *", comboCategoria), 0, 2);
        formulario.add(criarCampo("Número de Páginas", campoPaginas), 1, 2);
        formulario.add(criarCampo("Data de Aquisição *", dpDataAquisicao), 0, 3);

        VBox boxDisponivel = new VBox(6, criarRotulo("Disponibilidade"), checkDisponivel);
        boxDisponivel.setAlignment(Pos.CENTER_LEFT);
        formulario.add(boxDisponivel, 1, 3);

        lblFeedback.setWrapText(true);
        lblFeedback.setMaxWidth(Double.MAX_VALUE);
        ocultarFeedback();

        Button btnCadastrar = new Button("Cadastrar Livro");
        btnCadastrar.getStyleClass().add("btn-primary");
        btnCadastrar.setOnAction(event -> salvarLivro());

        Button btnLimpar = new Button("Limpar Campos");
        btnLimpar.getStyleClass().add("btn-secondary");
        btnLimpar.setOnAction(event -> {
            limparFormulario();
            ocultarFeedback();
        });

        HBox barraBotoes = new HBox(10, btnCadastrar, btnLimpar);
        barraBotoes.setAlignment(Pos.CENTER_RIGHT);

        card.getChildren().addAll(topoCard, formulario, lblFeedback, barraBotoes);
        container.getChildren().add(card);
        setContent(container);
    }

    private void configurarCampos() {
        campoTitulo.setPromptText("Ex: Arquitetura Limpa");
        campoAutor.setPromptText("Ex: Robert C. Martin");
        campoIsbn.setPromptText("Ex: 978-8550804606");

        comboCategoria.getItems().setAll(Categoria.values());
        comboCategoria.setPromptText("Selecione uma categoria");
        comboCategoria.setMaxWidth(Double.MAX_VALUE);
        comboCategoria.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(Categoria item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getDescricao());
            }
        });
        comboCategoria.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Categoria item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Selecione uma categoria" : item.getDescricao());
            }
        });
        comboCategoria.setConverter(new StringConverter<>() {
            @Override
            public String toString(Categoria categoria) {
                return categoria == null ? "" : categoria.getDescricao();
            }

            @Override
            public Categoria fromString(String string) {
                return null;
            }
        });

        campoPaginas.setPromptText("Ex: 432");
        campoPaginas.setTextFormatter(new TextFormatter<>(change ->
                change.getControlNewText().matches("\\d*") ? change : null
        ));

        dpDataAquisicao.setMaxWidth(Double.MAX_VALUE);
        DatePickerUtils.configurar(dpDataAquisicao);
        checkDisponivel.setSelected(true);
    }

    private VBox criarCampo(String rotulo, javafx.scene.Node controle) {
        return new VBox(6, criarRotulo(rotulo), controle);
    }

    private Label criarRotulo(String texto) {
        Label label = new Label(texto);
        label.getStyleClass().add("field-label");
        return label;
    }

    private void salvarLivro() {
        ocultarFeedback();

        try {
            Integer numeroPaginas = null;
            String textoPaginas = campoPaginas.getText();
            if (textoPaginas != null && !textoPaginas.isBlank()) {
                numeroPaginas = Integer.parseInt(textoPaginas.trim());
            }

            LocalDate dataAquisicao = DatePickerUtils.obterDataValidada(dpDataAquisicao, "Data de aquisição");

            Livro salvo = livroController.cadastrarLivro(
                    campoTitulo.getText(),
                    campoAutor.getText(),
                    campoIsbn.getText(),
                    comboCategoria.getValue(),
                    numeroPaginas,
                    dataAquisicao,
                    checkDisponivel.isSelected()
            );

            limparFormulario();
            atualizarResumo();
            exibirFeedback(
                    "Livro \"" + salvo.getTitulo() + "\" (ID #" + salvo.getId()
                            + ", ISBN " + salvo.getIsbn() + ") cadastrado com sucesso.",
                    true
            );

            if (onLivroCadastrado != null) {
                onLivroCadastrado.run();
            }
        } catch (NumberFormatException ex) {
            exibirFeedback("Informe um número válido para a quantidade de páginas.", false);
        } catch (IllegalArgumentException ex) {
            exibirFeedback(ex.getMessage(), false);
        }
    }

    private void limparFormulario() {
        campoTitulo.clear();
        campoAutor.clear();
        campoIsbn.clear();
        comboCategoria.setValue(null);
        campoPaginas.clear();
        DatePickerUtils.definirData(dpDataAquisicao, LocalDate.now());
        checkDisponivel.setSelected(true);
        campoTitulo.requestFocus();
    }

    public void atualizarResumo() {
        int total = livroController.getLivros().size();
        int disponiveis = livroController.getLivrosDisponiveis().size();
        lblResumoAcervo.setText("Acervo: " + total + " livro(s) • " + disponiveis + " disponível(is)");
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

