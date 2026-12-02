package br.edu.uniateneu.biblioteca.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

import br.edu.uniateneu.biblioteca.model.Emprestimo;
import br.edu.uniateneu.biblioteca.model.Livro;
import br.edu.uniateneu.biblioteca.model.Usuario;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Controlador responsável pelo registro e devolução de {@link Emprestimo}
 * associando {@link Usuario} e {@link Livro} em memória.
 */
public class EmprestimoController {

    public static final BigDecimal MULTA_DIARIA = new BigDecimal("2.00");

    private final ObservableList<Emprestimo> emprestimos = FXCollections.observableArrayList();
    private long proximoId = 1L;

    public EmprestimoController() {
    }

    /**
     * Registra um empréstimo inicial de demonstração usando entidades reais em memória.
     */
    public void carregarDadosIniciais(LoginController loginController, LivroController livroController) {
        if (!emprestimos.isEmpty() || loginController == null || livroController == null) {
            return;
        }
        var usuariosAtivos = loginController.getUsuariosAtivos();
        var livrosDisponiveis = livroController.getLivrosDisponiveis();
        if (usuariosAtivos.size() >= 3 && !livrosDisponiveis.isEmpty()) {
            Usuario aluno = usuariosAtivos.get(2);
            Livro livroExemplo = livrosDisponiveis.get(livrosDisponiveis.size() - 1);
            LocalDate hoje = LocalDate.now();
            registrarEmprestimo(aluno, livroExemplo, hoje.minusDays(2), hoje.plusDays(5));
        }
    }

    public Emprestimo registrarEmprestimo(
            Usuario usuario,
            Livro livro,
            LocalDate dataEmprestimo,
            LocalDate dataPrevistaDevolucao
    ) {
        if (usuario == null) {
            throw new IllegalArgumentException("Selecione o usuário para o empréstimo.");
        }
        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            throw new IllegalArgumentException("Não é possível registrar empréstimo para um usuário inativo.");
        }
        if (livro == null) {
            throw new IllegalArgumentException("Selecione o livro para o empréstimo.");
        }
        if (!Boolean.TRUE.equals(livro.getDisponivel())) {
            throw new IllegalArgumentException("O livro \"" + livro.getTitulo() + "\" não está disponível para empréstimo.");
        }
        if (dataEmprestimo == null) {
            throw new IllegalArgumentException("Informe a data do empréstimo.");
        }
        if (dataPrevistaDevolucao == null) {
            throw new IllegalArgumentException("Informe a data prevista de devolução.");
        }
        if (dataPrevistaDevolucao.isBefore(dataEmprestimo)) {
            throw new IllegalArgumentException("A data prevista de devolução não pode ser anterior à data do empréstimo.");
        }

        Emprestimo emprestimo = new Emprestimo(dataEmprestimo, dataPrevistaDevolucao, usuario, livro);
        emprestimo.setId(proximoId++);
        livro.setDisponivel(false);

        if (usuario.getEmprestimos() != null) {
            usuario.getEmprestimos().add(emprestimo);
        }

        emprestimos.add(emprestimo);
        return emprestimo;
    }

    public void registrarDevolucao(Emprestimo emprestimo, LocalDate dataDevolucao) {
        if (emprestimo == null) {
            throw new IllegalArgumentException("Selecione um empréstimo para registrar a devolução.");
        }
        if (emprestimo.getDataDevolucaoReal() != null) {
            throw new IllegalArgumentException("Este empréstimo já foi devolvido.");
        }
        if (dataDevolucao == null) {
            throw new IllegalArgumentException("Informe a data da devolução.");
        }
        if (emprestimo.getDataEmprestimo() != null && dataDevolucao.isBefore(emprestimo.getDataEmprestimo())) {
            throw new IllegalArgumentException("A data de devolução não pode ser anterior à data do empréstimo.");
        }

        emprestimo.setDataDevolucaoReal(dataDevolucao);

        if (emprestimo.getDataPrevistaDevolucao() != null && dataDevolucao.isAfter(emprestimo.getDataPrevistaDevolucao())) {
            long diasAtraso = ChronoUnit.DAYS.between(emprestimo.getDataPrevistaDevolucao(), dataDevolucao);
            emprestimo.setValorMulta(MULTA_DIARIA.multiply(BigDecimal.valueOf(diasAtraso)));
        } else {
            emprestimo.setValorMulta(BigDecimal.ZERO);
        }

        if (emprestimo.getItem() != null) {
            emprestimo.getItem().setDisponivel(true);
        }
    }

    public String obterStatus(Emprestimo emprestimo, LocalDate dataReferencia) {
        if (emprestimo == null) {
            return "";
        }
        if (emprestimo.getDataDevolucaoReal() != null) {
            return "Devolvido";
        }
        LocalDate referencia = dataReferencia != null ? dataReferencia : LocalDate.now();
        if (emprestimo.getDataPrevistaDevolucao() != null && referencia.isAfter(emprestimo.getDataPrevistaDevolucao())) {
            return "Atrasado";
        }
        return "Em andamento";
    }

    public boolean possuiEmprestimoAtivo(Livro livro) {
        if (livro == null) {
            return false;
        }
        return emprestimos.stream()
                .anyMatch(e -> e.getDataDevolucaoReal() == null
                        && e.getItem() != null
                        && (e.getItem() == livro
                            || (livro.getId() != null && Objects.equals(livro.getId(), e.getItem().getId()))));
    }

    public ObservableList<Emprestimo> getEmprestimos() {
        return emprestimos;
    }
}

