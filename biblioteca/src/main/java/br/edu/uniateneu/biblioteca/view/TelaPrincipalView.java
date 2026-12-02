package br.edu.uniateneu.biblioteca.view;

import br.edu.uniateneu.biblioteca.controller.EmprestimoController;
import br.edu.uniateneu.biblioteca.controller.LivroController;
import br.edu.uniateneu.biblioteca.controller.LoginController;
import br.edu.uniateneu.biblioteca.model.Usuario;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * View principal exibida após o login bem-sucedido, organizando os módulos em abas:
 * Cadastro de Livros, Consulta de Acervo e Registro de Empréstimos.
 */
public class TelaPrincipalView extends BorderPane {

    private final Usuario usuarioLogado;
    private final LoginController loginController;
    private final Runnable onLogout;

    private final CadastroLivroView cadastroLivroView;
    private final ConsultaAcervoView consultaAcervoView;
    private final RegistroEmprestimoView registroEmprestimoView;

    public TelaPrincipalView(
            Usuario usuarioLogado,
            LoginController loginController,
            LivroController livroController,
            EmprestimoController emprestimoController,
            Runnable onLogout
    ) {
        this.usuarioLogado = usuarioLogado;
        this.loginController = loginController;
        this.onLogout = onLogout;

        livroController.setVerificadorEmprestimoAtivo(emprestimoController::possuiEmprestimoAtivo);

        this.consultaAcervoView = new ConsultaAcervoView(livroController);
        this.cadastroLivroView = new CadastroLivroView(livroController, this::sincronizarModulos);
        this.registroEmprestimoView = new RegistroEmprestimoView(
                usuarioLogado,
                loginController,
                livroController,
                emprestimoController,
                this::sincronizarModulos
        );

        setTop(criarCabecalho());
        setCenter(criarAbas());
    }

    private HBox criarCabecalho() {
        Label lblTitulo = new Label("Biblioteca UniAteneu");
        lblTitulo.getStyleClass().add("app-title");

        Label lblSubtitulo = new Label("Gestão de Acervo e Empréstimos");
        lblSubtitulo.getStyleClass().add("app-subtitle");

        VBox branding = new VBox(2, lblTitulo, lblSubtitulo);

        Region espacador = new Region();
        HBox.setHgrow(espacador, Priority.ALWAYS);

        String nome = usuarioLogado != null ? usuarioLogado.getNome() : "Usuário";
        String perfil = (usuarioLogado != null && usuarioLogado.getPerfil() != null)
                ? usuarioLogado.getPerfil().getDescricao()
                : "Sem perfil";
        String email = usuarioLogado != null ? usuarioLogado.getEmail() : "";

        Label lblNomeUsuario = new Label(nome);
        lblNomeUsuario.getStyleClass().add("user-name");

        Label lblMetaUsuario = new Label(perfil + " • " + email);
        lblMetaUsuario.getStyleClass().add("user-meta");

        VBox infoUsuario = new VBox(2, lblNomeUsuario, lblMetaUsuario);
        infoUsuario.setAlignment(Pos.CENTER_RIGHT);

        Button btnSair = new Button("Sair");
        btnSair.getStyleClass().add("btn-logout");
        btnSair.setOnAction(event -> {
            loginController.logout();
            if (onLogout != null) {
                onLogout.run();
            }
        });

        HBox header = new HBox(16, branding, espacador, infoUsuario, btnSair);
        header.getStyleClass().add("app-header");
        header.setAlignment(Pos.CENTER_LEFT);
        return header;
    }

    private TabPane criarAbas() {
        Tab tabCadastro = new Tab("Cadastro de Livros", cadastroLivroView);
        Tab tabConsulta = new Tab("Consulta de Acervo", consultaAcervoView);
        Tab tabEmprestimos = new Tab("Registro de Empréstimos", registroEmprestimoView);

        TabPane tabPane = new TabPane(tabCadastro, tabConsulta, tabEmprestimos);
        tabPane.getStyleClass().add("main-tabs");
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, anterior, atual) -> {
            if (atual == tabCadastro) {
                cadastroLivroView.atualizarResumo();
            } else if (atual == tabConsulta) {
                consultaAcervoView.atualizarDados();
            } else if (atual == tabEmprestimos) {
                registroEmprestimoView.atualizarDados();
            }
        });

        return tabPane;
    }

    private void sincronizarModulos() {
        cadastroLivroView.atualizarResumo();
        consultaAcervoView.atualizarDados();
        registroEmprestimoView.atualizarDados();
    }
}

