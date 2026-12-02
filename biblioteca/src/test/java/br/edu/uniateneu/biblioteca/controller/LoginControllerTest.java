package br.edu.uniateneu.biblioteca.controller;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.edu.uniateneu.biblioteca.model.PerfilUsuario;
import br.edu.uniateneu.biblioteca.model.Usuario;

class LoginControllerTest {

    private LoginController controller;

    @BeforeEach
    void setUp() {
        controller = new LoginController();
    }

    @Test
    void deveAutenticarUsuarioAtivoComCredenciaisValidas() {
        LoginController.ResultadoLogin resultado = controller.autenticar("admin@uniateneu.edu.br", "123456");

        assertTrue(resultado.sucesso());
        assertNotNull(resultado.usuario());
        Usuario usuario = resultado.usuario();
        assertEquals("admin@uniateneu.edu.br", usuario.getEmail());
        assertEquals("Maria Clara Silva", usuario.getNome());
        assertEquals(PerfilUsuario.FUNCIONARIO, usuario.getPerfil());
        assertTrue(Boolean.TRUE.equals(usuario.getAtivo()));
        assertSame(usuario, controller.getUsuarioLogado());
    }

    @Test
    void deveAutenticarIgnorandoMaiusculasEEspacosNoEmail() {
        LoginController.ResultadoLogin resultado = controller.autenticar("  ALUNO@UNIATENEU.EDU.BR  ", "123456");

        assertTrue(resultado.sucesso());
        assertEquals(PerfilUsuario.ALUNO, resultado.usuario().getPerfil());
    }

    @Test
    void deveRecusarUsuarioInativo() {
        LoginController.ResultadoLogin resultado = controller.autenticar("inativo@uniateneu.edu.br", "123456");

        assertFalse(resultado.sucesso());
        assertNull(resultado.usuario());
        assertTrue(resultado.mensagem().toLowerCase().contains("inativo"));
        assertNull(controller.getUsuarioLogado());
    }

    @Test
    void deveRecusarSenhaInvalidaOuCamposVazios() {
        assertFalse(controller.autenticar("admin@uniateneu.edu.br", "errada").sucesso());
        assertFalse(controller.autenticar("naoexiste@uniateneu.edu.br", "123456").sucesso());
        assertFalse(controller.autenticar("", "123456").sucesso());
        assertFalse(controller.autenticar("admin@uniateneu.edu.br", "   ").sucesso());
    }

    @Test
    void deveLimparUsuarioLogadoAoFazerLogout() {
        controller.autenticar("professor@uniateneu.edu.br", "123456");
        assertNotNull(controller.getUsuarioLogado());

        controller.logout();
        assertNull(controller.getUsuarioLogado());
    }
}

