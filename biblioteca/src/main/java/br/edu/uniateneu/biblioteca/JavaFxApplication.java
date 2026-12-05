package br.edu.uniateneu.biblioteca;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import br.edu.uniateneu.biblioteca.controller.NavegacaoController;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;


public class JavaFxApplication extends Application {

	private ConfigurableApplicationContext springContext;

	@Override
	public void init() {
		springContext = new SpringApplicationBuilder(BibliotecaApplication.class)
				.headless(false)
				.run(getParameters().getRaw().toArray(String[]::new));
	}

	@Override
	public void start(Stage stage) {
		springContext.getBean(NavegacaoController.class).irParaLogin(stage);
	}

	@Override
	public void stop() {
		springContext.close();
		Platform.exit();
	}
}
