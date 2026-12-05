package br.edu.uniateneu.biblioteca.view;

import br.edu.uniateneu.biblioteca.model.Usuario;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Navegador {
    private final Stage stage;
    private Usuario usuarioLogado;

    public Navegador(Stage stage) {
        this.stage = stage;
    }

    public Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public void irParaLogin() {
        usuarioLogado = null;
        mostrar(new TelaLoginView(this).criarLayout(), 400, 300,
                "Sistema de Biblioteca - Login", false);
    }

    public void irParaMenu(Usuario usuario) {
        usuarioLogado = usuario;
        irParaMenu();
    }

    public void irParaMenu() {
        mostrar(new TelaMenuView(this).criarLayout(), 420, 380,
                "Sistema de Biblioteca - Menu", false);
    }

    public void irParaCadastroLivros() {
        mostrar(new TelaCadastroLivroView(this).criarLayout(), 480, 460,
                "Sistema de Biblioteca - Cadastro de Livros", false);
    }

    public void irParaConsultaAcervo() {
        mostrar(new TelaConsultaAcervoView(this).criarLayout(), 820, 500,
                "Sistema de Biblioteca - Consulta de Acervo", true);
    }

    public void irParaEmprestimos() {
        mostrar(new TelaEmprestimoView(this).criarLayout(), 900, 560,
                "Sistema de Biblioteca - Registro de Empréstimos", true);
    }

    private void mostrar(Parent raiz, double largura, double altura, String titulo, boolean redimensionavel) {
        stage.setTitle(titulo);
        stage.setScene(new Scene(raiz, largura, altura));
        stage.setResizable(redimensionavel);
        stage.sizeToScene();
        stage.centerOnScreen();
        stage.show();
    }
}
