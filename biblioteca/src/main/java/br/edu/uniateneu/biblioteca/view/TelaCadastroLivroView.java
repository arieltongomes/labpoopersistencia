
package br.edu.uniateneu.biblioteca.view;

import br.edu.uniateneu.biblioteca.controller.LivroController;
import br.edu.uniateneu.biblioteca.model.Livro;

import java.time.LocalDate;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class TelaCadastroLivroView {

    private TextField campoTitulo;
    private TextField campoAutor;
    private TextField campoIsbn;
    private TextField campoPaginas;
    private DatePicker campoData;
    private ComboBox<String> campoDisponibilidade;

    private final LivroController livroController = new LivroController();

    public Scene criarTela() {

        Label identificacao = new Label("SISTEMA DE BIBLIOTECA");
        identificacao.setStyle(
            "-fx-text-fill: #B58A3A;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;"
        );

        Label titulo = new Label("Cadastro de Livros");
        titulo.setStyle(
            "-fx-font-size: 25px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #243247;"
        );

        Label subtitulo = new Label("Preencha os dados do livro");
        subtitulo.setStyle("-fx-text-fill: #777777;");

        campoTitulo = new TextField();
        campoTitulo.setPromptText("Digite o título do livro");

        campoAutor = new TextField();
        campoAutor.setPromptText("Digite o nome do autor");

        campoIsbn = new TextField();
        campoIsbn.setPromptText("Digite o ISBN");

        campoPaginas = new TextField();
        campoPaginas.setPromptText("Ex: 250");

        campoData = new DatePicker();
        campoData.setPromptText("Data de aquisição");
        campoData.setMaxWidth(Double.MAX_VALUE);

        campoDisponibilidade = new ComboBox<>(
            FXCollections.observableArrayList(
                "Disponível",
                "Indisponível"
            )
        );
        campoDisponibilidade.setPromptText("Selecione");
        campoDisponibilidade.setMaxWidth(Double.MAX_VALUE);
        campoDisponibilidade.setValue("Disponível");

        GridPane formulario = new GridPane();
        formulario.setHgap(15);
        formulario.setVgap(12);

        adicionarCampo(formulario, "Título:", campoTitulo, 0);
        adicionarCampo(formulario, "Autor:", campoAutor, 1);
        adicionarCampo(formulario, "ISBN:", campoIsbn, 2);
        adicionarCampo(formulario, "Número de páginas:", campoPaginas, 3);
        adicionarCampo(formulario, "Data de aquisição:", campoData, 4);
        adicionarCampo(formulario, "Disponibilidade:", campoDisponibilidade, 5);

        Button botaoCadastrar = new Button("Cadastrar livro");
        botaoCadastrar.setStyle(
            "-fx-background-color: #243247;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12 25;" +
            "-fx-background-radius: 6;" +
            "-fx-cursor: hand;"
        );

        botaoCadastrar.setOnAction(event -> cadastrarLivro());

        Button botaoLimpar = new Button("Limpar");
        botaoLimpar.setStyle(
            "-fx-background-color: #e4e7ec;" +
            "-fx-text-fill: #243247;" +
            "-fx-padding: 12 25;" +
            "-fx-background-radius: 6;"
        );

        botaoLimpar.setOnAction(event -> limparCampos());

        Button botaoVoltar = new Button("Voltar ao Menu Principal");
        botaoVoltar.setStyle(
            "-fx-background-color: #E5E7EB;" +
            "-fx-text-fill: #243247;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12 18;" +
            "-fx-background-radius: 6;" +
            "-fx-cursor: hand;"
        );

        botaoVoltar.setOnAction(event -> {
            TelaMenuView telaMenu = new TelaMenuView(() -> {
                // Ação de sair da conta
            });

            Stage janela = (Stage) botaoVoltar.getScene().getWindow();
            janela.setScene(telaMenu.criarTela());
        });

        HBox botoes = new HBox(
            12,
            botaoVoltar,
            botaoCadastrar,
            botaoLimpar
        );
        botoes.setAlignment(Pos.CENTER);

        VBox cartao = new VBox(18);
        cartao.setAlignment(Pos.CENTER);
        cartao.setPadding(new Insets(30));
        cartao.setMaxWidth(600);
        cartao.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;"
        );

        cartao.getChildren().addAll(
            identificacao,
            titulo,
            subtitulo,
            formulario,
            botoes
        );

        VBox layout = new VBox(cartao);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(25));
        layout.setStyle("-fx-background-color: #F1F4F8;");

        return new Scene(layout, 800, 700);
    }

    private void adicionarCampo(
        GridPane formulario,
        String texto,
        javafx.scene.control.Control campo,
        int linha
    ) {
        Label label = new Label(texto);
        label.setStyle(
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #243247;"
        );

        formulario.add(label, 0, linha);
        formulario.add(campo, 1, linha);

        campo.setMaxWidth(Double.MAX_VALUE);
    }

    private void cadastrarLivro() {

        String titulo = campoTitulo.getText().trim();
        String autor = campoAutor.getText().trim();
        String isbn = campoIsbn.getText().trim();
        String paginasTexto = campoPaginas.getText().trim();
        LocalDate data = campoData.getValue();

        if (titulo.isEmpty() || autor.isEmpty() ||
            isbn.isEmpty() || paginasTexto.isEmpty() || data == null) {

            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Campos obrigatórios",
                "Preencha todos os campos antes de cadastrar."
            );
            return;
        }

        int paginas;

        try {
            paginas = Integer.parseInt(paginasTexto);

            if (paginas <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException erro) {
            mostrarAlerta(
                Alert.AlertType.ERROR,
                "Número inválido",
                "Informe uma quantidade de páginas válida."
            );
            return;
        }

        Boolean disponivel =
            campoDisponibilidade.getValue().equals("Disponível");

        Livro livro = new Livro(
            titulo,
            data,
            disponivel,
            autor,
            isbn,
            paginas
        );

        // Adiciona o livro à lista compartilhada
        livroController.cadastrarLivro(livro);

        mostrarAlerta(
            Alert.AlertType.INFORMATION,
            "Cadastro realizado",
            "Livro cadastrado na memória com sucesso!\n\n" +
            "Título: " + livro.getTitulo() + "\n" +
            "Autor: " + livro.getAutor() + "\n" +
            "ISBN: " + livro.getIsbn()
        );

        limparCampos();
    }

    private void limparCampos() {
        campoTitulo.clear();
        campoAutor.clear();
        campoIsbn.clear();
        campoPaginas.clear();
        campoData.setValue(null);
        campoDisponibilidade.setValue("Disponível");
    }

    private void mostrarAlerta(
        Alert.AlertType tipo,
        String titulo,
        String mensagem
    ) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }
}
