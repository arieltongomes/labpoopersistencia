package br.edu.uniateneu.biblioteca;

import org.springframework.boot.autoconfigure.SpringBootApplication;

import javafx.application.Application;

@SpringBootApplication
public class BibliotecaApplication {

	public static void main(String[] args) {
		// O "restart" automatico do DevTools usa outro ClassLoader e quebra o JavaFX.
		System.setProperty("spring.devtools.restart.enabled", "false");

		// Esta classe NAO estende Application de proposito: assim o JavaFX roda
		// pelo Eclipse ("Run As > Java Application") sem o erro
		// "JavaFX runtime components are missing".
		Application.launch(JavaFxApplication.class, args);
	}

}
