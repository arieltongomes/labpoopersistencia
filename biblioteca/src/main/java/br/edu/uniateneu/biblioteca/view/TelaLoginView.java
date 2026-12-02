package br.edu.uniateneu.biblioteca.view;

import java.util.function.Consumer;

import br.edu.uniateneu.biblioteca.controller.LoginController;
import br.edu.uniateneu.biblioteca.model.Usuario;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * View JavaFX responsável pela tela de autenticação.
 * Valida e-mail e senha contra as instâncias em memória de {@link Usuario}.
 */
public class TelaLoginView extends StackPane {

    private final LoginController loginController;
    private final Consumer<Usuario> onLoginSucesso;

    private final TextField campoEmail = new TextField();
    private final PasswordField campoSenha = new PasswordField();
    private final Label lblMensagem = new Label();
    private final Button btnEntrar = new Button("Entrar");

    public TelaLoginView(LoginController loginController, Consumer<Usuario> onLoginSucesso) {
        this.loginController = loginController;
        this.onLoginSucesso = onLoginSucesso;

        getStyleClass().add("login-root");
        montarLayout();
    }

    private void montarLayout() {
        VBox card = new VBox(16);
        card.getStyleClass().add("login-card");
        card.setMaxWidth(440);
        card.setMinHeight(Region.USE_PREF_SIZE);
        card.setMaxHeight(Region.USE_PREF_SIZE);

        Label lblBadge = new Label("UNIATENEU • BIBLIOTECA");
        lblBadge.getStyleClass().add("login-badge");

        Label lblTitulo = new Label("Acesso ao Sistema");
        lblTitulo.getStyleClass().add("login-title");

        Label lblSubtitulo = new Label("Informe suas credenciais para gerenciar o acervo e empréstimos.");
        lblSubtitulo.getStyleClass().add("login-subtitle");
        lblSubtitulo.setWrapText(true);
        lblSubtitulo.setMinHeight(Region.USE_PREF_SIZE);

        VBox cabecalho = new VBox(6, lblBadge, lblTitulo, lblSubtitulo);
        cabecalho.setMinHeight(Region.USE_PREF_SIZE);

        Label lblEmail = new Label("E-mail");
        lblEmail.getStyleClass().add("field-label");
        campoEmail.setPromptText("ex: admin@uniateneu.edu.br");
        VBox boxEmail = new VBox(6, lblEmail, campoEmail);

        Label lblSenha = new Label("Senha");
        lblSenha.getStyleClass().add("field-label");
        campoSenha.setPromptText("Digite sua senha");
        VBox boxSenha = new VBox(6, lblSenha, campoSenha);

        lblMensagem.setWrapText(true);
        lblMensagem.setMaxWidth(Double.MAX_VALUE);
        lblMensagem.setMinHeight(Region.USE_PREF_SIZE);
        ocultarMensagem();

        btnEntrar.getStyleClass().add("btn-primary");
        btnEntrar.setMaxWidth(Double.MAX_VALUE);
        btnEntrar.setPrefHeight(40);
        btnEntrar.setDefaultButton(true);
        btnEntrar.setOnAction(event -> realizarLogin());

        VBox boxCredenciais = criarQuadroCredenciaisDemo();

        card.getChildren().addAll(cabecalho, boxEmail, boxSenha, lblMensagem, btnEntrar, boxCredenciais);

        getChildren().add(card);
        StackPane.setAlignment(card, Pos.CENTER);

        Platform.runLater(campoEmail::requestFocus);
    }

    private VBox criarQuadroCredenciaisDemo() {
        Label lblInfoTitulo = new Label("Usuários disponíveis em memória (senha padrão: 123456):");
        lblInfoTitulo.getStyleClass().add("credenciais-title");
        lblInfoTitulo.setWrapText(true);
        lblInfoTitulo.setMinHeight(Region.USE_PREF_SIZE);

        StringBuilder lista = new StringBuilder();
        for (Usuario u : loginController.getUsuarios()) {
            if (!lista.isEmpty()) {
                lista.append("\n");
            }
            String perfil = u.getPerfil() != null ? u.getPerfil().getDescricao() : "Usuário";
            String status = Boolean.TRUE.equals(u.getAtivo()) ? "Ativo" : "Inativo";
            lista.append("• ")
                    .append(u.getEmail())
                    .append(" — ")
                    .append(perfil)
                    .append(" (")
                    .append(status)
                    .append(")");
        }

        Label lblLista = new Label(lista.toString());
        lblLista.getStyleClass().add("credenciais-text");
        lblLista.setWrapText(true);
        lblLista.setMinHeight(Region.USE_PREF_SIZE);

        VBox box = new VBox(4, lblInfoTitulo, lblLista);
        box.getStyleClass().add("credenciais-box");
        box.setMinHeight(Region.USE_PREF_SIZE);
        return box;
    }

    private void realizarLogin() {
        ocultarMensagem();

        LoginController.ResultadoLogin resultado = loginController.autenticar(
                campoEmail.getText(),
                campoSenha.getText()
        );

        if (!resultado.sucesso()) {
            exibirErro(resultado.mensagem());
            campoSenha.clear();
            if (campoEmail.getText() == null || campoEmail.getText().isBlank()) {
                campoEmail.requestFocus();
            } else {
                campoSenha.requestFocus();
            }
            return;
        }

        if (onLoginSucesso != null) {
            onLoginSucesso.accept(resultado.usuario());
        }
    }

    private void exibirErro(String mensagem) {
        lblMensagem.setText(mensagem);
        lblMensagem.getStyleClass().removeAll("feedback-error", "feedback-success");
        lblMensagem.getStyleClass().add("feedback-error");
        lblMensagem.setManaged(true);
        lblMensagem.setVisible(true);
    }

    private void ocultarMensagem() {
        lblMensagem.setText("");
        lblMensagem.setManaged(false);
        lblMensagem.setVisible(false);
    }
}

