
package br.edu.uniateneu.biblioteca.controller;

import br.edu.uniateneu.biblioteca.model.Livro;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class LivroController {

    private static final ObservableList<Livro> livros =
            FXCollections.observableArrayList();

    public void cadastrarLivro(Livro livro) {
        livros.add(livro);
    }

    public ObservableList<Livro> listarLivros() {
        return livros;
    }
}
