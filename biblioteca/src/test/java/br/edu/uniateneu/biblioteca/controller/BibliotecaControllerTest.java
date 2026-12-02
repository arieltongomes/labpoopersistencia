package br.edu.uniateneu.biblioteca.controller;

import br.edu.uniateneu.biblioteca.model.Categoria;
import br.edu.uniateneu.biblioteca.model.Emprestimo;
import br.edu.uniateneu.biblioteca.model.Livro;
import br.edu.uniateneu.biblioteca.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class BibliotecaControllerTest {

    private BibliotecaController controller;

    @BeforeEach
    void setUp() {
        controller = new BibliotecaController();
    }

    @Test
    void deveAutenticarUsuarioAtivoComCredenciaisValidas() {
        Optional<Usuario> usuario = controller.autenticar("admin@uniateneu.edu.br", "1234");
        assertTrue(usuario.isPresent());
        assertEquals("Administrador", usuario.get().getNome());
        assertEquals(usuario.get(), controller.getUsuarioLogado());
    }

    @Test
    void deveRejeitarUsuarioInativoOuSenhaIncorreta() {
        assertTrue(controller.autenticar("inativo@uniateneu.edu.br", "1234").isEmpty());
        assertTrue(controller.autenticar("admin@uniateneu.edu.br", "errada").isEmpty());
        assertNull(controller.getUsuarioLogado());
    }

    @Test
    void deveCadastrarLivroEImpedirIsbnDuplicado() {
        int totalInicial = controller.getLivros().size();

        Livro cadastrado = controller.cadastrarLivro(
                "Java Efetivo",
                "Joshua Bloch",
                "978-85-508-0462-0",
                416,
                Categoria.TECNOLOGIA,
                LocalDate.now()
        );

        assertNotNull(cadastrado.getId());
        assertEquals(totalInicial + 1, controller.getLivros().size());
        assertEquals(Categoria.TECNOLOGIA, cadastrado.getCategoria());
        assertTrue(cadastrado.getDisponivel());

        assertThrows(IllegalArgumentException.class, () -> controller.cadastrarLivro(
                "Outro Livro",
                "Outro Autor",
                "978-85-508-0462-0",
                200,
                Categoria.FICCAO,
                LocalDate.now()
        ));
    }

    @Test
    void deveRegistrarEmprestimoEDevolucaoAtualizandoDisponibilidade() {
        Usuario usuario = controller.autenticar("vinicius@uniateneu.edu.br", "1234").orElseThrow();
        Livro livro = controller.getLivrosDisponiveis().getFirst();

        Emprestimo emprestimo = controller.registrarEmprestimo(
                usuario,
                livro,
                LocalDate.now(),
                LocalDate.now().plusDays(7)
        );

        assertNotNull(emprestimo.getId());
        assertFalse(livro.getDisponivel());
        assertEquals(1, controller.getEmprestimos().size());

        controller.registrarDevolucao(emprestimo);

        assertNotNull(emprestimo.getDataDevolucaoReal());
        assertTrue(livro.getDisponivel());
    }
}
