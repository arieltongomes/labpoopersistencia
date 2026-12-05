package br.edu.uniateneu.biblioteca.controller;

import br.edu.uniateneu.biblioteca.model.Emprestimo;
import br.edu.uniateneu.biblioteca.model.Livro;
import br.edu.uniateneu.biblioteca.model.Usuario;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDate;

/**
 * Controlador responsável pelo registro de {@link Emprestimo} em memória e atualização de disponibilidade.
 */
public class EmprestimoController {

    private final LivroController livroController;
    private final ObservableList<Emprestimo> emprestimos = FXCollections.observableArrayList();
    private long proximoId = 1L;

    public EmprestimoController(LivroController livroController) {
        this.livroController = livroController;
    }

    public Emprestimo registrarEmprestimo(
            Usuario usuario,
            Livro livro,
            LocalDate dataEmprestimo,
            LocalDate dataPrevistaDevolucao
    ) {
        if (usuario == null) {
            throw new IllegalArgumentException("Selecione um usuário.");
        }
        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            throw new IllegalArgumentException("O usuário selecionado está inativo.");
        }
        if (livro == null) {
            throw new IllegalArgumentException("Selecione um livro disponível.");
        }
        if (!Boolean.TRUE.equals(livro.getDisponivel())) {
            throw new IllegalArgumentException("O livro selecionado não está disponível para empréstimo.");
        }
        if (dataEmprestimo == null || dataPrevistaDevolucao == null) {
            throw new IllegalArgumentException("Informe as datas de empréstimo e devolução prevista.");
        }
        if (dataPrevistaDevolucao.isBefore(dataEmprestimo)) {
            throw new IllegalArgumentException("A data prevista de devolução não pode ser anterior à data do empréstimo.");
        }

        Emprestimo emprestimo = new Emprestimo(dataEmprestimo, dataPrevistaDevolucao, usuario, livro);
        emprestimo.setId(proximoId++);

        livroController.atualizarDisponibilidade(livro, false);
        usuario.getEmprestimos().add(emprestimo);
        emprestimos.add(emprestimo);
        return emprestimo;
    }

    public ObservableList<Emprestimo> getEmprestimos() {
        return emprestimos;
    }
}
