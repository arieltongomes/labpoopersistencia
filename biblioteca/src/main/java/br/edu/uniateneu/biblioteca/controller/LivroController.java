package br.edu.uniateneu.biblioteca.controller;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Predicate;

import br.edu.uniateneu.biblioteca.model.Categoria;
import br.edu.uniateneu.biblioteca.model.Livro;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Controlador responsável pelo cadastro e consulta/filtragem de {@link Livro} em memória.
 */
public class LivroController {

    public enum StatusLivro {
        DISPONIVEL("Disponível"),
        EMPRESTADO("Emprestado"),
        INDISPONIVEL("Indisponível");

        private final String descricao;

        StatusLivro(String descricao) {
            this.descricao = descricao;
        }

        public String getDescricao() {
            return descricao;
        }

        @Override
        public String toString() {
            return descricao;
        }
    }

    public enum FiltroDisponibilidade {
        TODOS("Todos"),
        DISPONIVEIS("Somente disponíveis"),
        EMPRESTADOS("Somente emprestados"),
        INDISPONIVEIS("Somente indisponíveis");

        private final String descricao;

        FiltroDisponibilidade(String descricao) {
            this.descricao = descricao;
        }

        public String getDescricao() {
            return descricao;
        }

        @Override
        public String toString() {
            return descricao;
        }
    }

    private final ObservableList<Livro> livros = FXCollections.observableArrayList();
    private Predicate<Livro> verificadorEmprestimoAtivo = livro -> false;
    private long proximoId = 1L;

    public LivroController() {
        carregarLivrosIniciais();
    }

    private void carregarLivrosIniciais() {
        adicionarInicial(
                "Código Limpo",
                "Robert C. Martin",
                "978-8576082675",
                Categoria.TECNOLOGIA,
                425,
                LocalDate.of(2024, 3, 15),
                true
        );
        adicionarInicial(
                "Engenharia de Software",
                "Ian Sommerville",
                "978-8543024974",
                Categoria.TECNOLOGIA,
                768,
                LocalDate.of(2024, 5, 20),
                true
        );
        adicionarInicial(
                "Dom Casmurro",
                "Machado de Assis",
                "978-8535910663",
                Categoria.FICCAO,
                256,
                LocalDate.of(2023, 8, 10),
                true
        );
        adicionarInicial(
                "Sapiens: Uma Breve História da Humanidade",
                "Yuval Noah Harari",
                "978-8525432186",
                Categoria.HISTORIA,
                464,
                LocalDate.of(2025, 1, 12),
                true
        );
        adicionarInicial(
                "Java Efetivo",
                "Joshua Bloch",
                "978-8550804620",
                Categoria.TECNOLOGIA,
                416,
                LocalDate.of(2025, 4, 8),
                true
        );
        adicionarInicial(
                "O Poder do Hábito",
                "Charles Duhigg",
                "978-8539004119",
                Categoria.NAO_FICCAO,
                408,
                LocalDate.of(2024, 11, 2),
                true
        );
    }

    private void adicionarInicial(
            String titulo,
            String autor,
            String isbn,
            Categoria categoria,
            Integer numeroPaginas,
            LocalDate dataAquisicao,
            Boolean disponivel
    ) {
        Livro livro = new Livro(titulo, dataAquisicao, disponivel, autor, isbn, numeroPaginas);
        livro.setId(proximoId++);
        livro.setCategoria(categoria);
        livros.add(livro);
    }

