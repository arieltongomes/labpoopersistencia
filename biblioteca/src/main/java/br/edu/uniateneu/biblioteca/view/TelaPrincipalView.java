package br.edu.uniateneu.biblioteca.view;

import br.edu.uniateneu.biblioteca.controller.AuthController;
import br.edu.uniateneu.biblioteca.controller.EmprestimoController;
import br.edu.uniateneu.biblioteca.controller.LivroController;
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

/**
 * Painel principal com abas para consulta de acervo, cadastro de livros e registro de empréstimos.
 */
public class TelaPrincipalView extends BorderPane {

    public TelaPrincipalView(
            Usuario usuarioLogado,
            AuthController authController,
            LivroController livroController,
            EmprestimoController emprestimoController,
            Runnable onLogout
    ) {
        Label lblUsuario = new Label(
                "Usuário: " + usuarioLogado.getNome() + " (" + usuarioLogado.getPerfil().getDescricao() + ")"
        );
        lblUsuario.setStyle("-fx-font-weight: bold;");

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);

        Button btnSair = new Button("Sair");
        btnSair.setOnAction(event -> {
            authController.sair();
            if (onLogout != null) {
                onLogout.run();
            }
        });

        HBox barraSuperior = new HBox(10, lblUsuario, espaco, btnSair);
        barraSuperior.setPadding(new Insets(10, 16, 10, 16));
        barraSuperior.setAlignment(Pos.CENTER_LEFT);
        barraSuperior.setStyle("-fx-background-color: #f4f4f4; -fx-border-color: #dcdcdc; -fx-border-width: 0 0 1 0;");

        TabPane abas = new TabPane();
        abas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab tabConsulta = new Tab("Consulta de Acervo", new ConsultaAcervoView(livroController));
        Tab tabCadastro = new Tab("Cadastro de Livros", new CadastroLivroView(livroController));
        Tab tabEmprestimo = new Tab(
                "Registro de Empréstimos",
                new RegistroEmprestimoView(authController, livroController, emprestimoController)
        );

        abas.getTabs().addAll(tabConsulta, tabCadastro, tabEmprestimo);

        setTop(barraSuperior);
        setCenter(abas);
    }
}
