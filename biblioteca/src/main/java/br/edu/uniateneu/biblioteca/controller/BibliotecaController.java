package br.edu.uniateneu.biblioteca.controller;

import br.edu.uniateneu.biblioteca.model.Categoria;
import br.edu.uniateneu.biblioteca.model.Emprestimo;
import br.edu.uniateneu.biblioteca.model.Livro;
import br.edu.uniateneu.biblioteca.model.PerfilUsuario;
import br.edu.uniateneu.biblioteca.model.Usuario;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Controlador central da camada de apresentação JavaFX (MVC).
 * Gerencia o fluxo de dados em memória entre as views e as entidades do pacote model.
 */
public class BibliotecaController {

    private static final BigDecimal MULTA_DIARIA = new BigDecimal("2.00");

    private final ObservableList<Usuario> usuarios = FXCollections.observableArrayList();
    private final ObservableList<Livro> livros = FXCollections.observableArrayList();
    private final ObservableList<Emprestimo> emprestimos = FXCollections.observableArrayList();

    private final AtomicLong proximoIdUsuario = new AtomicLong(1);
    private final AtomicLong proximoIdLivro = new AtomicLong(1);
    private final AtomicLong proximoIdEmprestimo = new AtomicLong(1);

    private Usuario usuarioLogado;

    public BibliotecaController() {
        carregarDadosIniciais();
    }

    private void carregarDadosIniciais() {
        Usuario admin = new Usuario(
                "Administrador",
                "000.000.000-00",
                "admin@uniateneu.edu.br",
                "1234",
                PerfilUsuario.FUNCIONARIO
        );
        admin.setId(proximoIdUsuario.getAndIncrement());

        Usuario professor = new Usuario(
                "Prof. Arielton Gomes",
                "111.111.111-11",
                "arielton@uniateneu.edu.br",
                "1234",
                PerfilUsuario.PROFESSOR
        );
        professor.setId(proximoIdUsuario.getAndIncrement());

        Usuario aluno = new Usuario(
                "Vinícius Amaral Sousa",
                "222.222.222-22",
                "vinicius@uniateneu.edu.br",
                "1234",
                PerfilUsuario.ALUNO
        );
        aluno.setId(proximoIdUsuario.getAndIncrement());

        Usuario inativo = new Usuario(
                "Usuário Inativo",
                "333.333.333-33",
                "inativo@uniateneu.edu.br",
                "1234",
                PerfilUsuario.ALUNO
        );
        inativo.setId(proximoIdUsuario.getAndIncrement());
        inativo.setAtivo(false);

        usuarios.addAll(admin, professor, aluno, inativo);

        adicionarLivroInicial("Engenharia de Software Moderna", "Marco Tulio Valente", "978-65-00-01950-6", 395, Categoria.TECNOLOGIA, LocalDate.of(2024, 3, 10));
        adicionarLivroInicial("Código Limpo", "Robert C. Martin", "978-85-7608-267-5", 425, Categoria.TECNOLOGIA, LocalDate.of(2023, 8, 15));
        adicionarLivroInicial("Dom Casmurro", "Machado de Assis", "978-85-359-0277-8", 256, Categoria.FICCAO, LocalDate.of(2022, 5, 20));
        adicionarLivroInicial("Sapiens: Uma Breve História da Humanidade", "Yuval Noah Harari", "978-85-254-3218-6", 464, Categoria.HISTORIA, LocalDate.of(2023, 1, 12));
        adicionarLivroInicial("O Pequeno Príncipe", "Antoine de Saint-Exupéry", "978-85-220-0523-9", 96, Categoria.INFANTOJUVENIL, LocalDate.of(2021, 11, 5));
    }

    private void adicionarLivroInicial(String titulo, String autor, String isbn, int paginas, Categoria categoria, LocalDate dataAquisicao) {
        Livro livro = new Livro(titulo, dataAquisicao, true, autor, isbn, paginas);
        livro.setId(proximoIdLivro.getAndIncrement());
        livro.setCategoria(categoria);
        livros.add(livro);
    }

    public Optional<Usuario> autenticar(String email, String senha) {
        if (email == null || email.isBlank() || senha == null || senha.isBlank()) {
            return Optional.empty();
        }

        Optional<Usuario> encontrado = usuarios.stream()
                .filter(u -> u.getEmail() != null && u.getEmail().equalsIgnoreCase(email.trim()))
                .filter(u -> u.getSenha() != null && u.getSenha().equals(senha))
                .filter(u -> Boolean.TRUE.equals(u.getAtivo()))
                .findFirst();

        encontrado.ifPresent(u -> this.usuarioLogado = u);
        return encontrado;
    }

