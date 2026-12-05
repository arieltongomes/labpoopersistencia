package br.edu.uniateneu.biblioteca.controller;

import br.edu.uniateneu.biblioteca.model.PerfilUsuario;
import br.edu.uniateneu.biblioteca.model.Usuario;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Controlador responsável pela autenticação e listagem de usuários em memória.
 */
public class AuthController {

    private final ObservableList<Usuario> usuarios = FXCollections.observableArrayList();
    private Usuario usuarioLogado;

    public AuthController() {
        Usuario funcionario = new Usuario(
                "Funcionário Biblioteca",
                "000.000.000-00",
                "funcionario@uniateneu.edu.br",
                "1234",
                PerfilUsuario.FUNCIONARIO
        );
        funcionario.setId(1L);

        Usuario aluna = new Usuario(
                "Maria Clara",
                "111.111.111-11",
                "maria.aluno@uniateneu.edu.br",
                "1234",
                PerfilUsuario.ALUNO
        );
        aluna.setId(2L);

        Usuario professor = new Usuario(
                "Prof. Carlos Silva",
                "222.222.222-22",
                "carlos.prof@uniateneu.edu.br",
                "1234",
                PerfilUsuario.PROFESSOR
        );
        professor.setId(3L);

        usuarios.addAll(funcionario, aluna, professor);
    }

    public Usuario autenticar(String email, String senha) {
        String emailNormalizado = email == null ? "" : email.trim();
        String senhaInformada = senha == null ? "" : senha;

        if (emailNormalizado.isEmpty() || senhaInformada.isEmpty()) {
            throw new IllegalArgumentException("Informe e-mail e senha.");
        }

        Usuario encontrado = usuarios.stream()
                .filter(u -> emailNormalizado.equalsIgnoreCase(u.getEmail()))
                .findFirst()
                .orElse(null);

        if (encontrado == null || !senhaInformada.equals(encontrado.getSenha())) {
            throw new IllegalArgumentException("E-mail ou senha inválidos.");
        }

        if (!Boolean.TRUE.equals(encontrado.getAtivo())) {
            throw new IllegalStateException("Usuário inativo no sistema.");
        }

        this.usuarioLogado = encontrado;
        return encontrado;
    }

    public void sair() {
        this.usuarioLogado = null;
    }

    public Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public ObservableList<Usuario> getUsuarios() {
        return usuarios;
    }
}
