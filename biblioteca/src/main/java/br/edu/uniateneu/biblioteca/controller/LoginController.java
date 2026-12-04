
package br.edu.uniateneu.biblioteca.controller;

import br.edu.uniateneu.biblioteca.model.Usuario;
import br.edu.uniateneu.biblioteca.model.PerfilUsuario;

public class LoginController {

    // Usuário compartilhado por todo o sistema
    private static final Usuario usuarioTeste = new Usuario(
        "Funcionário Teste",
        "00000000000",
        "funcionario@biblioteca.com",
        "123456",
        PerfilUsuario.FUNCIONARIO
    );

    public LoginController() {
    }

    // Método responsável por validar o acesso
    public String autenticar(String email, String senha) {

        if (email == null || email.isBlank()
                || senha == null || senha.isBlank()) {

            return "Preencha todos os campos.";
        }

        if (!usuarioTeste.getAtivo()) {
            return "Usuário inativo. Entre em contato com o administrador.";
        }

        if (usuarioTeste.getEmail().equalsIgnoreCase(email.trim())
                && usuarioTeste.getSenha().equals(senha)) {

            return "Login realizado com sucesso! Bem-vindo(a), "
                    + usuarioTeste.getNome() + "!";
        }

        return "E-mail ou senha incorretos.";
    }

    // Disponibiliza o usuário autenticado para os outros módulos
    public static Usuario getUsuarioTeste() {
        return usuarioTeste;
    }
}
