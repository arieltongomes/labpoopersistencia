package br.edu.uniateneu.biblioteca.controller;

import br.edu.uniateneu.biblioteca.model.Categoria;
import br.edu.uniateneu.biblioteca.model.Emprestimo;
import br.edu.uniateneu.biblioteca.model.Livro;
import br.edu.uniateneu.biblioteca.model.Usuario;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Controladora em memória para consulta de acervo, cadastro de livros e registro de empréstimos.
 */
public class BibliotecaController {

    public record ResultadoOperacao<T>(boolean sucesso, String mensagem, T dados) {}

    private final List<Livro> acervo = new ArrayList<>();
    private final List<Emprestimo> emprestimos = new ArrayList<>();

    public BibliotecaController() {
        this(livrosIniciais());
    }

    public BibliotecaController(List<Livro> livrosIniciais) {
        Objects.requireNonNull(livrosIniciais, "Lista inicial de livros não pode ser nula.");
        this.acervo.addAll(livrosIniciais);
    }

    private static List<Livro> livrosIniciais() {
        Livro l1 = new Livro("Engenharia de Software Moderna", LocalDate.now().minusMonths(4), true,
                "Marco Tulio Valente", "978-65-00-00001-1", 420);
        l1.setCategoria(Categoria.TECNOLOGIA);

        Livro l2 = new Livro("Java Efetivo", LocalDate.now().minusMonths(8), true,
                "Joshua Bloch", "978-85-508-0462-0", 412);
        l2.setCategoria(Categoria.TECNOLOGIA);

        Livro l3 = new Livro("Pedagogia da Autonomia", LocalDate.now().minusYears(1), true,
                "Paulo Freire", "978-85-7753-163-9", 144);
        l3.setCategoria(Categoria.EDUCACAO);

        return List.of(l1, l2, l3);
    }

    public List<Livro> listarAcervo() {
        return Collections.unmodifiableList(acervo);
    }

    public List<Livro> listarLivrosDisponiveis() {
        return acervo.stream()
                .filter(l -> Boolean.TRUE.equals(l.getDisponivel()))
                .toList();
    }

    public List<Emprestimo> listarEmprestimos() {
        return Collections.unmodifiableList(emprestimos);
    }

    public List<Livro> filtrarAcervo(String termo) {
        if (termo == null || termo.isBlank()) {
            return listarAcervo();
        }
        String busca = termo.trim().toLowerCase(Locale.ROOT);
        return acervo.stream()
                .filter(l -> contem(l.getTitulo(), busca)
                        || contem(l.getAutor(), busca)
                        || contem(l.getIsbn(), busca)
                        || (l.getCategoria() != null && contem(l.getCategoria().getDescricao(), busca)))
                .toList();
    }

    public ResultadoOperacao<Livro> cadastrarLivro(
            String titulo,
            String autor,
            String isbn,
            String paginasTexto,
            Categoria categoria
    ) {
        if (titulo == null || titulo.isBlank()
                || autor == null || autor.isBlank()
                || isbn == null || isbn.isBlank()
                || categoria == null) {
            return new ResultadoOperacao<>(false, "Preencha título, autor, ISBN e categoria.", null);
        }

        int numeroPaginas;
        try {
            numeroPaginas = Integer.parseInt(paginasTexto == null ? "" : paginasTexto.trim());
            if (numeroPaginas <= 0) {
                return new ResultadoOperacao<>(false, "Informe um número de páginas maior que zero.", null);
            }
        } catch (NumberFormatException e) {
            return new ResultadoOperacao<>(false, "Número de páginas inválido.", null);
        }

        String isbnLimpo = isbn.trim();
        boolean isbnDuplicado = acervo.stream()
                .anyMatch(l -> l.getIsbn() != null && l.getIsbn().equalsIgnoreCase(isbnLimpo));
        if (isbnDuplicado) {
            return new ResultadoOperacao<>(false, "Já existe um livro cadastrado com este ISBN.", null);
        }

        Livro livro = new Livro(titulo.trim(), LocalDate.now(), true, autor.trim(), isbnLimpo, numeroPaginas);
        livro.setCategoria(categoria);
        acervo.add(livro);
        return new ResultadoOperacao<>(true, "Livro cadastrado com sucesso: " + livro.getTitulo(), livro);
    }

    public ResultadoOperacao<Emprestimo> registrarEmprestimo(
            Usuario usuario,
            Livro livro,
            LocalDate dataPrevistaDevolucao
    ) {
        if (usuario == null || livro == null) {
            return new ResultadoOperacao<>(false, "Selecione um usuário e um livro disponível.", null);
        }
        if (!Boolean.TRUE.equals(livro.getDisponivel())) {
            return new ResultadoOperacao<>(false, "O livro selecionado já está emprestado.", null);
        }
        LocalDate hoje = LocalDate.now();
        if (dataPrevistaDevolucao == null || dataPrevistaDevolucao.isBefore(hoje)) {
            return new ResultadoOperacao<>(false, "A data prevista de devolução não pode ser anterior a hoje.", null);
        }

        Emprestimo emprestimo = new Emprestimo(hoje, dataPrevistaDevolucao, usuario, livro);
        livro.setDisponivel(false);
        usuario.getEmprestimos().add(emprestimo);
        emprestimos.add(emprestimo);
        return new ResultadoOperacao<>(true, "Empréstimo registrado para " + livro.getTitulo() + ".", emprestimo);
    }

    public ResultadoOperacao<Emprestimo> registrarDevolucao(Emprestimo emprestimo) {
        if (emprestimo == null) {
            return new ResultadoOperacao<>(false, "Selecione um empréstimo para registrar devolução.", null);
        }
        if (emprestimo.getDataDevolucaoReal() != null) {
            return new ResultadoOperacao<>(false, "Este empréstimo já foi devolvido.", null);
        }

        emprestimo.setDataDevolucaoReal(LocalDate.now());
        if (emprestimo.getItem() != null) {
            emprestimo.getItem().setDisponivel(true);
        }
        return new ResultadoOperacao<>(true, "Devolução registrada com sucesso.", emprestimo);
    }

    private static boolean contem(String valor, String busca) {
        return valor != null && valor.toLowerCase(Locale.ROOT).contains(busca);
    }
}
