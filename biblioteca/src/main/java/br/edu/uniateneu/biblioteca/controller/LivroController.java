package br.edu.uniateneu.biblioteca.controller;

import br.edu.uniateneu.biblioteca.model.Categoria;
import br.edu.uniateneu.biblioteca.model.Livro;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;

import java.time.LocalDate;

/**
 * Controlador responsável pelo cadastro, consulta e disponibilidade de {@link Livro} em memória.
 */
public class LivroController {

    private final ObservableList<Livro> livros = FXCollections.observableArrayList();
    private long proximoId = 1L;

    public LivroController() {
        carregarAcervoInicial();
    }

    private void carregarAcervoInicial() {
        cadastrarLivro(
                "Clean Code",
                "Robert C. Martin",
                "978-0132350884",
                464,
                LocalDate.of(2024, 3, 15),
                Categoria.TECNOLOGIA
        );
        cadastrarLivro(
                "Dom Casmurro",
                "Machado de Assis",
                "978-8535910663",
                256,
                LocalDate.of(2023, 8, 10),
                Categoria.FICCAO
        );
        cadastrarLivro(
                "Sapiens: Uma Breve História da Humanidade",
                "Yuval Noah Harari",
                "978-8525432186",
                464,
                LocalDate.of(2025, 1, 20),
                Categoria.HISTORIA
        );
    }

    public Livro cadastrarLivro(
            String titulo,
            String autor,
            String isbn,
            Integer numeroPaginas,
            LocalDate dataAquisicao,
            Categoria categoria
    ) {
        String tituloLimpo = titulo == null ? "" : titulo.trim();
        String autorLimpo = autor == null ? "" : autor.trim();
        String isbnLimpo = isbn == null ? "" : isbn.trim();

        if (tituloLimpo.isEmpty()) {
            throw new IllegalArgumentException("Informe o título do livro.");
        }
        if (autorLimpo.isEmpty()) {
            throw new IllegalArgumentException("Informe o autor do livro.");
        }
        if (isbnLimpo.isEmpty()) {
            throw new IllegalArgumentException("Informe o ISBN do livro.");
        }
        if (numeroPaginas == null || numeroPaginas <= 0) {
            throw new IllegalArgumentException("O número de páginas deve ser maior que zero.");
        }
        if (dataAquisicao == null) {
            throw new IllegalArgumentException("Informe a data de aquisição.");
        }
        if (categoria == null) {
            throw new IllegalArgumentException("Selecione uma categoria.");
        }

        boolean isbnDuplicado = livros.stream()
                .anyMatch(l -> isbnLimpo.equalsIgnoreCase(l.getIsbn()));
        if (isbnDuplicado) {
            throw new IllegalArgumentException("Já existe um livro cadastrado com o ISBN " + isbnLimpo + ".");
        }

        Livro livro = new Livro(tituloLimpo, dataAquisicao, true, autorLimpo, isbnLimpo, numeroPaginas);
        livro.setId(proximoId++);
        livro.setCategoria(categoria);
        livros.add(livro);
        return livro;
    }

    public void atualizarDisponibilidade(Livro livro, boolean disponivel) {
        if (livro == null) {
            return;
        }
        livro.setDisponivel(disponivel);
        int indice = livros.indexOf(livro);
        if (indice >= 0) {
            // Reemite evento de atualização na ObservableList para atualizar TableView e FilteredList
            livros.set(indice, livro);
        }
    }

    public ObservableList<Livro> getLivros() {
        return livros;
    }

    public FilteredList<Livro> criarListaDisponiveis() {
        return new FilteredList<>(livros, livro -> Boolean.TRUE.equals(livro.getDisponivel()));
    }
}
