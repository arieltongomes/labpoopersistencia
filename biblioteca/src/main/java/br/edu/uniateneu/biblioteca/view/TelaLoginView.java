
package br.edu.uniateneu.biblioteca.view;

import br.edu.uniateneu.biblioteca.controller.LoginController;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;

public class TelaLoginView {

    private TextField campoEmail;
    private PasswordField campoSenha;
    private Button botaoEntrar;
    private Label mensagem;

    private final LoginController controller = new LoginController();

    // Ação executada quando o login for realizado com sucesso
    private final Runnable acaoLoginSucesso;

    // Construtor que recebe a ação de navegação para o menu
    public TelaLoginView(Runnable acaoLoginSucesso) {
        this.acaoLoginSucesso = acaoLoginSucesso;
    }

    public Scene criarTela() {

        // Identificação do sistema
        Label identificacao = new Label("SISTEMA DE BIBLIOTECA");
        identificacao.setStyle(
            "-fx-text-fill: #B58A3A;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;"
        );

        // Título
        Label titulo = new Label("Bem-vindo!");
        titulo.setStyle(
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #243247;"
        );

        Label subtitulo = new Label(
            "Entre com seus dados para acessar o sistema."
        );
        subtitulo.setWrapText(true);
        subtitulo.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #6B7280;"
        );

        // Campo de e-mail
        Label labelEmail = new Label("E-mail");
        labelEmail.setStyle(
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #374151;"
        );

        campoEmail = new TextField();
        campoEmail.setPromptText("Digite seu e-mail");
        campoEmail.setPrefHeight(42);
        campoEmail.setMaxWidth(Double.MAX_VALUE);
        campoEmail.setStyle(
            "-fx-background-color: #F8FAFC;" +
            "-fx-border-color: #D8DEE8;" +
            "-fx-border-radius: 7;" +
            "-fx-background-radius: 7;" +
            "-fx-padding: 10;"
        );

        // Campo de senha
        Label labelSenha = new Label("Senha");
        labelSenha.setStyle(
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #374151;"
        );

        campoSenha = new PasswordField();
        campoSenha.setPromptText("Digite sua senha");
        campoSenha.setPrefHeight(42);
        campoSenha.setMaxWidth(Double.MAX_VALUE);
        campoSenha.setStyle(
            "-fx-background-color: #F8FAFC;" +
            "-fx-border-color: #D8DEE8;" +
            "-fx-border-radius: 7;" +
            "-fx-background-radius: 7;" +
            "-fx-padding: 10;"
        );

        // Botão de entrada
        botaoEntrar = new Button("Entrar no sistema");
        botaoEntrar.setPrefHeight(45);
        botaoEntrar.setMaxWidth(Double.MAX_VALUE);
        botaoEntrar.setDefaultButton(true);

        botaoEntrar.setStyle(
            "-fx-background-color: #243247;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );

        // Mensagem de retorno
        mensagem = new Label("");
        mensagem.setWrapText(true);
        mensagem.setAlignment(Pos.CENTER);
        mensagem.setMaxWidth(Double.MAX_VALUE);
        mensagem.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #B42318;"
        );

        // Ação do botão
        botaoEntrar.setOnAction(event -> realizarLogin());

        // Permite pressionar Enter no campo de senha
        campoSenha.setOnAction(event -> realizarLogin());

        // Organização dos elementos do formulário
        VBox formulario = new VBox(8);
        formulario.getChildren().addAll(
            labelEmail,
            campoEmail,
            labelSenha,
            campoSenha
        );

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
            formulario,
            botaoEntrar,
            mensagem
        );

        // Fundo da janela
        StackPane fundo = new StackPane();
        fundo.setPadding(new Insets(25));
        fundo.setStyle("-fx-background-color: #F1F4F8;");
        fundo.getChildren().add(cartao);

        return new Scene(fundo, 520, 480);
    }

    // Método que realiza a autenticação
    private void realizarLogin() {

        String email = campoEmail.getText();
        String senha = campoSenha.getText();

        String resultado = controller.autenticar(email, senha);

        mensagem.setText(resultado);

        if (resultado.startsWith("Login realizado")) {

            mensagem.setStyle(
                "-fx-text-fill: #16803C;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;"
            );

            // Abre o menu principal após o login bem-sucedido
            acaoLoginSucesso.run();

        } else {

            mensagem.setStyle(
                "-fx-text-fill: #B42318;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;"
            );
        }
    }
}
