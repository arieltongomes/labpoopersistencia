package br.edu.uniateneu.biblioteca.repository;

import java.time.LocalDate;
import java.util.Optional;

import br.edu.uniateneu.biblioteca.model.Categoria;
import br.edu.uniateneu.biblioteca.model.Emprestimo;
import br.edu.uniateneu.biblioteca.model.Livro;
import br.edu.uniateneu.biblioteca.model.PerfilUsuario;
import br.edu.uniateneu.biblioteca.model.Usuario;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class RepositorioMemoria {
    private static final RepositorioMemoria INSTANCIA = new RepositorioMemoria();

    private final ObservableList<Livro> livros = FXCollections.observableArrayList();
    private final ObservableList<Usuario> usuarios = FXCollections.observableArrayList();
    private final ObservableList<Emprestimo> emprestimos = FXCollections.observableArrayList();

    private long sequenciaItem = 1;
    private long sequenciaUsuario = 1;
    private long sequenciaEmprestimo = 1;

    private RepositorioMemoria() {
        carregarDadosIniciais();
    }

    public static RepositorioMemoria getInstancia() {
        return INSTANCIA;
    }

    public ObservableList<Livro> getLivros() {
        return livros;
    }

    public void salvarLivro(Livro livro) {
        if (livro.getId() == null) {
            livro.setId(sequenciaItem++);
            livros.add(livro);
        } else {
            atualizarLivro(livro);
        }
    }

    public void atualizarLivro(Livro livro) {
        int indice = livros.indexOf(livro);
        if (indice >= 0) {
            livros.set(indice, livro);
        }
    }

    public boolean existeIsbn(String isbn) {
        return livros.stream().anyMatch(l -> l.getIsbn() != null && l.getIsbn().equalsIgnoreCase(isbn));
    }

    public ObservableList<Usuario> getUsuarios() {
        return usuarios;
    }

    public void salvarUsuario(Usuario usuario) {
        if (usuario.getId() == null) {
            usuario.setId(sequenciaUsuario++);
        }
        usuarios.add(usuario);
    }

    public Optional<Usuario> buscarUsuarioPorEmail(String email) {
        return usuarios.stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email.trim()))
                .findFirst();
    }

    public ObservableList<Emprestimo> getEmprestimos() {
        return emprestimos;
    }

    public void salvarEmprestimo(Emprestimo emprestimo) {
        if (emprestimo.getId() == null) {
            emprestimo.setId(sequenciaEmprestimo++);
        }
        emprestimos.add(emprestimo);
        emprestimo.getUsuario().getEmprestimos().add(emprestimo);
    }

    public void atualizarEmprestimo(Emprestimo emprestimo) {
        int indice = emprestimos.indexOf(emprestimo);
        if (indice >= 0) {
            emprestimos.set(indice, emprestimo);
        }
    }

    private void carregarDadosIniciais() {
        salvarUsuario(new Usuario("Administrador", "000.000.000-00",
                "admin@uniateneu.edu.br", "1234", PerfilUsuario.FUNCIONARIO));
        salvarUsuario(new Usuario("Maria Souza", "111.111.111-11",
                "maria@uniateneu.edu.br", "1234", PerfilUsuario.ALUNO));
        salvarUsuario(new Usuario("João Lima", "222.222.222-22",
                "joao@uniateneu.edu.br", "1234", PerfilUsuario.PROFESSOR));
        Usuario inativo = new Usuario("Carlos Pereira", "333.333.333-33",
                "carlos@uniateneu.edu.br", "1234", PerfilUsuario.ALUNO);
        inativo.setAtivo(false);
        salvarUsuario(inativo);

        salvarLivro(criarLivro("Dom Casmurro", "Machado de Assis", "978-85-0001-001-1", 256, Categoria.ROMANCE));
        salvarLivro(criarLivro("Código Limpo", "Robert C. Martin", "978-85-0001-002-2", 425, Categoria.TECNOLOGIA));
        salvarLivro(criarLivro("O Pequeno Príncipe", "Antoine de Saint-Exupéry", "978-85-0001-003-3", 96, Categoria.INFANTOJUVENIL));
        salvarLivro(criarLivro("Sapiens", "Yuval Noah Harari", "978-85-0001-004-4", 464, Categoria.HISTORIA));
        salvarLivro(criarLivro("Use a Cabeça! Java", "Kathy Sierra", "978-85-0001-005-5", 720, Categoria.EDUCACAO));
    }

    private Livro criarLivro(String titulo, String autor, String isbn, int paginas, Categoria categoria) {
        Livro livro = new Livro(titulo, LocalDate.now().minusMonths(6), true, autor, isbn, paginas);
        livro.setCategoria(categoria);
        return livro;
    }
}
