package br.edu.uniateneu.biblioteca.controller;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.edu.uniateneu.biblioteca.model.Emprestimo;
import br.edu.uniateneu.biblioteca.model.Livro;
import br.edu.uniateneu.biblioteca.model.Usuario;

class EmprestimoControllerTest {

    private LoginController loginController;
    private LivroController livroController;
    private EmprestimoController emprestimoController;

    @BeforeEach
    void setUp() {
        loginController = new LoginController();
        livroController = new LivroController();
        emprestimoController = new EmprestimoController();
    }

    @Test
    void deveRegistrarEmprestimoAssociandoUsuarioELivroEIndisponibilizarLivro() {
        Usuario usuario = loginController.getUsuariosAtivos().get(0);
        Livro livro = livroController.getLivrosDisponiveis().get(0);
        LocalDate hoje = LocalDate.of(2026, 5, 10);

        Emprestimo emprestimo = emprestimoController.registrarEmprestimo(usuario, livro, hoje, hoje.plusDays(7));

        assertNotNull(emprestimo.getId());
        assertSame(usuario, emprestimo.getUsuario());
        assertSame(livro, emprestimo.getItem());
        assertFalse(livro.getDisponivel());
        assertTrue(usuario.getEmprestimos().contains(emprestimo));
        assertEquals(BigDecimal.ZERO, emprestimo.getValorMulta());
        assertEquals("Em andamento", emprestimoController.obterStatus(emprestimo, hoje.plusDays(2)));
    }

    @Test
    void deveRecusarEmprestimoParaLivroIndisponivelUsuarioInativoOuDataInvalida() {
        Usuario ativo = loginController.getUsuariosAtivos().get(0);
        Usuario inativo = loginController.getUsuarios().stream()
                .filter(u -> !Boolean.TRUE.equals(u.getAtivo()))
                .findFirst()
                .orElseThrow();
        Livro livro = livroController.getLivrosDisponiveis().get(0);
        LocalDate hoje = LocalDate.of(2026, 5, 10);

        assertThrows(IllegalArgumentException.class, () ->
                emprestimoController.registrarEmprestimo(inativo, livro, hoje, hoje.plusDays(7))
        );
        assertThrows(IllegalArgumentException.class, () ->
                emprestimoController.registrarEmprestimo(ativo, livro, hoje, hoje.minusDays(1))
        );

        emprestimoController.registrarEmprestimo(ativo, livro, hoje, hoje.plusDays(7));
        assertThrows(IllegalArgumentException.class, () ->
                emprestimoController.registrarEmprestimo(ativo, livro, hoje, hoje.plusDays(7))
        );
    }

    @Test
    void deveRegistrarDevolucaoComMultaEmAtrasoELiberarLivro() {
        Usuario usuario = loginController.getUsuariosAtivos().get(0);
        Livro livro = livroController.getLivrosDisponiveis().get(0);
        LocalDate dataEmp = LocalDate.of(2026, 5, 1);
        LocalDate previsao = LocalDate.of(2026, 5, 8);

        Emprestimo emprestimo = emprestimoController.registrarEmprestimo(usuario, livro, dataEmp, previsao);
        assertTrue(emprestimoController.possuiEmprestimoAtivo(livro));
        assertEquals("Atrasado", emprestimoController.obterStatus(emprestimo, LocalDate.of(2026, 5, 11)));

        emprestimoController.registrarDevolucao(emprestimo, LocalDate.of(2026, 5, 11));

        assertFalse(emprestimoController.possuiEmprestimoAtivo(livro));
        assertTrue(livro.getDisponivel());
        assertEquals(LocalDate.of(2026, 5, 11), emprestimo.getDataDevolucaoReal());
        assertEquals(0, new BigDecimal("6.00").compareTo(emprestimo.getValorMulta()));
        assertEquals("Devolvido", emprestimoController.obterStatus(emprestimo, LocalDate.of(2026, 5, 12)));
    }
}

