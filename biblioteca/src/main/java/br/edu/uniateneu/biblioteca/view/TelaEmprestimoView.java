
package br.edu.uniateneu.biblioteca.view;

import br.edu.uniateneu.biblioteca.controller.EmprestimoController;
import br.edu.uniateneu.biblioteca.controller.LivroController;
import br.edu.uniateneu.biblioteca.controller.LoginController;
import br.edu.uniateneu.biblioteca.model.Emprestimo;
import br.edu.uniateneu.biblioteca.model.Livro;
import br.edu.uniateneu.biblioteca.model.Usuario;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.time.LocalDate;

public class TelaEmprestimoView {

    private final EmprestimoController emprestimoController =
            new EmprestimoController();

    private final LivroController livroController =
            new LivroController();

    private final Usuario usuarioLogado =
            LoginController.getUsuarioTeste();

    private ComboBox<Livro> comboLivros;
    private DatePicker campoDataEmprestimo;
    private DatePicker campoDataDevolucao;
    private TableView<Emprestimo> tabelaEmprestimos;
    private Label mensagem;

    public Scene criarTela() {

        BorderPane raiz = new BorderPane();
        raiz.setStyle("-fx-background-color: #F1F4F8;");

        VBox conteudo = new VBox(20);
        conteudo.setPadding(new Insets(30));
        conteudo.setAlignment(Pos.TOP_CENTER);

        Label titulo = new Label("Registro de Empréstimos");
        titulo.setFont(Font.font("Arial", 25));
        titulo.setTextFill(Color.web("#243247"));

        Label subtitulo = new Label(
                "Registre e acompanhe os empréstimos da biblioteca."
        );
        subtitulo.setTextFill(Color.web("#64748B"));

        // Cartão de registro
        VBox cartao = new VBox(15);
        cartao.setPadding(new Insets(25));
        cartao.setMaxWidth(700);
        cartao.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12;"
        );

        Label tituloFormulario = new Label("Novo empréstimo");
        tituloFormulario.setFont(Font.font("Arial", 18));
        tituloFormulario.setTextFill(Color.web("#243247"));

        Label labelUsuario = new Label("Usuário:");
        Label nomeUsuario = new Label(usuarioLogado.getNome());
        nomeUsuario.setStyle(
                "-fx-background-color: #F1F4F8;" +
                "-fx-padding: 10;" +
                "-fx-background-radius: 5;"
        );

        Label labelLivro = new Label("Livro disponível:");

        comboLivros = new ComboBox<>();
        comboLivros.setPromptText("Selecione um livro");
        comboLivros.setMaxWidth(Double.MAX_VALUE);

        comboLivros.setItems(
                FXCollections.observableArrayList(
                        livroController.listarLivros().filtered(
                                livro -> Boolean.TRUE.equals(livro.getDisponivel())
                        )
                )
        );

        comboLivros.setCellFactory(lista -> new ListCell<Livro>() {
            @Override
            protected void updateItem(Livro livro, boolean vazio) {
                super.updateItem(livro, vazio);

                if (vazio || livro == null) {
                    setText(null);
                } else {
                    setText(livro.getTitulo() + " - " + livro.getAutor());
                }
            }
        });

        comboLivros.setButtonCell(new ListCell<Livro>() {
            @Override
            protected void updateItem(Livro livro, boolean vazio) {
                super.updateItem(livro, vazio);

                if (vazio || livro == null) {
                    setText("Selecione um livro");
                } else {
                    setText(livro.getTitulo() + " - " + livro.getAutor());
                }
            }
        });

        Label labelDataEmprestimo = new Label("Data do empréstimo:");

        campoDataEmprestimo = new DatePicker(LocalDate.now());
        campoDataEmprestimo.setMaxWidth(Double.MAX_VALUE);

        Label labelDataDevolucao = new Label("Data prevista para devolução:");

        campoDataDevolucao = new DatePicker();
        campoDataDevolucao.setMaxWidth(Double.MAX_VALUE);

