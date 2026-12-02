package br.edu.uniateneu.biblioteca.view;

import br.edu.uniateneu.biblioteca.controller.BibliotecaController;
import br.edu.uniateneu.biblioteca.model.Usuario;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Painel principal do Sistema de Biblioteca integrando as telas de Acervo, Cadastro e Empréstimos.
 */
public class TelaPrincipalView {

    private final BibliotecaController controller;
    private final Runnable onLogout;

    public TelaPrincipalView(BibliotecaController controller, Runnable onLogout) {
        this.controller = controller;
        this.onLogout = onLogout;
    }

    public BorderPane criarLayout() {
        BorderPane root = new BorderPane();

        // Cabeçalho com informações do usuário autenticado
        Label lblSistema = new Label("Sistema de Biblioteca — UniAteneu");
        lblSistema.setFont(Font.font("System", FontWeight.BOLD, 15));
        lblSistema.setTextFill(Color.WHITE);

        Usuario usuario = controller.getUsuarioLogado();
        String textoUsuario = (usuario != null)
                ? "Usuário: " + usuario.getNome() + " (" + usuario.getPerfil().getDescricao() + ")"
                : "";
        Label lblUsuario = new Label(textoUsuario);
        lblUsuario.setTextFill(Color.LIGHTGRAY);

        Region espacador = new Region();
        HBox.setHgrow(espacador, Priority.ALWAYS);

        Button btnSair = new Button("Sair");
        btnSair.setOnAction(e -> {
            controller.logout();
            if (onLogout != null) {
                onLogout.run();
            }
        });

        HBox header = new HBox(15, lblSistema, espacador, lblUsuario, btnSair);
        header.setPadding(new Insets(12, 20, 12, 20));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #1e293b;");
        root.setTop(header);

        // Telas dos módulos do sistema
        TelaConsultaAcervoView telaConsulta = new TelaConsultaAcervoView(controller);
        TelaEmprestimoView telaEmprestimo = new TelaEmprestimoView(controller, telaConsulta::atualizarTabela);
        TelaCadastroLivroView telaCadastro = new TelaCadastroLivroView(controller, () -> {
            telaConsulta.atualizarTabela();
            telaEmprestimo.atualizarDados();
        });

        Tab tabConsulta = new Tab("Consulta de Acervo", telaConsulta.criarLayout());
        tabConsulta.setClosable(false);

        Tab tabCadastro = new Tab("Cadastro de Livros", telaCadastro.criarLayout());
        tabCadastro.setClosable(false);

        Tab tabEmprestimo = new Tab("Registro de Empréstimos", telaEmprestimo.criarLayout());
        tabEmprestimo.setClosable(false);

        TabPane tabPane = new TabPane(tabConsulta, tabCadastro, tabEmprestimo);
        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, anterior, atual) -> {
            if (atual == tabConsulta) {
                telaConsulta.atualizarTabela();
            } else if (atual == tabEmprestimo) {
                telaEmprestimo.atualizarDados();
            }
        });

        root.setCenter(tabPane);
        return root;
    }
}
