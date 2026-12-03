package br.edu.uniateneu.biblioteca.controller;

import br.edu.uniateneu.biblioteca.model.PerfilUsuario;
import br.edu.uniateneu.biblioteca.model.Usuario;
import java.util.List;
import java.util.Objects;

/**
 * Controladora responsável pela autenticação de usuários na tela de login.
 */
public class LoginController {

    public record ResultadoLogin(boolean sucesso, String mensagem, Usuario usuario) {}

    private final List<Usuario> usuarios;

    public LoginController() {
        this(List.of(
                new Usuario("Administrador", "000.000.000-00", "admin@uniateneu.edu.br", "1234", PerfilUsuario.FUNCIONARIO),
                new Usuario("Aluno Exemplo", "111.111.111-11", "aluno@uniateneu.edu.br", "1234", PerfilUsuario.ALUNO),
                new Usuario("Professor Exemplo", "222.222.222-22", "professor@uniateneu.edu.br", "1234", PerfilUsuario.PROFESSOR)
        ));
    }

    public LoginController(List<Usuario> usuarios) {
        this.usuarios = List.copyOf(Objects.requireNonNull(usuarios, "Lista de usuários não pode ser nula."));
    }

    /**
     * Valida as credenciais informadas contra os objetos {@link Usuario} cadastrados em memória.
     */
    public ResultadoLogin autenticar(String email, String senha) {
        if (email == null || email.isBlank() || senha == null || senha.isEmpty()) {
            return new ResultadoLogin(false, "Por favor, preencha todos os campos.", null);
        }

        String emailLimpo = email.trim();
        return usuarios.stream()
                .filter(u -> u.getEmail() != null && u.getEmail().equalsIgnoreCase(emailLimpo))
                .filter(u -> u.getSenha() != null && u.getSenha().equals(senha))
                .filter(u -> Boolean.TRUE.equals(u.getAtivo()))
                .findFirst()
                .map(u -> new ResultadoLogin(
                        true,
                        "Bem-vindo(a), " + u.getNome() + " (" + u.getPerfil().getDescricao() + ")!",
                        u
                ))
                .orElseGet(() -> new ResultadoLogin(false, "Credenciais inválidas ou usuário inativo.", null));
    }
}