        Button botaoRegistrar = new Button("Registrar empréstimo");
        botaoRegistrar.setMaxWidth(Double.MAX_VALUE);
        botaoRegistrar.setStyle(
                "-fx-background-color: #243247;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12;"
        );

        mensagem = new Label();
        mensagem.setWrapText(true);

        botaoRegistrar.setOnAction(event -> registrar());

        cartao.getChildren().addAll(
                tituloFormulario,
                labelUsuario,
                nomeUsuario,
                labelLivro,
                comboLivros,
                labelDataEmprestimo,
                campoDataEmprestimo,
                labelDataDevolucao,
                campoDataDevolucao,
                botaoRegistrar,
                mensagem
        );

        // Tabela de empréstimos
        Label tituloTabela = new Label("Empréstimos registrados");
        tituloTabela.setFont(Font.font("Arial", 18));
        tituloTabela.setTextFill(Color.web("#243247"));

        tabelaEmprestimos = new TableView<>();
        tabelaEmprestimos.setMaxWidth(900);
        tabelaEmprestimos.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        TableColumn<Emprestimo, String> colunaLivro =
                new TableColumn<>("Livro");

        colunaLivro.setCellValueFactory(dados ->
                new javafx.beans.property.SimpleStringProperty(
                        dados.getValue().getItem().getTitulo()
                )
        );

        TableColumn<Emprestimo, String> colunaUsuario =
                new TableColumn<>("Usuário");

        colunaUsuario.setCellValueFactory(dados ->
                new javafx.beans.property.SimpleStringProperty(
                        dados.getValue().getUsuario().getNome()
                )
        );

        TableColumn<Emprestimo, LocalDate> colunaData =
                new TableColumn<>("Data do empréstimo");

        colunaData.setCellValueFactory(dados ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        dados.getValue().getDataEmprestimo()
                )
        );

        TableColumn<Emprestimo, LocalDate> colunaDevolucao =
                new TableColumn<>("Previsão de devolução");

        colunaDevolucao.setCellValueFactory(dados ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        dados.getValue().getDataPrevistaDevolucao()
                )
        );

        tabelaEmprestimos.getColumns().addAll(
                colunaLivro,
                colunaUsuario,
                colunaData,
                colunaDevolucao
        );

        tabelaEmprestimos.setItems(
                emprestimoController.listarEmprestimos()
        );

        // Botão voltar
        Button botaoVoltar = new Button("Voltar ao menu");

        botaoVoltar.setStyle(
                "-fx-background-color: #B58A3A;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 10 20;"
        );

        botaoVoltar.setOnAction(event -> {
            Stage janela = (Stage) botaoVoltar.getScene().getWindow();

            TelaMenuView menu = new TelaMenuView(() -> {});
            janela.setScene(menu.criarTela());
        });

        HBox areaBotao = new HBox(botaoVoltar);
        areaBotao.setAlignment(Pos.CENTER);

        conteudo.getChildren().addAll(
                titulo,
                subtitulo,
                cartao,
                tituloTabela,
                tabelaEmprestimos,
                areaBotao
        );

        raiz.setCenter(conteudo);

        return new Scene(raiz, 950, 750);
    }

    private void registrar() {

        Livro livroSelecionado = comboLivros.getValue();

        LocalDate dataEmprestimo = campoDataEmprestimo.getValue();

        LocalDate dataDevolucao = campoDataDevolucao.getValue();

        String resultado = emprestimoController.registrarEmprestimo(
                usuarioLogado,
                livroSelecionado,
                dataEmprestimo,
                dataDevolucao
        );

        mensagem.setText(resultado);

        if (resultado.equals("Empréstimo registrado com sucesso!")) {

            mensagem.setTextFill(Color.web("#16803C"));

            // Remove o livro emprestado da lista de disponíveis
            comboLivros.getItems().remove(livroSelecionado);
            comboLivros.setValue(null);

            campoDataEmprestimo.setValue(LocalDate.now());
            campoDataDevolucao.setValue(null);

        } else {
            mensagem.setTextFill(Color.web("#DC2626"));
        }
    }
}
