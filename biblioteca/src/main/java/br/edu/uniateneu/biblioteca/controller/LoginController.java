package br.edu.uniateneu.biblioteca.controller;

import java.util.Optional;

import org.springframework.stereotype.Component;

import br.edu.uniateneu.biblioteca.model.Usuario;
import br.edu.uniateneu.biblioteca.repository.UsuarioRepository;

@Component
public class LoginController {

	public static final String MSG_CAMPOS_VAZIOS = "Por favor, preencha todos os campos.";
	public static final String MSG_INVALIDO = "Credenciais invalidas ou usuario inativo.";

	private final UsuarioRepository usuarioRepository;

	public LoginController(UsuarioRepository usuarioRepository) {
		this.usuarioRepository = usuarioRepository;
	}

	public boolean camposPreenchidos(String email, String senha) {
		return email != null && !email.isBlank() && senha != null && !senha.isEmpty();
	}

	public Optional<Usuario> autenticar(String email, String senha) {
		return usuarioRepository.findByEmailIgnoreCase(email.trim())
				.filter(u -> u.getSenha().equals(senha))
				.filter(u -> Boolean.TRUE.equals(u.getAtivo()));
	}
}
