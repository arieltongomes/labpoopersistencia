package br.edu.uniateneu.biblioteca.controller;

import br.edu.uniateneu.biblioteca.controller.BibliotecaController.ResultadoOperacao;
import br.edu.uniateneu.biblioteca.model.Categoria;
import br.edu.uniateneu.biblioteca.model.Emprestimo;
import br.edu.uniateneu.biblioteca.model.Livro;
import br.edu.uniateneu.biblioteca.model.PerfilUsuario;
import br.edu.uniateneu.biblioteca.model.Usuario;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BibliotecaControllerTest {

    @Test
    void deveCadastrarLivroValidoComCategoriaEDisponivel() {
        BibliotecaController controller = new BibliotecaController(List.of());

        ResultadoOperacao<Livro> res = controller.cadastrarLivro(
                "Clean Code", "Robert C. Martin", "978-0132350884", "464", Categoria.TECNOLOGIA
        );

        assertTrue(res.sucesso());
        assertNotNull(res.dados());
        assertEquals(1, controller.listarAcervo().size());
        assertEquals(Categoria.TECNOLOGIA, res.dados().getCategoria());
        assertTrue(res.dados().getDisponivel());
    }

    @Test
    void deveValidarCamposPaginasEIsbnDuplicadoNoCadastro() {
        BibliotecaController controller = new BibliotecaController();

        assertFalse(controller.cadastrarLivro("", "Autor", "111", "100", Categoria.FICCAO).sucesso());
        assertFalse(controller.cadastrarLivro("Livro", "Autor", "111", "abc", Categoria.FICCAO).sucesso());
        assertFalse(controller.cadastrarLivro("Livro", "Autor", "111", "0", Categoria.FICCAO).sucesso());
        assertFalse(controller.cadastrarLivro(
                "Duplicado", "Outro", "978-65-00-00001-1", "200", Categoria.TECNOLOGIA
        ).sucesso());
    }

    @Test
    void deveFiltrarAcervoPorTituloAutorOuIsbn() {
        BibliotecaController controller = new BibliotecaController();

        assertEquals(3, controller.filtrarAcervo("").size());
        assertEquals(1, controller.filtrarAcervo("Joshua Bloch").size());
        assertEquals(1, controller.filtrarAcervo("978-85-7753-163-9").size());
        assertEquals(2, controller.filtrarAcervo("Tecnologia").size());
    }

    @Test
    void deveRegistrarEmprestimoEImpedirLivroIndisponivelOuDataPassada() {
        BibliotecaController controller = new BibliotecaController();
        Usuario usuario = new Usuario("Leitor", "111.111.111-11", "leitor@uniateneu.edu.br", "1234", PerfilUsuario.ALUNO);
        Livro livro = controller.listarLivrosDisponiveis().get(0);

        assertFalse(controller.registrarEmprestimo(usuario, livro, LocalDate.now().minusDays(1)).sucesso());

        ResultadoOperacao<Emprestimo> res = controller.registrarEmprestimo(usuario, livro, LocalDate.now().plusDays(7));
        assertTrue(res.sucesso());
        assertFalse(livro.getDisponivel());
        assertEquals(1, controller.listarEmprestimos().size());
        assertEquals(1, usuario.getEmprestimos().size());
        assertFalse(controller.registrarEmprestimo(usuario, livro, LocalDate.now().plusDays(7)).sucesso());
    }

    @Test
    void deveRegistrarDevolucaoERestaurarDisponibilidade() {
        BibliotecaController controller = new BibliotecaController();
        Usuario usuario = new Usuario("Leitor", "111.111.111-11", "leitor@uniateneu.edu.br", "1234", PerfilUsuario.ALUNO);
        Livro livro = controller.listarLivrosDisponiveis().get(0);
        Emprestimo emprestimo = controller.registrarEmprestimo(usuario, livro, LocalDate.now().plusDays(7)).dados();

        ResultadoOperacao<Emprestimo> devolucao = controller.registrarDevolucao(emprestimo);

        assertTrue(devolucao.sucesso());
        assertNotNull(emprestimo.getDataDevolucaoReal());
        assertTrue(livro.getDisponivel());
        assertFalse(controller.registrarDevolucao(emprestimo).sucesso());
    }
}
