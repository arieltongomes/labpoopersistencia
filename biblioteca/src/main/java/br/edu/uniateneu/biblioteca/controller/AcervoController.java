package br.edu.uniateneu.biblioteca.controller;

import java.util.function.Predicate;

import br.edu.uniateneu.biblioteca.model.Livro;
import br.edu.uniateneu.biblioteca.repository.RepositorioMemoria;
import javafx.collections.ObservableList;

public class AcervoController {
    private final RepositorioMemoria repositorio = RepositorioMemoria.getInstancia();

    public ObservableList<Livro> getLivros() {
        return repositorio.getLivros();
    }

    public Predicate<Livro> criarFiltro(String texto) {
        if (texto == null || texto.isBlank()) {
            return livro -> true;
        }
        String busca = texto.trim().toLowerCase();
        return livro -> contem(livro.getTitulo(), busca)
                || contem(livro.getAutor(), busca)
                || contem(livro.getIsbn(), busca)
                || (livro.getCategoria() != null && contem(livro.getCategoria().getDescricao(), busca));
    }

    private boolean contem(String valor, String busca) {
        return valor != null && valor.toLowerCase().contains(busca);
    }
}
