
package br.edu.uniateneu.biblioteca.view;

import br.edu.uniateneu.biblioteca.controller.LivroController;
import br.edu.uniateneu.biblioteca.model.Livro;

import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class TelaConsultaAcervoView {

    private final LivroController livroController = new LivroController();

    private TableView<Livro> tabelaLivros;
    private TextField campoPesquisa;

    public Scene criarTela() {

        Label identificacao = new Label("SISTEMA DE BIBLIOTECA");
        identificacao.setStyle(
            "-fx-text-fill: #B58A3A;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;"
        );

        Label titulo = new Label("Consulta de Acervo");
        titulo.setStyle(
            "-fx-font-size: 26px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #243247;"
        );

        Label subtitulo = new Label(
            "Consulte os livros cadastrados na biblioteca."
        );
        subtitulo.setStyle("-fx-text-fill: #6B7280;");

        campoPesquisa = new TextField();
        campoPesquisa.setPromptText("Pesquisar por título ou autor...");
        campoPesquisa.setPrefHeight(38);

        tabelaLivros = new TableView<>();

        TableColumn<Livro, String> colunaTitulo =
            new TableColumn<>("Título");
        colunaTitulo.setCellValueFactory(
            new PropertyValueFactory<>("titulo")
        );

        TableColumn<Livro, String> colunaAutor =
            new TableColumn<>("Autor");
        colunaAutor.setCellValueFactory(
            new PropertyValueFactory<>("autor")
        );

        TableColumn<Livro, String> colunaIsbn =
            new TableColumn<>("ISBN");
        colunaIsbn.setCellValueFactory(
            new PropertyValueFactory<>("isbn")
        );

        TableColumn<Livro, Integer> colunaPaginas =
            new TableColumn<>("Páginas");
        colunaPaginas.setCellValueFactory(
            new PropertyValueFactory<>("numeroPaginas")
        );

        tabelaLivros.getColumns().addAll(
            colunaTitulo,
            colunaAutor,
            colunaIsbn,
            colunaPaginas
        );

        tabelaLivros.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        // Lista que permite pesquisar os livros cadastrados.
        FilteredList<Livro> livrosFiltrados =
            new FilteredList<>(livroController.listarLivros(), livro -> true);

        tabelaLivros.setItems(livrosFiltrados);

        // Pesquisa por título ou autor.
        campoPesquisa.textProperty().addListener(
            (observable, valorAntigo, novoValor) -> {

                livrosFiltrados.setPredicate(livro -> {

                    if (novoValor == null || novoValor.trim().isEmpty()) {
                        return true;
                    }

                    String pesquisa = novoValor.toLowerCase().trim();

                    return livro.getTitulo().toLowerCase().contains(pesquisa)
                        || livro.getAutor().toLowerCase().contains(pesquisa);
                });
            }
        );

        Label totalLivros = new Label();
        totalLivros.setStyle(
            "-fx-text-fill: #243247;" +
            "-fx-font-weight: bold;"
        );

        totalLivros.setText(
            "Total de livros cadastrados: " +
            livroController.listarLivros().size()
        );

        Button botaoVoltar = new Button("Voltar ao Menu Principal");
        botaoVoltar.setStyle(
            "-fx-background-color: #243247;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12 20;" +
            "-fx-background-radius: 6;" +
            "-fx-cursor: hand;"
        );

        botaoVoltar.setOnAction(event -> {

            TelaMenuView telaMenu = new TelaMenuView(() -> {
                // Ação de sair da conta.
            });

            Stage janela = (Stage) botaoVoltar.getScene().getWindow();

            janela.setScene(telaMenu.criarTela());
        });

        HBox rodape = new HBox(totalLivros, botaoVoltar);
        rodape.setAlignment(Pos.CENTER);
        rodape.setSpacing(20);

        VBox cartao = new VBox(18);
        cartao.setPadding(new Insets(30));
        cartao.setMaxWidth(950);
        cartao.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;"
        );

        cartao.getChildren().addAll(
            identificacao,
            titulo,
            subtitulo,
            campoPesquisa,
            tabelaLivros,
            rodape
        );

        VBox fundo = new VBox(cartao);
        fundo.setAlignment(Pos.CENTER);
        fundo.setPadding(new Insets(25));
        fundo.setStyle("-fx-background-color: #F1F4F8;");

        return new Scene(fundo, 1000, 650);
    }
}
