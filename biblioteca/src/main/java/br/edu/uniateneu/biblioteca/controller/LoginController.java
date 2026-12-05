package br.edu.uniateneu.biblioteca.controller;

import br.edu.uniateneu.biblioteca.model.PerfilUsuario;
import br.edu.uniateneu.biblioteca.model.Usuario;

/** Valida o login usando um Usuario em memoria (ainda sem banco de dados). */
public class LoginController {

    private final Usuario usuarioTeste = new Usuario("Administrador", "000.000.000-00",
            "admin@uniateneu.edu.br", "1234", PerfilUsuario.FUNCIONARIO);

    /** Retorna o usuario se as credenciais forem validas; caso contrario, null. */
    public Usuario autenticar(String email, String senha) {
        boolean valido = usuarioTeste.getEmail().equalsIgnoreCase(email.trim())
                && usuarioTeste.getSenha().equals(senha)
                && Boolean.TRUE.equals(usuarioTeste.getAtivo());
        return valido ? usuarioTeste : null;
    }
}
