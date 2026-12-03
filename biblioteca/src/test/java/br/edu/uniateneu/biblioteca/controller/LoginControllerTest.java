package br.edu.uniateneu.biblioteca.controller;

import br.edu.uniateneu.biblioteca.controller.LoginController.ResultadoLogin;
import br.edu.uniateneu.biblioteca.model.PerfilUsuario;
import br.edu.uniateneu.biblioteca.model.Usuario;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginControllerTest {

    @Test
    void deveAutenticarUsuarioValidoEAtivo() {
        LoginController controller = new LoginController();

        ResultadoLogin resultado = controller.autenticar("admin@uniateneu.edu.br", "1234");

        assertTrue(resultado.sucesso());
        assertNotNull(resultado.usuario());
        assertEquals(PerfilUsuario.FUNCIONARIO, resultado.usuario().getPerfil());
        assertTrue(resultado.mensagem().contains("Bem-vindo(a), Administrador"));
    }

    @Test
    void deveRejeitarCamposVazios() {
        LoginController controller = new LoginController();

        ResultadoLogin semEmail = controller.autenticar("   ", "1234");
        ResultadoLogin semSenha = controller.autenticar("admin@uniateneu.edu.br", "");

        assertFalse(semEmail.sucesso());
        assertEquals("Por favor, preencha todos os campos.", semEmail.mensagem());
        assertFalse(semSenha.sucesso());
        assertEquals("Por favor, preencha todos os campos.", semSenha.mensagem());
    }

    @Test
    void deveRejeitarSenhaIncorreta() {
        LoginController controller = new LoginController();

        ResultadoLogin resultado = controller.autenticar("admin@uniateneu.edu.br", "errada");

        assertFalse(resultado.sucesso());
        assertNull(resultado.usuario());
        assertEquals("Credenciais inválidas ou usuário inativo.", resultado.mensagem());
    }

    @Test
    void deveRejeitarUsuarioInativo() {
        Usuario inativo = new Usuario("Inativo", "333.333.333-33", "inativo@uniateneu.edu.br", "1234", PerfilUsuario.ALUNO);
        inativo.setAtivo(false);
        LoginController controller = new LoginController(List.of(inativo));

        ResultadoLogin resultado = controller.autenticar("inativo@uniateneu.edu.br", "1234");

        assertFalse(resultado.sucesso());
        assertNull(resultado.usuario());
        assertEquals("Credenciais inválidas ou usuário inativo.", resultado.mensagem());
    }
}
