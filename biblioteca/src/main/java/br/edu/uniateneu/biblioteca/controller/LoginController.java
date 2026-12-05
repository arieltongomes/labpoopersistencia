package br.edu.uniateneu.biblioteca.controller;

import br.edu.uniateneu.biblioteca.model.Usuario;
import br.edu.uniateneu.biblioteca.repository.RepositorioMemoria;

public class LoginController {
    private final RepositorioMemoria repositorio = RepositorioMemoria.getInstancia();

    public Usuario autenticar(String email, String senha) {
        return repositorio.buscarUsuarioPorEmail(email)
                .filter(u -> u.getSenha().equals(senha))
                .filter(u -> Boolean.TRUE.equals(u.getAtivo()))
                .orElse(null);
    }
}
