package br.edu.uniateneu.biblioteca.controller;

import org.springframework.stereotype.Component;

import br.edu.uniateneu.biblioteca.model.Usuario;
import br.edu.uniateneu.biblioteca.view.TelaLoginView;
import br.edu.uniateneu.biblioteca.view.TelaMenuView;
import br.edu.uniateneu.biblioteca.view.TelaPrincipalView;
import javafx.stage.Stage;

@Component
public class NavegacaoController {

	private final TelaLoginView telaLogin;
	private final TelaMenuView telaMenu;
	private final TelaPrincipalView telaAcervo;

	public NavegacaoController(TelaLoginView telaLogin, TelaMenuView telaMenu, TelaPrincipalView telaAcervo) {
		this.telaLogin = telaLogin;
		this.telaMenu = telaMenu;
		this.telaAcervo = telaAcervo;
	}

	public void irParaLogin(Stage stage) {
		telaLogin.mostrar(stage, usuario -> irParaMenu(stage, usuario));
	}

	public void irParaMenu(Stage stage, Usuario usuario) {
		telaMenu.mostrar(stage, usuario, () -> irParaAcervo(stage, usuario), () -> irParaLogin(stage));
	}

	public void irParaAcervo(Stage stage, Usuario usuario) {
		telaAcervo.mostrar(stage, usuario, () -> irParaMenu(stage, usuario));
	}
}
