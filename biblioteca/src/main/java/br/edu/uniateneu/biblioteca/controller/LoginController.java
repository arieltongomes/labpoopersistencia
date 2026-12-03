package br.edu.uniateneu.biblioteca.controller;

import br.edu.uniateneu.biblioteca.model.Usuario;

/** Valida as credenciais contra um usuário em memória enquanto a GUI não usa o banco. */
public class LoginController {

    private final Usuario usuario;

    public LoginController(Usuario usuario) {
        this.usuario = usuario;
    }

    public boolean autenticar(String email, String senha) {
        return usuario != null
                && Boolean.TRUE.equals(usuario.getAtivo())
                && usuario.getEmail() != null
                && usuario.getSenha() != null
                && usuario.getEmail().equalsIgnoreCase(email)
                && usuario.getSenha().equals(senha);
    }

    public Usuario getUsuarioAutenticado() {
        return usuario;
    }
}
