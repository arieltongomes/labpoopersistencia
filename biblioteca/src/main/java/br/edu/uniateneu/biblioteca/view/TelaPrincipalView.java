package br.edu.uniateneu.biblioteca.view;

import br.edu.uniateneu.biblioteca.controller.BibliotecaController;
import br.edu.uniateneu.biblioteca.model.Usuario;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

/** Menu em abas exibido depois do login. */
public class TelaPrincipalView {

    private final Usuario usuario;

    public TelaPrincipalView(Usuario usuario) {
        this.usuario = usuario;
    }

    public TabPane criarLayout() {
        BibliotecaController controller = new BibliotecaController();
        TelaAcervoView acervo = new TelaAcervoView(controller);
        TelaEmprestimoView emprestimo = new TelaEmprestimoView(controller, usuario);

        Tab abaCadastro = new Tab("Cadastro de Livros", new TelaCadastroLivroView(controller).criarLayout());
        Tab abaAcervo = new Tab("Consulta de Acervo", acervo.criarLayout());
        Tab abaEmprestimo = new Tab("Empréstimos", emprestimo.criarLayout());

        abaAcervo.setOnSelectionChanged(e -> acervo.atualizar());
        abaEmprestimo.setOnSelectionChanged(e -> emprestimo.atualizar());

        TabPane abas = new TabPane(abaCadastro, abaAcervo, abaEmprestimo);
        abas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        return abas;
    }
}
