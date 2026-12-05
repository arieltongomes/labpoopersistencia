package br.edu.uniateneu.biblioteca.controller;

import java.time.LocalDate;

import br.edu.uniateneu.biblioteca.model.Categoria;
import br.edu.uniateneu.biblioteca.model.Livro;
import br.edu.uniateneu.biblioteca.repository.RepositorioMemoria;

public class LivroController {
    private final RepositorioMemoria repositorio = RepositorioMemoria.getInstancia();

    public Livro cadastrar(String titulo, String autor, String isbn, String paginasTexto,
                           Categoria categoria, LocalDate dataAquisicao) {
        if (titulo.isBlank() || autor.isBlank() || isbn.isBlank() || paginasTexto.isBlank()) {
            throw new IllegalArgumentException("Preencha todos os campos.");
        }
        if (categoria == null) {
            throw new IllegalArgumentException("Selecione o gênero do livro.");
        }
        if (dataAquisicao == null) {
            throw new IllegalArgumentException("Informe a data de aquisição.");
        }
        if (dataAquisicao.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("A data de aquisição não pode estar no futuro.");
        }

        int paginas;
        try {
            paginas = Integer.parseInt(paginasTexto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Número de páginas deve ser um número inteiro.");
        }
        if (paginas <= 0) {
            throw new IllegalArgumentException("Número de páginas deve ser maior que zero.");
        }
        if (repositorio.existeIsbn(isbn.trim())) {
            throw new IllegalArgumentException("Já existe um livro cadastrado com este ISBN.");
        }

        Livro livro = new Livro(titulo.trim(), dataAquisicao, true, autor.trim(), isbn.trim(), paginas);
        livro.setCategoria(categoria);
        repositorio.salvarLivro(livro);
        return livro;
    }
}
