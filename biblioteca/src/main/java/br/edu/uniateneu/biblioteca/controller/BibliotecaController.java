package br.edu.uniateneu.biblioteca.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import br.edu.uniateneu.biblioteca.model.Categoria;
import br.edu.uniateneu.biblioteca.model.Emprestimo;
import br.edu.uniateneu.biblioteca.model.Livro;
import br.edu.uniateneu.biblioteca.model.Usuario;

/** Regras das telas. Os dados ficam em memoria e somem ao fechar o programa. */
public class BibliotecaController {

    private final List<Livro> livros = new ArrayList<>();
    private final List<Emprestimo> emprestimos = new ArrayList<>();

    public BibliotecaController() {
        cadastrarLivro("Dom Casmurro", "Machado de Assis", "978-0000000001", "256", Categoria.ROMANCE);
        cadastrarLivro("Código Limpo", "Robert C. Martin", "978-0000000002", "425", Categoria.TECNOLOGIA);
    }

    public Livro cadastrarLivro(String titulo, String autor, String isbn, String paginas, Categoria categoria) {
        if (titulo.isBlank() || autor.isBlank() || isbn.isBlank() || categoria == null) {
            throw new IllegalArgumentException("Preencha título, autor, ISBN e categoria.");
        }
        if (titulo.trim().length() > 150 || autor.trim().length() > 120 || isbn.trim().length() > 20) {
            throw new IllegalArgumentException("Título, autor ou ISBN longo demais.");
        }
        if (livros.stream().anyMatch(l -> l.getIsbn().equalsIgnoreCase(isbn.trim()))) {
            throw new IllegalArgumentException("Já existe um livro com esse ISBN.");
        }
        Integer numeroPaginas = null;
        if (!paginas.isBlank()) {
            if (!paginas.trim().matches("[1-9][0-9]{0,5}")) {
                throw new IllegalArgumentException("Páginas deve ser um número maior que zero.");
            }
            numeroPaginas = Integer.valueOf(paginas.trim());
        }
        Livro livro = new Livro(titulo.trim(), LocalDate.now(), true, autor.trim(), isbn.trim(), numeroPaginas);
        livro.setCategoria(categoria);
        livros.add(livro);
        return livro;
    }

    public Emprestimo emprestar(Usuario usuario, Livro livro, LocalDate devolucao) {
        if (livro == null || devolucao == null) {
            throw new IllegalArgumentException("Escolha o livro e a data de devolução.");
        }
        if (!livro.getDisponivel()) {
            throw new IllegalArgumentException("Esse livro já está emprestado.");
        }
        if (devolucao.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("A devolução não pode ser antes de hoje.");
        }
        Emprestimo emprestimo = new Emprestimo(LocalDate.now(), devolucao, usuario, livro);
        livro.setDisponivel(false);
        emprestimos.add(emprestimo);
        return emprestimo;
    }

    public List<Livro> getLivros() {
        return List.copyOf(livros);
    }

    public List<Livro> getLivrosDisponiveis() {
        return livros.stream().filter(Livro::getDisponivel).toList();
    }

    public List<Emprestimo> getEmprestimos() {
        return List.copyOf(emprestimos);
    }

    public List<Livro> filtrar(String texto) {
        String busca = texto.trim().toLowerCase();
        return livros.stream()
                .filter(l -> l.getTitulo().toLowerCase().contains(busca)
                        || l.getAutor().toLowerCase().contains(busca))
                .toList();
    }
}
