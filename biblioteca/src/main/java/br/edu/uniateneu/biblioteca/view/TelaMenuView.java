
package br.edu.uniateneu.biblioteca.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class TelaMenuView {

    private final Runnable acaoSair;

    public TelaMenuView(Runnable acaoSair) {
        this.acaoSair = acaoSair;
    }

    public Scene criarTela() {

        Label identificacao = new Label("SISTEMA DE BIBLIOTECA");

        identificacao.setStyle(
            "-fx-text-fill: #B58A3A;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;"
        );

        Label titulo = new Label("Menu Principal");

        titulo.setStyle(
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #243247;"
        );

        Label subtitulo = new Label(
            "Selecione o módulo que deseja acessar."
        );

        subtitulo.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #6B7280;"
        );

        Button botaoLivros = criarBotao("Cadastro de Livros");
        Button botaoConsulta = criarBotao("Consulta de Acervo");
        Button botaoEmprestimos = criarBotao("Registro de Empréstimos");

        // Cadastro de Livros
        botaoLivros.setOnAction(event -> {

            TelaCadastroLivroView telaCadastro =
                new TelaCadastroLivroView();

            Stage janela = (Stage) botaoLivros.getScene().getWindow();

            janela.setScene(telaCadastro.criarTela());
        });

        // Consulta de Acervo
        botaoConsulta.setOnAction(event -> {

            TelaConsultaAcervoView telaConsulta =
                new TelaConsultaAcervoView();

            Stage janela = (Stage) botaoConsulta.getScene().getWindow();

            janela.setScene(telaConsulta.criarTela());
        });

        // Registro de Empréstimos
        botaoEmprestimos.setOnAction(event -> {

            TelaEmprestimoView telaEmprestimo =
                new TelaEmprestimoView();

            Stage janela = (Stage) botaoEmprestimos.getScene().getWindow();

            janela.setScene(telaEmprestimo.criarTela());
        });

        // Sair da conta
        Button botaoSair = new Button("Sair da conta");

        botaoSair.setMaxWidth(Double.MAX_VALUE);
        botaoSair.setPrefHeight(40);

        botaoSair.setStyle(
            "-fx-background-color: #E5E7EB;" +
            "-fx-text-fill: #243247;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );

        botaoSair.setOnAction(event -> acaoSair.run());

        // Cartão principal
        VBox cartao = new VBox(16);

        cartao.setAlignment(Pos.CENTER);
        cartao.setMaxWidth(390);
        cartao.setPadding(new Insets(35));

        cartao.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 14;" +
            "-fx-border-color: #E5E7EB;" +
            "-fx-border-radius: 14;"
        );

        cartao.getChildren().addAll(
            identificacao,
            titulo,
            subtitulo,
            botaoLivros,
            botaoConsulta,
            botaoEmprestimos,
            botaoSair
        );

        // Fundo da tela
        VBox fundo = new VBox(cartao);

        fundo.setAlignment(Pos.CENTER);
        fundo.setPadding(new Insets(25));

        fundo.setStyle("-fx-background-color: #F1F4F8;");

        return new Scene(fundo, 600, 520);
    }

    // Método para padronizar os botões
    private Button criarBotao(String texto) {

        Button botao = new Button(texto);

        botao.setMaxWidth(Double.MAX_VALUE);
        botao.setPrefHeight(45);

        botao.setStyle(
            "-fx-background-color: #243247;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );

        return botao;
    }

    // Mensagem utilizada para módulos ainda não implementados
    private void mostrarMensagem(String modulo) {

        javafx.scene.control.Alert alerta =
            new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.INFORMATION
            );

        alerta.setTitle("Sistema de Biblioteca");
        alerta.setHeaderText(modulo);

        alerta.setContentText(
            "Vamos implementar esta funcionalidade nas próximas etapas."
        );

        alerta.showAndWait();
    }
}