    public Livro cadastrarLivro(
            String titulo,
            String autor,
            String isbn,
            Categoria categoria,
            Integer numeroPaginas,
            LocalDate dataAquisicao,
            Boolean disponivel
    ) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("O título do livro é obrigatório.");
        }
        String tituloLimpo = titulo.trim();
        if (tituloLimpo.length() > 150) {
            throw new IllegalArgumentException("O título deve ter no máximo 150 caracteres.");
        }

        if (autor == null || autor.isBlank()) {
            throw new IllegalArgumentException("O autor do livro é obrigatório.");
        }
        String autorLimpo = autor.trim();
        if (autorLimpo.length() > 120) {
            throw new IllegalArgumentException("O nome do autor deve ter no máximo 120 caracteres.");
        }

        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("O ISBN do livro é obrigatório.");
        }
        String isbnLimpo = isbn.trim();
        if (isbnLimpo.length() > 20) {
            throw new IllegalArgumentException("O ISBN deve ter no máximo 20 caracteres.");
        }
        if (existeIsbn(isbnLimpo)) {
            throw new IllegalArgumentException("Já existe um livro cadastrado com o ISBN " + isbnLimpo + ".");
        }

        if (categoria == null) {
            throw new IllegalArgumentException("Selecione a categoria do livro.");
        }

        if (numeroPaginas != null && numeroPaginas <= 0) {
            throw new IllegalArgumentException("O número de páginas deve ser maior que zero.");
        }

        if (dataAquisicao == null) {
            throw new IllegalArgumentException("A data de aquisição é obrigatória.");
        }

        boolean statusDisponivel = disponivel == null || disponivel;
        Livro livro = new Livro(tituloLimpo, dataAquisicao, statusDisponivel, autorLimpo, isbnLimpo, numeroPaginas);
        livro.setId(proximoId++);
        livro.setCategoria(categoria);
        livros.add(livro);
        return livro;
    }

    public boolean existeIsbn(String isbn) {
        if (isbn == null) {
            return false;
        }
        String isbnNormalizado = isbn.trim();
        return livros.stream()
                .anyMatch(l -> l.getIsbn() != null && l.getIsbn().equalsIgnoreCase(isbnNormalizado));
    }

    public void setVerificadorEmprestimoAtivo(Predicate<Livro> verificadorEmprestimoAtivo) {
        this.verificadorEmprestimoAtivo = verificadorEmprestimoAtivo != null
                ? verificadorEmprestimoAtivo
                : livro -> false;
    }

    public StatusLivro obterStatus(Livro livro) {
        if (livro == null) {
            return null;
        }
        return obterStatus(livro, verificadorEmprestimoAtivo.test(livro));
    }

    public StatusLivro obterStatus(Livro livro, boolean possuiEmprestimoAtivo) {
        if (livro == null) {
            return null;
        }
        if (possuiEmprestimoAtivo) {
            return StatusLivro.EMPRESTADO;
        }
        if (Boolean.TRUE.equals(livro.getDisponivel())) {
            return StatusLivro.DISPONIVEL;
        }
        return StatusLivro.INDISPONIVEL;
    }

    public boolean correspondeAoFiltro(
            Livro livro,
            String termoBusca,
            Categoria categoriaFiltro,
            FiltroDisponibilidade disponibilidadeFiltro
    ) {
        if (livro == null) {
            return false;
        }

        if (categoriaFiltro != null && livro.getCategoria() != categoriaFiltro) {
            return false;
        }

        FiltroDisponibilidade filtroDisp = disponibilidadeFiltro != null
                ? disponibilidadeFiltro
                : FiltroDisponibilidade.TODOS;
        StatusLivro status = obterStatus(livro);
        if (filtroDisp == FiltroDisponibilidade.DISPONIVEIS && status != StatusLivro.DISPONIVEL) {
            return false;
        }
        if (filtroDisp == FiltroDisponibilidade.EMPRESTADOS && status != StatusLivro.EMPRESTADO) {
            return false;
        }
        if (filtroDisp == FiltroDisponibilidade.INDISPONIVEIS && status != StatusLivro.INDISPONIVEL) {
            return false;
        }

        if (termoBusca == null || termoBusca.isBlank()) {
            return true;
        }

        String termoNormalizado = normalizar(termoBusca);
        return contem(livro.getTitulo(), termoNormalizado)
                || contem(livro.getAutor(), termoNormalizado)
                || contem(livro.getIsbn(), termoNormalizado)
                || (livro.getCategoria() != null && contem(livro.getCategoria().getDescricao(), termoNormalizado));
    }

    public ObservableList<Livro> getLivros() {
        return livros;
    }

    public List<Livro> getLivrosDisponiveis() {
        return livros.stream()
                .filter(l -> obterStatus(l) == StatusLivro.DISPONIVEL)
                .toList();
    }

    private static boolean contem(String valor, String termoNormalizado) {
        return valor != null && normalizar(valor).contains(termoNormalizado);
    }

    private static String normalizar(String texto) {
        return Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase();
    }
}

