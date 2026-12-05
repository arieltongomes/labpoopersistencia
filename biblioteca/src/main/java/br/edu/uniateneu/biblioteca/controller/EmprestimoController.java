package br.edu.uniateneu.biblioteca.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import br.edu.uniateneu.biblioteca.model.Emprestimo;
import br.edu.uniateneu.biblioteca.model.Livro;
import br.edu.uniateneu.biblioteca.model.Usuario;
import br.edu.uniateneu.biblioteca.repository.RepositorioMemoria;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;

public class EmprestimoController {
    public static final int PRAZO_PADRAO_DIAS = 7;
    public static final BigDecimal MULTA_POR_DIA = new BigDecimal("2.00");

    private final RepositorioMemoria repositorio = RepositorioMemoria.getInstancia();

    public FilteredList<Usuario> getUsuariosAtivos() {
        return new FilteredList<>(repositorio.getUsuarios(), u -> Boolean.TRUE.equals(u.getAtivo()));
    }

    public FilteredList<Livro> getLivrosDisponiveis() {
        return new FilteredList<>(repositorio.getLivros(), l -> Boolean.TRUE.equals(l.getDisponivel()));
    }

    public ObservableList<Emprestimo> getEmprestimos() {
        return repositorio.getEmprestimos();
    }

    public Emprestimo registrar(Usuario usuario, Livro livro, LocalDate dataPrevistaDevolucao) {
        if (usuario == null) {
            throw new IllegalArgumentException("Selecione o usuário.");
        }
        if (livro == null) {
            throw new IllegalArgumentException("Selecione um livro disponível.");
        }
        if (!Boolean.TRUE.equals(livro.getDisponivel())) {
            throw new IllegalArgumentException("Este livro já está emprestado.");
        }
        LocalDate hoje = LocalDate.now();
        if (dataPrevistaDevolucao == null || dataPrevistaDevolucao.isBefore(hoje)) {
            throw new IllegalArgumentException("A devolução prevista deve ser hoje ou uma data futura.");
        }

        Emprestimo emprestimo = new Emprestimo(hoje, dataPrevistaDevolucao, usuario, livro);
        livro.setDisponivel(false);
        repositorio.atualizarLivro(livro);
        repositorio.salvarEmprestimo(emprestimo);
        return emprestimo;
    }

    public Emprestimo devolver(Emprestimo emprestimo) {
        if (emprestimo == null) {
            throw new IllegalArgumentException("Selecione um empréstimo na lista.");
        }
        if (emprestimo.getDataDevolucaoReal() != null) {
            throw new IllegalArgumentException("Este empréstimo já foi devolvido.");
        }

        LocalDate hoje = LocalDate.now();
        emprestimo.setDataDevolucaoReal(hoje);

        long diasAtraso = ChronoUnit.DAYS.between(emprestimo.getDataPrevistaDevolucao(), hoje);
        if (diasAtraso > 0) {
            emprestimo.setValorMulta(MULTA_POR_DIA.multiply(BigDecimal.valueOf(diasAtraso)));
        }

        emprestimo.getItem().setDisponivel(true);
        if (emprestimo.getItem() instanceof Livro livro) {
            repositorio.atualizarLivro(livro);
        }
        repositorio.atualizarEmprestimo(emprestimo);
        return emprestimo;
    }

    public boolean estaAtrasado(Emprestimo emprestimo) {
        return emprestimo.getDataDevolucaoReal() == null
                && LocalDate.now().isAfter(emprestimo.getDataPrevistaDevolucao());
    }
}
