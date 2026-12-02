package br.edu.uniateneu.biblioteca.controller;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.edu.uniateneu.biblioteca.controller.LivroController.FiltroDisponibilidade;
import br.edu.uniateneu.biblioteca.controller.LivroController.StatusLivro;
import br.edu.uniateneu.biblioteca.model.Categoria;
import br.edu.uniateneu.biblioteca.model.Livro;
import br.edu.uniateneu.biblioteca.model.Usuario;

class LivroControllerTest {

    private LivroController controller;

    @BeforeEach
    void setUp() {
        controller = new LivroController();
    }

    @Test
    void deveCadastrarLivroValidoEAtribuirId() {
        int totalInicial = controller.getLivros().size();

        Livro salvo = controller.cadastrarLivro(
                "Arquitetura Limpa",
                "Robert C. Martin",
                "978-8550804606",
                Categoria.TECNOLOGIA,
                432,
                LocalDate.of(2026, 2, 10),
                true
        );

        assertNotNull(salvo.getId());
        assertEquals("Arquitetura Limpa", salvo.getTitulo());
        assertEquals("Robert C. Martin", salvo.getAutor());
        assertEquals("978-8550804606", salvo.getIsbn());
        assertEquals(Categoria.TECNOLOGIA, salvo.getCategoria());
        assertEquals(432, salvo.getNumeroPaginas());
        assertTrue(salvo.getDisponivel());
        assertEquals(totalInicial + 1, controller.getLivros().size());
    }

    @Test
    void deveImpedirCadastroComIsbnDuplicadoOuCamposInvalidos() {
        assertThrows(IllegalArgumentException.class, () ->
                controller.cadastrarLivro("Outro", "Autor", "978-8576082675", Categoria.FICCAO, 100, LocalDate.now(), true)
        );
        assertThrows(IllegalArgumentException.class, () ->
                controller.cadastrarLivro(" ", "Autor", "978-0000000001", Categoria.FICCAO, 100, LocalDate.now(), true)
        );
        assertThrows(IllegalArgumentException.class, () ->
                controller.cadastrarLivro("Título", "Autor", "978-0000000002", Categoria.FICCAO, 0, LocalDate.now(), true)
        );
    }

    @Test
    void deveDiferenciarStatusDisponivelEmprestadoEIndisponivelNosFiltros() {
        LoginController loginController = new LoginController();
        EmprestimoController emprestimoController = new EmprestimoController();
        controller.setVerificadorEmprestimoAtivo(emprestimoController::possuiEmprestimoAtivo);

        Usuario usuario = loginController.getUsuariosAtivos().get(0);
        Livro livroDisponivel = controller.getLivros().get(0); // Código Limpo - Tecnologia
        Livro livroEmprestado = controller.getLivros().get(1); // Engenharia de Software - Tecnologia
        Livro livroIndisponivel = controller.cadastrarLivro(
                "Obra Rara",
                "Acervo Especial",
                "978-0000000999",
                Categoria.HISTORIA,
                120,
                LocalDate.of(2026, 1, 10),
                false
        );

        emprestimoController.registrarEmprestimo(usuario, livroEmprestado, LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 8));

        assertEquals(StatusLivro.DISPONIVEL, controller.obterStatus(livroDisponivel));
        assertEquals(StatusLivro.EMPRESTADO, controller.obterStatus(livroEmprestado));
        assertEquals(StatusLivro.INDISPONIVEL, controller.obterStatus(livroIndisponivel));

        // Busca sem acento + categoria + disponibilidade
        assertTrue(controller.correspondeAoFiltro(livroDisponivel, "codigo", Categoria.TECNOLOGIA, FiltroDisponibilidade.DISPONIVEIS));
        assertFalse(controller.correspondeAoFiltro(livroDisponivel, "codigo", Categoria.TECNOLOGIA, FiltroDisponibilidade.EMPRESTADOS));
        assertFalse(controller.correspondeAoFiltro(livroDisponivel, "codigo", Categoria.HISTORIA, FiltroDisponibilidade.TODOS));

        // Livro emprestado entra somente em EMPRESTADOS (e TODOS)
        assertTrue(controller.correspondeAoFiltro(livroEmprestado, "sommerville", Categoria.TECNOLOGIA, FiltroDisponibilidade.EMPRESTADOS));
        assertFalse(controller.correspondeAoFiltro(livroEmprestado, "sommerville", Categoria.TECNOLOGIA, FiltroDisponibilidade.INDISPONIVEIS));
        assertFalse(controller.correspondeAoFiltro(livroEmprestado, "sommerville", Categoria.TECNOLOGIA, FiltroDisponibilidade.DISPONIVEIS));

        // Livro indisponível sem empréstimo entra somente em INDISPONIVEIS (e TODOS)
        assertTrue(controller.correspondeAoFiltro(livroIndisponivel, "obra", Categoria.HISTORIA, FiltroDisponibilidade.INDISPONIVEIS));
        assertFalse(controller.correspondeAoFiltro(livroIndisponivel, "obra", Categoria.HISTORIA, FiltroDisponibilidade.EMPRESTADOS));
        assertFalse(controller.correspondeAoFiltro(livroIndisponivel, "obra", Categoria.HISTORIA, FiltroDisponibilidade.DISPONIVEIS));
    }
}
