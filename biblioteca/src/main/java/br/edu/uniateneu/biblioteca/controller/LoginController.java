package br.edu.uniateneu.biblioteca.controller;

import java.util.List;
import java.util.Objects;

import br.edu.uniateneu.biblioteca.model.PerfilUsuario;
import br.edu.uniateneu.biblioteca.model.Usuario;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Controlador responsável pela autenticação de usuários em memória
 * utilizando a entidade {@link Usuario} do pacote model.
 */
public class LoginController {

    public record ResultadoLogin(boolean sucesso, Usuario usuario, String mensagem) {
    }

    private final ObservableList<Usuario> usuarios = FXCollections.observableArrayList();
    private Usuario usuarioLogado;

    public LoginController() {
        carregarUsuariosIniciais();
    }

    private void carregarUsuariosIniciais() {
        Usuario funcionario = new Usuario(
                "Maria Clara Silva",
                "111.222.333-44",
                "admin@uniateneu.edu.br",
                "123456",
                PerfilUsuario.FUNCIONARIO
        );
        funcionario.setId(1L);

        Usuario professor = new Usuario(
                "Prof. Arielton Mendes",
                "222.333.444-55",
                "professor@uniateneu.edu.br",
                "123456",
                PerfilUsuario.PROFESSOR
        );
        professor.setId(2L);

        Usuario aluno = new Usuario(
                "Lucas Ferreira",
                "333.444.555-66",
                "aluno@uniateneu.edu.br",
                "123456",
                PerfilUsuario.ALUNO
        );
        aluno.setId(3L);

        Usuario inativo = new Usuario(
                "Carlos Eduardo Souza",
                "444.555.666-77",
                "inativo@uniateneu.edu.br",
                "123456",
                PerfilUsuario.ALUNO
        );
        inativo.setId(4L);
        inativo.setAtivo(false);

        usuarios.addAll(funcionario, professor, aluno, inativo);
    }

    /**
     * Valida e-mail, senha e status ativo contra as instâncias em memória de {@link Usuario}.
     */
    public ResultadoLogin autenticar(String email, String senha) {
        if (email == null || email.isBlank() || senha == null || senha.isBlank()) {
            return new ResultadoLogin(false, null, "Informe o e-mail e a senha.");
        }

        String emailLimpo = email.trim();

        for (Usuario usuario : usuarios) {
            if (usuario.getEmail() != null && usuario.getEmail().equalsIgnoreCase(emailLimpo)) {
                if (!Objects.equals(usuario.getSenha(), senha)) {
                    return new ResultadoLogin(false, null, "E-mail ou senha inválidos.");
                }
                if (!Boolean.TRUE.equals(usuario.getAtivo())) {
                    return new ResultadoLogin(false, null, "Usuário inativo. Procure a administração da biblioteca.");
                }

                this.usuarioLogado = usuario;
                String descricaoPerfil = usuario.getPerfil() != null
                        ? usuario.getPerfil().getDescricao()
                        : "Usuário";
                return new ResultadoLogin(
                        true,
                        usuario,
                        "Bem-vindo(a), " + usuario.getNome() + " (" + descricaoPerfil + ")!"
                );
            }
        }

        return new ResultadoLogin(false, null, "E-mail ou senha inválidos.");
    }

    public void logout() {
        this.usuarioLogado = null;
    }

    public Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public Usuario getUsuarioPadrao() {
        return usuarios.isEmpty() ? null : usuarios.get(0);
    }

    public ObservableList<Usuario> getUsuarios() {
        return usuarios;
    }

    public List<Usuario> getUsuariosAtivos() {
        return usuarios.stream()
                .filter(u -> Boolean.TRUE.equals(u.getAtivo()))
                .toList();
    }
}

