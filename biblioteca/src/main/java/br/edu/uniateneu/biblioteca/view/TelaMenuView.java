package br.edu.uniateneu.biblioteca.view;

import br.edu.uniateneu.biblioteca.model.Usuario;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class TelaMenuView {
    private final Navegador navegador;

    public TelaMenuView(Navegador navegador) {
        this.navegador = navegador;
    }

    public VBox criarLayout() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(25));
        root.setAlignment(Pos.CENTER);

        Label lblTitulo = new Label("Menu Principal");
        lblTitulo.setFont(Font.font("System", FontWeight.BOLD, 18));

        Usuario usuario = navegador.getUsuarioLogado();
        Label lblUsuario = new Label("Bem-vindo(a), " + usuario.getNome()
                + " (" + usuario.getPerfil().getDescricao() + ")");

        Button btnCadastro = criarBotao("Cadastro de Livros");
        btnCadastro.setOnAction(e -> navegador.irParaCadastroLivros());

        Button btnConsulta = criarBotao("Consulta de Acervo");
        btnConsulta.setOnAction(e -> navegador.irParaConsultaAcervo());

        Button btnEmprestimos = criarBotao("Registro de Empréstimos");
        btnEmprestimos.setOnAction(e -> navegador.irParaEmprestimos());

        Button btnSair = criarBotao("Sair");
        btnSair.setOnAction(e -> navegador.irParaLogin());

        root.getChildren().addAll(lblTitulo, lblUsuario, new Separator(),
                btnCadastro, btnConsulta, btnEmprestimos, new Separator(), btnSair);
        return root;
    }

    private Button criarBotao(String texto) {
        Button botao = new Button(texto);
        botao.setPrefWidth(250);
        return botao;
    }
}
