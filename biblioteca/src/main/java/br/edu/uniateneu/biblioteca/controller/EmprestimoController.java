
package br.edu.uniateneu.biblioteca.controller;

import br.edu.uniateneu.biblioteca.model.Emprestimo;
import br.edu.uniateneu.biblioteca.model.Livro;
import br.edu.uniateneu.biblioteca.model.Usuario;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDate;

public class EmprestimoController {

    private static final ObservableList<Emprestimo> emprestimos =
            FXCollections.observableArrayList();

    public String registrarEmprestimo(
            Usuario usuario,
            Livro livro,
            LocalDate dataEmprestimo,
            LocalDate dataPrevistaDevolucao) {

        if (usuario == null) {
            return "Nenhum usuário selecionado.";
        }

        if (livro == null) {
            return "Selecione um livro.";
        }

        if (dataEmprestimo == null || dataPrevistaDevolucao == null) {
            return "Preencha as datas do empréstimo.";
        }

        if (dataPrevistaDevolucao.isBefore(dataEmprestimo)) {
            return "A devolução não pode ser anterior ao empréstimo.";
        }

        if (!Boolean.TRUE.equals(livro.getDisponivel())) {
            return "Este livro não está disponível.";
        }

        Emprestimo emprestimo = new Emprestimo(
                dataEmprestimo,
                dataPrevistaDevolucao,
                usuario,
                livro
        );

        emprestimos.add(emprestimo);

        // Atualiza a disponibilidade do livro
        livro.setDisponivel(false);

        return "Empréstimo registrado com sucesso!";
    }

    public ObservableList<Emprestimo> listarEmprestimos() {
        return emprestimos;
    }
}