    public void logout() {
        this.usuarioLogado = null;
    }

    public Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public ObservableList<Usuario> getUsuarios() {
        return usuarios;
    }

    public ObservableList<Usuario> getUsuariosAtivos() {
        ObservableList<Usuario> ativos = FXCollections.observableArrayList();
        for (Usuario u : usuarios) {
            if (Boolean.TRUE.equals(u.getAtivo())) {
                ativos.add(u);
            }
        }
        return ativos;
    }

    public ObservableList<Livro> getLivros() {
        return livros;
    }

    public ObservableList<Livro> getLivrosDisponiveis() {
        ObservableList<Livro> disponiveis = FXCollections.observableArrayList();
        for (Livro livro : livros) {
            if (Boolean.TRUE.equals(livro.getDisponivel())) {
                disponiveis.add(livro);
            }
        }
        return disponiveis;
    }

    public ObservableList<Emprestimo> getEmprestimos() {
        return emprestimos;
    }

    public Livro cadastrarLivro(String titulo, String autor, String isbn, Integer numeroPaginas,
                                Categoria categoria, LocalDate dataAquisicao) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("O título do livro é obrigatório.");
        }
        if (autor == null || autor.isBlank()) {
            throw new IllegalArgumentException("O autor do livro é obrigatório.");
        }
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("O ISBN do livro é obrigatório.");
        }
        if (categoria == null) {
            throw new IllegalArgumentException("Selecione o gênero/categoria do livro.");
        }
        if (numeroPaginas != null && numeroPaginas <= 0) {
            throw new IllegalArgumentException("O número de páginas deve ser maior que zero.");
        }

        String isbnLimpo = isbn.trim();
        boolean isbnDuplicado = livros.stream()
                .anyMatch(l -> l.getIsbn() != null && l.getIsbn().equalsIgnoreCase(isbnLimpo));
        if (isbnDuplicado) {
            throw new IllegalArgumentException("Já existe um livro cadastrado com o ISBN informado.");
        }

        LocalDate data = (dataAquisicao != null) ? dataAquisicao : LocalDate.now();
        Livro novoLivro = new Livro(titulo.trim(), data, true, autor.trim(), isbnLimpo, numeroPaginas);
        novoLivro.setId(proximoIdLivro.getAndIncrement());
        novoLivro.setCategoria(categoria);

        livros.add(novoLivro);
        return novoLivro;
    }

    public Emprestimo registrarEmprestimo(Usuario usuario, Livro livro,
                                          LocalDate dataEmprestimo, LocalDate dataPrevistaDevolucao) {
        if (usuario == null) {
            throw new IllegalArgumentException("Selecione um usuário para o empréstimo.");
        }
        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            throw new IllegalArgumentException("Não é possível registrar empréstimo para um usuário inativo.");
        }
        if (livro == null) {
            throw new IllegalArgumentException("Selecione um livro disponível do acervo.");
        }
        if (!Boolean.TRUE.equals(livro.getDisponivel())) {
            throw new IllegalArgumentException("O livro selecionado já está emprestado.");
        }
        if (dataEmprestimo == null || dataPrevistaDevolucao == null) {
            throw new IllegalArgumentException("Informe as datas de empréstimo e devolução prevista.");
        }
        if (dataPrevistaDevolucao.isBefore(dataEmprestimo)) {
            throw new IllegalArgumentException("A data prevista de devolução não pode ser anterior à data do empréstimo.");
        }

        Emprestimo emprestimo = new Emprestimo(dataEmprestimo, dataPrevistaDevolucao, usuario, livro);
        emprestimo.setId(proximoIdEmprestimo.getAndIncrement());

        livro.setDisponivel(false);
        usuario.getEmprestimos().add(emprestimo);
        emprestimos.add(emprestimo);

        return emprestimo;
    }

    public void registrarDevolucao(Emprestimo emprestimo) {
        if (emprestimo == null) {
            throw new IllegalArgumentException("Selecione um empréstimo para registrar a devolução.");
        }
        if (emprestimo.getDataDevolucaoReal() != null) {
            throw new IllegalArgumentException("Este empréstimo já foi devolvido.");
        }

        LocalDate hoje = LocalDate.now();
        emprestimo.setDataDevolucaoReal(hoje);

        if (hoje.isAfter(emprestimo.getDataPrevistaDevolucao())) {
            long diasAtraso = ChronoUnit.DAYS.between(emprestimo.getDataPrevistaDevolucao(), hoje);
            emprestimo.setValorMulta(MULTA_DIARIA.multiply(BigDecimal.valueOf(diasAtraso)));
        }

        if (emprestimo.getItem() != null) {
            emprestimo.getItem().setDisponivel(true);
        }
    }
}
